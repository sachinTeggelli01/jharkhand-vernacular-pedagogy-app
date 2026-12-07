from __future__ import annotations

from datetime import datetime
from enum import Enum
from typing import List, Literal, Optional

from pydantic import BaseModel, ConfigDict, Field, field_validator

from services.language_utils import SUPPORTED_LANGUAGES


class DifficultyLevel(str, Enum):
    EASY = "easy"
    MEDIUM = "medium"
    CHALLENGE = "challenge"


class GeneratedMode(str, Enum):
    ONLINE_AI = "online_ai"
    OFFLINE_PACK = "offline_pack"
    OFFLINE_TEXT_ENGINE = "offline_text_engine"


class InputMode(str, Enum):
    SHORT_TOPIC = "short_topic"
    TEXTBOOK_PASSAGE = "textbook_passage"


# ---------------------------------------------------------------------------
# Users
# ---------------------------------------------------------------------------
class UserCreate(BaseModel):
    name: str = Field(..., min_length=1, max_length=120)
    role: Literal["student", "teacher"] = "student"
    mother_tongue: str = Field(default="hi")
    preferred_grade: int = Field(default=3, ge=1, le=5)

    @field_validator("name")
    @classmethod
    def clean_name(cls, v: str) -> str:
        s = v.strip()
        if not s:
            raise ValueError("name must not be blank")
        return s

    @field_validator("mother_tongue")
    @classmethod
    def check_lang(cls, v: str) -> str:
        code = v.strip().lower()
        if code not in SUPPORTED_LANGUAGES:
            raise ValueError(f"Unsupported language '{v}'")
        return code


class UserResponse(BaseModel):
    model_config = ConfigDict(from_attributes=True)

    user_id: int
    name: str
    role: str
    mother_tongue: str
    preferred_grade: int
    created_at: datetime


# ---------------------------------------------------------------------------
# Translations
# ---------------------------------------------------------------------------
class TranslateRequest(BaseModel):
    user_id: int = Field(default=1, ge=1)
    source_text: str = Field(..., min_length=1, max_length=2000)
    source_lang: str = Field(default="auto")
    target_lang: str = Field(...)

    @field_validator("source_text")
    @classmethod
    def clean_source(cls, v: str) -> str:
        s = v.strip()
        if not s:
            raise ValueError("source_text cannot be empty")
        return s

    @field_validator("source_lang")
    @classmethod
    def validate_src_lang(cls, v: str) -> str:
        code = v.strip().lower()
        if code != "auto" and code not in SUPPORTED_LANGUAGES:
            raise ValueError(f"Unsupported source_lang '{v}'")
        return code

    @field_validator("target_lang")
    @classmethod
    def validate_tgt_lang(cls, v: str) -> str:
        code = v.strip().lower()
        if code not in SUPPORTED_LANGUAGES:
            raise ValueError(f"Unsupported target_lang '{v}'")
        return code


class TranslationRecordResponse(BaseModel):
    model_config = ConfigDict(from_attributes=True)

    trans_id: int
    user_id: int
    source_text: str
    target_text: str
    source_lang: str
    target_lang: str
    created_at: datetime
    is_synced: bool


# ---------------------------------------------------------------------------
# Universal Cross-Lingual Worksheet Engine (Exact Pillar 2 Contract)
# ---------------------------------------------------------------------------
class WorksheetRequest(BaseModel):
    user_id: int = Field(default=1, ge=1)
    topic_or_text: str = Field(..., min_length=2, max_length=3000)
    source_language: str = Field(default="auto")
    target_language: str = Field(...)
    grade: int = Field(default=3, ge=1, le=5)
    difficulty: DifficultyLevel = Field(default=DifficultyLevel.MEDIUM)
    input_mode: InputMode = Field(default=InputMode.SHORT_TOPIC)

    @field_validator("topic_or_text")
    @classmethod
    def validate_topic_or_text(cls, v: str) -> str:
        cleaned = v.strip()
        if len(cleaned) < 2:
            raise ValueError("topic_or_text must have at least 2 non-whitespace characters")
        return cleaned

    @field_validator("source_language")
    @classmethod
    def validate_source_language(cls, v: str) -> str:
        code = v.strip().lower()
        if code != "auto" and code not in SUPPORTED_LANGUAGES:
            raise ValueError(f"Unsupported source_language '{v}'")
        return code

    @field_validator("target_language")
    @classmethod
    def validate_target_language(cls, v: str) -> str:
        code = v.strip().lower()
        if code not in SUPPORTED_LANGUAGES:
            raise ValueError(f"Unsupported target_language '{v}'")
        return code


class WorksheetMetadata(BaseModel):
    sheet_id: int = 0
    title_source: str = Field(..., min_length=1)
    title_target: str = Field(..., min_length=1)
    source_language: str
    target_language: str
    grade: int = Field(..., ge=1, le=5)
    difficulty: DifficultyLevel
    estimated_minutes: int = Field(..., ge=5, le=60)
    generated_mode: GeneratedMode = GeneratedMode.ONLINE_AI


class ConceptSummary(BaseModel):
    summary_source: str = Field(..., min_length=5)
    summary_target: str = Field(..., min_length=5)


class VocabularyItem(BaseModel):
    term_source: str = Field(..., min_length=1)
    term_target: str = Field(..., min_length=1)
    pronunciation_hint: str = Field(..., min_length=1)
    meaning_target: str = Field(..., min_length=2)


class McqQuestion(BaseModel):
    id: str
    question_source: str = Field(..., min_length=2)
    question_target: str = Field(..., min_length=2)
    options_source: List[str] = Field(..., min_length=4, max_length=4)
    options_target: List[str] = Field(..., min_length=4, max_length=4)
    correct_index: int = Field(..., ge=0, le=3)
    explanation_source: str = Field(..., min_length=2)
    explanation_target: str = Field(..., min_length=2)


class FillInBlankQuestion(BaseModel):
    id: str
    sentence_source: str = Field(..., min_length=3)
    sentence_target: str = Field(..., min_length=3)
    answer_source: str = Field(..., min_length=1)
    answer_target: str = Field(..., min_length=1)
    hint_bank: List[str] = Field(..., min_length=4, max_length=4)


class MatchPair(BaseModel):
    id: str
    left_source: str = Field(..., min_length=1)
    right_target: str = Field(..., min_length=1)


class TrueFalseQuestion(BaseModel):
    id: str
    statement_source: str = Field(..., min_length=3)
    statement_target: str = Field(..., min_length=3)
    is_true: bool
    explanation_target: str = Field(..., min_length=2)


class ShortAnswerQuestion(BaseModel):
    id: str
    question_source: str = Field(..., min_length=3)
    question_target: str = Field(..., min_length=3)
    model_answer_source: str = Field(..., min_length=3)
    model_answer_target: str = Field(..., min_length=3)


class WorksheetResponse(BaseModel):
    """Exact strict JSON schema used by Gemini Structured Outputs AND Android Room/Retrofit."""

    metadata: WorksheetMetadata
    concept_summary: ConceptSummary
    vocabulary_bridge: List[VocabularyItem] = Field(..., min_length=4, max_length=6)
    mcq_questions: List[McqQuestion] = Field(..., min_length=3, max_length=5)
    fill_in_blanks: List[FillInBlankQuestion] = Field(..., min_length=3, max_length=4)
    match_pairs: List[MatchPair] = Field(..., min_length=4, max_length=4)
    true_false: List[TrueFalseQuestion] = Field(..., min_length=2, max_length=3)
    short_answers: List[ShortAnswerQuestion] = Field(default_factory=list, max_length=2)


class WorksheetHistoryItem(BaseModel):
    sheet_id: int
    user_id: int
    source_lang: str
    target_lang: str
    topic: str
    title_source: str
    title_target: str
    grade: int
    difficulty: str
    is_offline_generated: bool
    is_favorite: bool
    created_at: datetime


class WorksheetFavoriteToggle(BaseModel):
    is_favorite: bool


class OfflineWorksheetSyncItem(BaseModel):
    user_id: int = Field(default=1, ge=1)
    topic: str = Field(..., min_length=1, max_length=255)
    is_favorite: bool = False
    worksheet: WorksheetResponse


# ---------------------------------------------------------------------------
# Flashcards
# ---------------------------------------------------------------------------
class FlashcardGenerateRequest(BaseModel):
    user_id: int = Field(default=1, ge=1)
    deck_name: str = Field(..., min_length=2, max_length=140)
    topic_or_text: str = Field(..., min_length=2, max_length=1500)
    source_lang: str = Field(default="auto")
    target_lang: str = Field(default="hi")
    grade: int = Field(default=3, ge=1, le=5)
    card_count: int = Field(default=6, ge=3, le=12)

    @field_validator("source_lang")
    @classmethod
    def check_fc_src(cls, v: str) -> str:
        code = v.strip().lower()
        if code != "auto" and code not in SUPPORTED_LANGUAGES:
            raise ValueError(f"Unsupported source_lang '{v}'")
        return code

    @field_validator("target_lang")
    @classmethod
    def check_fc_tgt(cls, v: str) -> str:
        code = v.strip().lower()
        if code not in SUPPORTED_LANGUAGES:
            raise ValueError(f"Unsupported target_lang '{v}'")
        return code


class GeneratedFlashcardItem(BaseModel):
    front: str = Field(..., min_length=1)
    back: str = Field(..., min_length=1)
    pronunciation_hint: str = Field(..., min_length=1)
    example_sentence_target: str = Field(..., min_length=2)


class FlashcardDeckOutput(BaseModel):
    cards: List[GeneratedFlashcardItem] = Field(..., min_length=3, max_length=12)


class FlashcardRecordResponse(BaseModel):
    model_config = ConfigDict(from_attributes=True)

    card_id: int
    user_id: int
    deck_name: str
    front: str
    back: str
    source_lang: str
    target_lang: str
    created_at: datetime


class FlashcardGenerateResponse(BaseModel):
    deck_name: str
    source_lang: str
    target_lang: str
    grade: int
    cards: List[FlashcardRecordResponse]
