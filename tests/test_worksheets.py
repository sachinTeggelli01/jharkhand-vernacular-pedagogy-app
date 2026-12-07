from __future__ import annotations

import json
import sys
from pathlib import Path
from typing import List

import httpx
import pytest
import pytest_asyncio
from sqlalchemy import create_engine, event
from sqlalchemy.orm import sessionmaker

# Ensure backend/ is importable whether pytest runs from repo root or backend/
REPO_ROOT = Path(__file__).resolve().parent.parent
BACKEND_DIR = REPO_ROOT / "backend"
if str(BACKEND_DIR) not in sys.path:
    sys.path.insert(0, str(BACKEND_DIR))

from database import Base, get_db  # noqa: E402
from main import app, get_worksheet_service  # noqa: E402
from schemas import (  # noqa: E402
    AnswerKeyEntry,
    BilingualConceptSummary,
    BilingualOption,
    DifficultyLevel,
    FillInBlankQuestion,
    MatchFollowingSet,
    MatchPair,
    McqQuestion,
    PracticeSections,
    ShortAnswerQuestion,
    TrueFalseQuestion,
    VocabularyBridgeItem,
    WorksheetContent,
    WorksheetMetadata,
)
from services.bhashini_service import BhashiniService, BhashiniTimeoutError  # noqa: E402
from services.worksheet_service import WorksheetService  # noqa: E402


def _make_hindi_to_marathi_sample() -> WorksheetContent:
    return WorksheetContent(
        metadata=WorksheetMetadata(
            title_source="पौधों के भाग — अभ्यास पत्रक",
            title_target="वनस्पतींचे भाग — सराव पत्रिका",
            source_language="hi",
            target_language="mr",
            grade_level=3,
            difficulty=DifficultyLevel.MEDIUM,
            estimated_minutes=15,
        ),
        concept_summary=BilingualConceptSummary(
            summary_source=(
                "पौधे के मुख्य भाग जड़, तना, पत्ती, फूल और फल होते हैं। "
                "जड़ मिट्टी से पानी खींचती है और पत्तियाँ धूप में भोजन बनाती हैं।"
            ),
            summary_target=(
                "वनस्पतींचे मुख्य भाग मूळ, खोड, पान, फूल आणि फळ हे आहेत. "
                "मूळ मातीतून पाणी शोषते आणि पाने सूर्यप्रकाशात अन्न तयार करतात."
            ),
            key_takeaway_target="प्रत्येक भाग वनस्पतीला जगण्यासाठी आणि वाढण्यासाठी मदत करतो.",
        ),
        vocabulary_bridge=[
            VocabularyBridgeItem(
                term_source="जड़",
                term_target="मूळ",
                pronunciation_hint="mool",
                simple_meaning_target="जमिनीखाली असलेला भाग जो पाणी शोषतो.",
            ),
            VocabularyBridgeItem(
                term_source="तना",
                term_target="खोड",
                pronunciation_hint="khod",
                simple_meaning_target="वनस्पतीला आधार देणारा मजबूत भाग.",
            ),
            VocabularyBridgeItem(
                term_source="पत्ती",
                term_target="पान",
                pronunciation_hint="paan",
                simple_meaning_target="हिरवा भाग जो सूर्यप्रकाशात अन्न बनवतो.",
            ),
            VocabularyBridgeItem(
                term_source="फूल",
                term_target="फूल",
                pronunciation_hint="phool",
                simple_meaning_target="रंगीबेरंगी भाग ज्यापासून फळ तयार होते.",
            ),
            VocabularyBridgeItem(
                term_source="बीज",
                term_target="बी",
                pronunciation_hint="bee",
                simple_meaning_target="नवीन रोप तयार होण्यासाठी आवश्यक घटक.",
            ),
        ],
        sections=PracticeSections(
            mcqs=[
                McqQuestion(
                    id="mcq_1",
                    question_source="पौधे के लिए भोजन कौन-सा भाग बनाता है?",
                    question_target="वनस्पतीसाठी अन्न कोणता भाग तयार करतो?",
                    options=[
                        BilingualOption(text_source="जड़", text_target="मूळ"),
                        BilingualOption(text_source="पत्ती", text_target="पान"),
                        BilingualOption(text_source="पत्थर", text_target="दगड"),
                        BilingualOption(text_source="मिट्टी", text_target="माती"),
                    ],
                    correct_index=1,
                    explanation_source="हरी पत्तियाँ सूर्य के प्रकाश से भोजन बनाती हैं।",
                    explanation_target="हिरवी पाने सूर्यप्रकाशाच्या मदतीने अन्न तयार करतात.",
                )
            ],
            fill_in_blanks=[
                FillInBlankQuestion(
                    id="fib_1",
                    sentence_source="____ मिट्टी से पानी और खनिज सोखती है।",
                    sentence_target="____ मातीतून पाणी आणि क्षार शोषून घेते.",
                    word_bank_target=["मूळ", "पान", "फूल"],
                    answer_source="जड़",
                    answer_target="मूळ",
                )
            ],
            match_following=[
                MatchFollowingSet(
                    id="match_1",
                    instruction_source="हिंदी शब्द को सही मराठी अर्थ से मिलाइए।",
                    instruction_target="हिंदी शब्दांची योग्य मराठी शब्दांशी जोडी लावा.",
                    pairs=[
                        MatchPair(pair_id="p1", left_source="जड़", right_target="मूळ"),
                        MatchPair(pair_id="p2", left_source="तना", right_target="खोड"),
                        MatchPair(pair_id="p3", left_source="पत्ती", right_target="पान"),
                        MatchPair(pair_id="p4", left_source="बीज", right_target="बी"),
                    ],
                )
            ],
            true_false=[
                TrueFalseQuestion(
                    id="tf_1",
                    statement_source="तना पौधे को सीधा खड़ा रखता है।",
                    statement_target="खोड वनस्पतीला ताठ उभे ठेवते.",
                    is_true=True,
                    explanation_source="हाँ, तना पौधे को सहारा देता है और पानी ऊपर पहुँचाता है।",
                    explanation_target="होय, खोड वनस्पतीला आधार देते आणि पाणी वर पोहोचवते.",
                )
            ],
            short_answers=[
                ShortAnswerQuestion(
                    id="sa_1",
                    question_source="जड़ का एक मुख्य कार्य लिखिए।",
                    question_target="मुळाचे एक मुख्य कार्य लिहा.",
                    model_answer_source="जड़ पौधे को मिट्टी में जमाए रखती है और पानी सोखती है।",
                    model_answer_target="मूळ वनस्पतीला मातीत घट्ट धरून ठेवते आणि पाणी शोषते.",
                )
            ],
        ),
        teacher_answer_key=[
            AnswerKeyEntry(
                question_id="mcq_1",
                section="mcq",
                answer_source="पत्ती",
                answer_target="पान",
                teacher_note="Show a real green neem or mango leaf in class.",
            ),
            AnswerKeyEntry(
                question_id="fib_1",
                section="fill_in_blank",
                answer_source="जड़",
                answer_target="मूळ",
                teacher_note="Connect with watering a potted plant.",
            ),
            AnswerKeyEntry(
                question_id="tf_1",
                section="true_false",
                answer_source="सही",
                answer_target="बरोबर",
                teacher_note="Ask students to point to a tree trunk outside.",
            ),
        ],
    )


def _make_hindi_to_english_sample() -> WorksheetContent:
    return WorksheetContent(
        metadata=WorksheetMetadata(
            title_source="जल चक्र — अभ्यास पत्रक",
            title_target="The Water Cycle — Practice Worksheet",
            source_language="hi",
            target_language="en",
            grade_level=4,
            difficulty=DifficultyLevel.EASY,
            estimated_minutes=12,
        ),
        concept_summary=BilingualConceptSummary(
            summary_source="सूरज की गर्मी से पानी भाप बनकर ऊपर उठता है और बादल बनकर बारिश के रूप में नीचे आता है।",
            summary_target="Sunlight warms water into vapor that rises, forms clouds, and falls back as rain.",
            key_takeaway_target="Water moves continuously between Earth and the sky in a cycle.",
        ),
        vocabulary_bridge=[
            VocabularyBridgeItem(
                term_source="जल चक्र",
                term_target="Water Cycle",
                pronunciation_hint="waw-ter sai-kul",
                simple_meaning_target="The continuous movement of water on Earth and in the sky.",
            ),
            VocabularyBridgeItem(
                term_source="भाप",
                term_target="Vapor",
                pronunciation_hint="vay-per",
                simple_meaning_target="Water in gas form when heated by the sun.",
            ),
            VocabularyBridgeItem(
                term_source="बादल",
                term_target="Cloud",
                pronunciation_hint="klowd",
                simple_meaning_target="Tiny water droplets floating together in the sky.",
            ),
            VocabularyBridgeItem(
                term_source="वर्षा",
                term_target="Rain",
                pronunciation_hint="rayn",
                simple_meaning_target="Water drops falling from clouds to the ground.",
            ),
            VocabularyBridgeItem(
                term_source="नदी",
                term_target="River",
                pronunciation_hint="ri-ver",
                simple_meaning_target="A natural stream of fresh water flowing across land.",
            ),
        ],
        sections=PracticeSections(
            mcqs=[
                McqQuestion(
                    id="mcq_1",
                    question_source="तालाब के पानी को भाप कौन बनाता है?",
                    question_target="What turns pond water into vapor?",
                    options=[
                        BilingualOption(text_source="सूरज की गर्मी", text_target="Heat of the Sun"),
                        BilingualOption(text_source="चाँद", text_target="The Moon"),
                        BilingualOption(text_source="पत्थर", text_target="Stones"),
                        BilingualOption(text_source="मिट्टी", text_target="Soil"),
                    ],
                    correct_index=0,
                    explanation_source="सूरज की गर्मी से पानी वाष्प बनता है।",
                    explanation_target="The sun's heat causes evaporation.",
                )
            ],
            fill_in_blanks=[],
            match_following=[],
            true_false=[
                TrueFalseQuestion(
                    id="tf_1",
                    statement_source="बारिश बादलों से आती है।",
                    statement_target="Rain falls from clouds.",
                    is_true=True,
                    explanation_source="ठंडी भाप बूँदें बनकर बारिश के रूप में गिरती है।",
                    explanation_target="Cooled water vapor condenses into drops that fall as rain.",
                )
            ],
            short_answers=[],
        ),
        teacher_answer_key=[
            AnswerKeyEntry(
                question_id="mcq_1",
                section="mcq",
                answer_source="सूरज की गर्मी",
                answer_target="Heat of the Sun",
                teacher_note="Relate to wet clothes drying in sunlight.",
            )
        ],
    )


class _StubGeminiClient:
    """Deterministic stub mimicking google-genai `client.aio.models.generate_content`."""

    def __init__(self, payload: WorksheetContent) -> None:
        self._payload = payload
        self.aio = self
        self.models = self

    async def generate_content(self, **_kwargs):
        class _Resp:
            def __init__(self, content: WorksheetContent) -> None:
                self.parsed = content
                self.text = content.model_dump_json()

        return _Resp(self._payload.model_copy(deep=True))


class _StubBhashiniService(BhashiniService):
    def __init__(self, fail_with_timeout: bool = False) -> None:
        super().__init__(user_id="test_user", ulca_api_key="test_key")
        self.fail_with_timeout = fail_with_timeout
        self.calls = 0

    async def translate_batch(self, texts: List[str], source_lang: str, target_lang: str) -> List[str]:
        self.calls += 1
        if self.fail_with_timeout:
            raise BhashiniTimeoutError("Simulated Bhashini timeout")
        return [f"[Bhashini:{target_lang}] {t}" for t in texts]


@pytest_asyncio.fixture()
async def test_client(tmp_path: Path):
    """Isolated SQLite database + async httpx ASGI client per test."""
    db_file = tmp_path / "test_vernacular.db"
    test_engine = create_engine(
        f"sqlite:///{db_file}",
        connect_args={"check_same_thread": False},
        future=True,
    )

    @event.listens_for(test_engine, "connect")
    def _pragmas(dbapi_conn, _rec):
        cur = dbapi_conn.cursor()
        cur.execute("PRAGMA foreign_keys=ON;")
        cur.close()

    Base.metadata.create_all(bind=test_engine)
    TestingSession = sessionmaker(bind=test_engine, autocommit=False, autoflush=False, expire_on_commit=False)

    def _override_get_db():
        db = TestingSession()
        try:
            yield db
        finally:
            db.close()

    app.dependency_overrides[get_db] = _override_get_db
    try:
        transport = httpx.ASGITransport(app=app)
        async with httpx.AsyncClient(transport=transport, base_url="http://testserver") as client:
            yield client
    finally:
        app.dependency_overrides.clear()
        test_engine.dispose()


@pytest.mark.asyncio
async def test_hindi_to_marathi_worksheet_generation_and_schema(test_client: httpx.AsyncClient):
    stub_service = WorksheetService(
        bhashini_service=_StubBhashiniService(),
        genai_client=_StubGeminiClient(_make_hindi_to_marathi_sample()),
    )
    app.dependency_overrides[get_worksheet_service] = lambda: stub_service

    resp = await test_client.post(
        "/generate-worksheet",
        json={
            "user_id": 1,
            "topic_or_text": "पौधों के भाग",
            "source_language": "hi",
            "target_language": "mr",
            "grade": 3,
            "difficulty": "medium",
            "question_types": ["mcq", "fill_in_blank", "match_following", "true_false", "short_answer"],
            "question_count": 8,
        },
    )
    assert resp.status_code == 201
    assert "charset=utf-8" in resp.headers["content-type"].lower()
    # Verify raw response preserves native UTF-8 Devanagari (not ASCII-escaped)
    assert "पौधों के भाग" in resp.text
    assert "वनस्पतींचे भाग" in resp.text

    body = resp.json()
    assert body["sheet_id"] >= 1
    assert body["metadata"]["source_language"] == "hi"
    assert body["metadata"]["target_language"] == "mr"
    assert body["metadata"]["grade_level"] == 3
    assert 5 <= len(body["vocabulary_bridge"]) <= 6
    assert len(body["sections"]["mcqs"]) == 1
    assert len(body["sections"]["match_following"][0]["pairs"]) == 4
    assert len(body["teacher_answer_key"]) >= 1


@pytest.mark.asyncio
async def test_hindi_to_english_worksheet_with_auto_source_detection(test_client: httpx.AsyncClient):
    stub_service = WorksheetService(
        bhashini_service=_StubBhashiniService(),
        genai_client=_StubGeminiClient(_make_hindi_to_english_sample()),
    )
    app.dependency_overrides[get_worksheet_service] = lambda: stub_service

    resp = await test_client.post(
        "/generate-worksheet",
        json={
            "user_id": 2,
            "topic_or_text": "जल चक्र",
            "source_language": "auto",
            "target_language": "en",
            "grade": 4,
            "difficulty": "easy",
            "question_types": ["mcq", "true_false"],
            "question_count": 4,
        },
    )
    assert resp.status_code == 201
    body = resp.json()
    assert body["metadata"]["source_language"] == "hi"
    assert body["metadata"]["target_language"] == "en"
    assert body["metadata"]["title_target"] == "The Water Cycle — Practice Worksheet"
    assert body["bhashini_verified"] is False


@pytest.mark.asyncio
async def test_low_resource_bhashini_verification_and_timeout_fallback(test_client: httpx.AsyncClient):
    # 1. Successful Bhashini cross-verification for Santali (sat)
    ok_bhashini = _StubBhashiniService(fail_with_timeout=False)
    app.dependency_overrides[get_worksheet_service] = lambda: WorksheetService(
        bhashini_service=ok_bhashini,
        genai_client=_StubGeminiClient(_make_hindi_to_marathi_sample()),
    )
    r1 = await test_client.post(
        "/generate-worksheet",
        json={
            "user_id": 1,
            "topic_or_text": "पौधों के भाग",
            "source_language": "hi",
            "target_language": "sat",
            "grade": 2,
            "question_count": 4,
        },
    )
    assert r1.status_code == 201
    d1 = r1.json()
    assert d1["bhashini_verified"] is True
    assert ok_bhashini.calls == 1
    assert d1["metadata"]["title_target"].startswith("[Bhashini:sat]")

    # 2. Graceful fallback when Bhashini times out (must still return 201 with Gemini output!)
    slow_bhashini = _StubBhashiniService(fail_with_timeout=True)
    app.dependency_overrides[get_worksheet_service] = lambda: WorksheetService(
        bhashini_service=slow_bhashini,
        genai_client=_StubGeminiClient(_make_hindi_to_marathi_sample()),
    )
    r2 = await test_client.post(
        "/generate-worksheet",
        json={
            "user_id": 1,
            "topic_or_text": "पौधों के भाग",
            "source_language": "hi",
            "target_language": "sat",
            "grade": 2,
            "question_count": 4,
        },
    )
    assert r2.status_code == 201
    d2 = r2.json()
    assert d2["bhashini_verified"] is False


@pytest.mark.asyncio
async def test_invalid_grade_and_empty_input_return_422(test_client: httpx.AsyncClient):
    # Invalid grade = 99
    r_grade = await test_client.post(
        "/generate-worksheet",
        json={
            "user_id": 1,
            "topic_or_text": "पौधों के भाग",
            "source_language": "hi",
            "target_language": "mr",
            "grade": 99,
            "question_count": 6,
        },
    )
    assert r_grade.status_code == 422

    # Empty / whitespace-only input
    r_empty = await test_client.post(
        "/generate-worksheet",
        json={
            "user_id": 1,
            "topic_or_text": "   ",
            "source_language": "hi",
            "target_language": "mr",
            "grade": 3,
            "question_count": 6,
        },
    )
    assert r_empty.status_code == 422

    # Unsupported target language
    r_lang = await test_client.post(
        "/generate-worksheet",
        json={
            "user_id": 1,
            "topic_or_text": "पौधों के भाग",
            "source_language": "hi",
            "target_language": "xx",
            "grade": 3,
            "question_count": 6,
        },
    )
    assert r_lang.status_code == 422


@pytest.mark.asyncio
async def test_sqlite_worksheet_persistence_history_detail_and_delete(test_client: httpx.AsyncClient):
    stub_service = WorksheetService(
        bhashini_service=_StubBhashiniService(),
        genai_client=_StubGeminiClient(_make_hindi_to_marathi_sample()),
    )
    app.dependency_overrides[get_worksheet_service] = lambda: stub_service

    # Save worksheet
    create_resp = await test_client.post(
        "/generate-worksheet",
        json={
            "user_id": 7,
            "topic_or_text": "पौधों के भाग",
            "source_language": "hi",
            "target_language": "mr",
            "grade": 3,
            "question_count": 6,
        },
    )
    assert create_resp.status_code == 201
    sheet_id = create_resp.json()["sheet_id"]

    # List history for user_id = 7
    list_resp = await test_client.get("/worksheets/7")
    assert list_resp.status_code == 200
    history = list_resp.json()
    assert len(history) == 1
    assert history[0]["sheet_id"] == sheet_id
    assert history[0]["source_lang"] == "hi"
    assert history[0]["target_lang"] == "mr"
    assert history[0]["topic"] == "पौधों के भाग"

    # Fetch full worksheet detail from SQLite qs_json
    detail_resp = await test_client.get(f"/worksheets/detail/{sheet_id}")
    assert detail_resp.status_code == 200
    detail = detail_resp.json()
    assert detail["sheet_id"] == sheet_id
    assert detail["vocabulary_bridge"][0]["term_source"] == "जड़"
    assert detail["vocabulary_bridge"][0]["term_target"] == "मूळ"

    # Delete worksheet
    del_resp = await test_client.delete(f"/worksheets/{sheet_id}")
    assert del_resp.status_code == 200
    assert del_resp.json()["deleted"] is True

    # Confirm 404 after deletion
    missing_resp = await test_client.get(f"/worksheets/detail/{sheet_id}")
    assert missing_resp.status_code == 404
