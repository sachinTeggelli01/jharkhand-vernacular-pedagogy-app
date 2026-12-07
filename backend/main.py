from __future__ import annotations

import json
import logging
from contextlib import asynccontextmanager
from typing import Any, List, Optional

from fastapi import Depends, FastAPI, HTTPException, Query, status
from fastapi.middleware.cors import CORSMiddleware
from fastapi.responses import JSONResponse
from sqlalchemy import select
from sqlalchemy.orm import Session

from config import get_settings
from database import SessionLocal, get_db, init_db
from models import Flashcard, Translation, User, Worksheet
from schemas import (
    FlashcardGenerateRequest,
    FlashcardGenerateResponse,
    FlashcardRecordResponse,
    OfflineWorksheetSyncItem,
    TranslateRequest,
    TranslationRecordResponse,
    UserCreate,
    UserResponse,
    WorksheetFavoriteToggle,
    WorksheetHistoryItem,
    WorksheetRequest,
    WorksheetResponse,
)
from services.bhashini_service import (
    BhashiniService,
    BhashiniTimeoutError,
    BhashiniUpstreamError,
)
from services.flashcard_service import FlashcardService
from services.language_utils import (
    LOW_RESOURCE_LANGUAGES,
    SUPPORTED_LANGUAGES,
    detect_language_code,
)
from services.worksheet_service import (
    WorksheetAiTimeoutError,
    WorksheetAiUpstreamError,
    WorksheetService,
)

settings = get_settings()
logging.basicConfig(
    level=getattr(logging, settings.log_level.upper(), logging.INFO),
    format="%(asctime)s [%(levelname)s] %(name)s: %(message)s",
)
logger = logging.getLogger(__name__)


class UTF8JSONResponse(JSONResponse):
    """Enforces explicit UTF-8 output so Devanagari, Dravidian, Urdu, and Ol Chiki never escape."""

    media_type = "application/json; charset=utf-8"

    def render(self, content: Any) -> bytes:
        return json.dumps(
            content,
            ensure_ascii=False,
            allow_nan=False,
            separators=(",", ":"),
        ).encode("utf-8")


def _seed_default_user() -> None:
    db = SessionLocal()
    try:
        if db.get(User, 1) is None:
            db.add(
                User(
                    user_id=1,
                    name="Aarav",
                    role="student",
                    mother_tongue="hi",
                    preferred_grade=3,
                )
            )
            db.commit()
    finally:
        db.close()


@asynccontextmanager
async def lifespan(_app: FastAPI):
    init_db()
    _seed_default_user()
    yield


app = FastAPI(
    title="Learn in Your Own Language — Vernacular Pedagogy API",
    description="Final Release Backend: Universal Cross-Lingual AI Worksheets, Bhashini Translation, Flashcards & Offline Sync",
    version="3.0.0",
    default_response_class=UTF8JSONResponse,
    lifespan=lifespan,
)

app.add_middleware(
    CORSMiddleware,
    allow_origins=settings.cors_origins_list,
    allow_credentials=True,
    allow_methods=["*"],
    allow_headers=["*"],
)


# ---------------------------------------------------------------------------
# Dependency Providers (Cleanly overridable in pytest)
# ---------------------------------------------------------------------------
_bhashini_singleton = BhashiniService(settings=settings)
_worksheet_singleton = WorksheetService(bhashini_service=_bhashini_singleton, settings=settings)
_flashcard_singleton = FlashcardService(settings=settings)


def get_bhashini_service() -> BhashiniService:
    return _bhashini_singleton


def get_worksheet_service() -> WorksheetService:
    return _worksheet_singleton


def get_flashcard_service() -> FlashcardService:
    return _flashcard_singleton


def _ensure_user(db: Session, user_id: int, mother_tongue: str = "hi", grade: int = 3) -> User:
    user = db.get(User, user_id)
    if user is None:
        user = User(
            user_id=user_id,
            name=f"Learner #{user_id}",
            role="student",
            mother_tongue=mother_tongue if mother_tongue in SUPPORTED_LANGUAGES else "hi",
            preferred_grade=max(1, min(5, grade)),
        )
        db.add(user)
        db.commit()
        db.refresh(user)
    return user


# ---------------------------------------------------------------------------
# System & Supported Languages
# ---------------------------------------------------------------------------
@app.get("/health")
async def health() -> dict:
    return {
        "status": "ok",
        "service": "learn-in-your-own-language-api",
        "version": "3.0.0",
        "supported_languages": len(SUPPORTED_LANGUAGES),
    }


@app.get("/languages")
async def get_languages() -> List[dict]:
    return [
        {
            "code": code,
            "name": meta["name"],
            "native_name": meta["native_name"],
            "script": meta["script"],
            "bcp47": meta["bcp47"],
            "is_low_resource": code in LOW_RESOURCE_LANGUAGES,
        }
        for code, meta in SUPPORTED_LANGUAGES.items()
    ]


# ---------------------------------------------------------------------------
# Users CRUD
# ---------------------------------------------------------------------------
@app.post("/users", response_model=UserResponse, status_code=status.HTTP_201_CREATED)
async def create_user(payload: UserCreate, db: Session = Depends(get_db)) -> User:
    user = User(
        name=payload.name,
        role=payload.role,
        mother_tongue=payload.mother_tongue,
        preferred_grade=payload.preferred_grade,
    )
    db.add(user)
    db.commit()
    db.refresh(user)
    return user


@app.get("/users/{user_id}", response_model=UserResponse)
async def get_user(user_id: int, db: Session = Depends(get_db)) -> User:
    user = db.get(User, user_id)
    if user is None:
        raise HTTPException(status_code=status.HTTP_404_NOT_FOUND, detail=f"User {user_id} not found")
    return user


# ---------------------------------------------------------------------------
# Translation Routes (`POST /translate`, `GET /translations/{user_id}`)
# ---------------------------------------------------------------------------
@app.post("/translate", response_model=TranslationRecordResponse, status_code=status.HTTP_201_CREATED)
async def translate_text(
    request: TranslateRequest,
    db: Session = Depends(get_db),
    bhashini: BhashiniService = Depends(get_bhashini_service),
) -> Translation:
    resolved_src = (
        detect_language_code(request.source_text)
        if request.source_lang == "auto"
        else request.source_lang
    )
    _ensure_user(db, request.user_id, mother_tongue=request.target_lang)

    try:
        translated = await bhashini.translate(
            text=request.source_text,
            source_lang=resolved_src,
            target_lang=request.target_lang,
        )
    except BhashiniTimeoutError as exc:
        raise HTTPException(status_code=status.HTTP_504_GATEWAY_TIMEOUT, detail=str(exc)) from exc
    except BhashiniUpstreamError as exc:
        raise HTTPException(status_code=status.HTTP_502_BAD_GATEWAY, detail=str(exc)) from exc

    row = Translation(
        user_id=request.user_id,
        source_text=request.source_text,
        target_text=translated,
        source_lang=resolved_src,
        target_lang=request.target_lang,
        is_synced=True,
    )
    db.add(row)
    db.commit()
    db.refresh(row)
    return row


@app.get("/translations/{user_id}", response_model=List[TranslationRecordResponse])
async def list_translations(user_id: int, db: Session = Depends(get_db)) -> List[Translation]:
    stmt = (
        select(Translation)
        .where(Translation.user_id == user_id)
        .order_by(Translation.created_at.desc(), Translation.trans_id.desc())
        .limit(100)
    )
    return list(db.scalars(stmt).all())


# ---------------------------------------------------------------------------
# Universal Cross-Lingual Worksheet Routes
# ---------------------------------------------------------------------------
@app.post("/generate-worksheet", response_model=WorksheetResponse, status_code=status.HTTP_201_CREATED)
async def generate_worksheet(
    request: WorksheetRequest,
    db: Session = Depends(get_db),
    worksheet_service: WorksheetService = Depends(get_worksheet_service),
) -> WorksheetResponse:
    _ensure_user(db, request.user_id, mother_tongue=request.target_language, grade=request.grade)

    try:
        worksheet, resolved_source = await worksheet_service.generate_worksheet(request)
    except WorksheetAiTimeoutError as exc:
        raise HTTPException(status_code=status.HTTP_504_GATEWAY_TIMEOUT, detail=str(exc)) from exc
    except WorksheetAiUpstreamError as exc:
        raise HTTPException(status_code=status.HTTP_502_BAD_GATEWAY, detail=str(exc)) from exc

    row = Worksheet(
        user_id=request.user_id,
        source_lang=resolved_source,
        target_lang=request.target_language,
        topic=request.topic_or_text[:255],
        grade=request.grade,
        difficulty=request.difficulty.value,
        qs_json="{}",
        is_offline_generated=False,
        is_favorite=False,
    )
    db.add(row)
    db.flush()

    # Stamp persistent sheet_id into metadata before storing qs_json
    worksheet.metadata.sheet_id = row.sheet_id
    row.qs_json = json.dumps(worksheet.model_dump(mode="json"), ensure_ascii=False)
    db.commit()
    db.refresh(row)
    return worksheet


@app.post("/worksheets/sync", response_model=WorksheetResponse, status_code=status.HTTP_201_CREATED)
async def sync_offline_worksheet(
    payload: OfflineWorksheetSyncItem,
    db: Session = Depends(get_db),
) -> WorksheetResponse:
    """Sync a worksheet originally created offline on Android into backend SQLite."""
    ws = payload.worksheet
    _ensure_user(db, payload.user_id, mother_tongue=ws.metadata.target_language, grade=ws.metadata.grade)

    row = Worksheet(
        user_id=payload.user_id,
        source_lang=ws.metadata.source_language,
        target_lang=ws.metadata.target_language,
        topic=payload.topic[:255],
        grade=ws.metadata.grade,
        difficulty=ws.metadata.difficulty.value,
        qs_json="{}",
        is_offline_generated=True,
        is_favorite=payload.is_favorite,
    )
    db.add(row)
    db.flush()

    ws.metadata.sheet_id = row.sheet_id
    row.qs_json = json.dumps(ws.model_dump(mode="json"), ensure_ascii=False)
    db.commit()
    db.refresh(row)
    return ws


@app.get("/worksheets/detail/{sheet_id}", response_model=WorksheetResponse)
async def get_worksheet_detail(sheet_id: int, db: Session = Depends(get_db)) -> WorksheetResponse:
    row = db.get(Worksheet, sheet_id)
    if row is None:
        raise HTTPException(
            status_code=status.HTTP_404_NOT_FOUND,
            detail=f"Worksheet {sheet_id} not found",
        )
    ws = WorksheetResponse.model_validate_json(row.qs_json)
    ws.metadata.sheet_id = row.sheet_id
    return ws


@app.get("/worksheets/{user_id}", response_model=List[WorksheetHistoryItem])
async def list_user_worksheets(
    user_id: int,
    grade: Optional[int] = Query(default=None, ge=1, le=5),
    target_lang: Optional[str] = Query(default=None),
    db: Session = Depends(get_db),
) -> List[WorksheetHistoryItem]:
    stmt = select(Worksheet).where(Worksheet.user_id == user_id)
    if grade is not None:
        stmt = stmt.where(Worksheet.grade == grade)
    if target_lang:
        stmt = stmt.where(Worksheet.target_lang == target_lang.strip().lower())
    stmt = stmt.order_by(Worksheet.created_at.desc(), Worksheet.sheet_id.desc())

    rows = db.scalars(stmt).all()
    items: List[WorksheetHistoryItem] = []
    for r in rows:
        ws = WorksheetResponse.model_validate_json(r.qs_json)
        items.append(
            WorksheetHistoryItem(
                sheet_id=r.sheet_id,
                user_id=r.user_id,
                source_lang=r.source_lang,
                target_lang=r.target_lang,
                topic=r.topic,
                title_source=ws.metadata.title_source,
                title_target=ws.metadata.title_target,
                grade=r.grade,
                difficulty=r.difficulty,
                is_offline_generated=r.is_offline_generated,
                is_favorite=r.is_favorite,
                created_at=r.created_at,
            )
        )
    return items


@app.patch("/worksheets/{sheet_id}/favorite")
async def toggle_worksheet_favorite(
    sheet_id: int,
    payload: WorksheetFavoriteToggle,
    db: Session = Depends(get_db),
) -> dict:
    row = db.get(Worksheet, sheet_id)
    if row is None:
        raise HTTPException(status_code=status.HTTP_404_NOT_FOUND, detail=f"Worksheet {sheet_id} not found")
    row.is_favorite = payload.is_favorite
    db.commit()
    return {"sheet_id": sheet_id, "is_favorite": row.is_favorite}


@app.delete("/worksheets/{sheet_id}")
async def delete_worksheet(sheet_id: int, db: Session = Depends(get_db)) -> dict:
    row = db.get(Worksheet, sheet_id)
    if row is None:
        raise HTTPException(status_code=status.HTTP_404_NOT_FOUND, detail=f"Worksheet {sheet_id} not found")
    db.delete(row)
    db.commit()
    return {"deleted": True, "sheet_id": sheet_id}


# ---------------------------------------------------------------------------
# Flashcard Routes
# ---------------------------------------------------------------------------
@app.post("/generate-flashcards", response_model=FlashcardGenerateResponse, status_code=status.HTTP_201_CREATED)
async def generate_flashcards(
    request: FlashcardGenerateRequest,
    db: Session = Depends(get_db),
    flashcard_service: FlashcardService = Depends(get_flashcard_service),
) -> FlashcardGenerateResponse:
    _ensure_user(db, request.user_id, mother_tongue=request.target_lang, grade=request.grade)

    try:
        deck, resolved_source = await flashcard_service.generate_deck(request)
    except WorksheetAiTimeoutError as exc:
        raise HTTPException(status_code=status.HTTP_504_GATEWAY_TIMEOUT, detail=str(exc)) from exc
    except WorksheetAiUpstreamError as exc:
        raise HTTPException(status_code=status.HTTP_502_BAD_GATEWAY, detail=str(exc)) from exc

    saved_cards: List[Flashcard] = []
    for item in deck.cards:
        back_text = f"{item.back} ({item.pronunciation_hint})\n{item.example_sentence_target}"
        row = Flashcard(
            user_id=request.user_id,
            deck_name=request.deck_name,
            front=item.front,
            back=back_text,
            source_lang=resolved_source,
            target_lang=request.target_lang,
        )
        db.add(row)
        saved_cards.append(row)
    db.commit()
    for c in saved_cards:
        db.refresh(c)

    return FlashcardGenerateResponse(
        deck_name=request.deck_name,
        source_lang=resolved_source,
        target_lang=request.target_lang,
        grade=request.grade,
        cards=[FlashcardRecordResponse.model_validate(c) for c in saved_cards],
    )


@app.get("/flashcards/{user_id}", response_model=List[FlashcardRecordResponse])
async def list_flashcards(
    user_id: int,
    deck_name: Optional[str] = Query(default=None),
    db: Session = Depends(get_db),
) -> List[Flashcard]:
    stmt = select(Flashcard).where(Flashcard.user_id == user_id)
    if deck_name:
        stmt = stmt.where(Flashcard.deck_name == deck_name)
    stmt = stmt.order_by(Flashcard.created_at.desc(), Flashcard.card_id.desc())
    return list(db.scalars(stmt).all())


@app.delete("/flashcards/{card_id}")
async def delete_flashcard(card_id: int, db: Session = Depends(get_db)) -> dict:
    row = db.get(Flashcard, card_id)
    if row is None:
        raise HTTPException(status_code=status.HTTP_404_NOT_FOUND, detail=f"Flashcard {card_id} not found")
    db.delete(row)
    db.commit()
    return {"deleted": True, "card_id": card_id}
