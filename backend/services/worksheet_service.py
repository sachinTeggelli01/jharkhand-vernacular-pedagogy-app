from __future__ import annotations

import asyncio
import logging
from typing import List, Optional, Tuple

from google import genai
from google.genai import types
from pydantic import ValidationError

from config import Settings, get_settings
from schemas import (
    GeneratedMode,
    InputMode,
    WorksheetRequest,
    WorksheetResponse,
)
from services.bhashini_service import BhashiniError, BhashiniService
from services.language_utils import (
    LOW_RESOURCE_LANGUAGES,
    detect_language_code,
    format_language_descriptor,
)

logger = logging.getLogger(__name__)


class WorksheetAiError(Exception):
    """Base error raised by the Gemini / Bhashini worksheet pipeline."""


class WorksheetAiTimeoutError(WorksheetAiError):
    """Raised when Gemini structured output generation exceeds timeout."""


class WorksheetAiUpstreamError(WorksheetAiError):
    """Raised when Gemini returns an invalid payload or upstream error."""


class WorksheetService:
    """
    Universal Any-Language -> Any-Language Worksheet Engine:
      - Google Gemini (`google-genai` SDK) with strict Structured JSON Outputs (`response_schema=WorksheetResponse`).
      - Automatic Unicode script detection when `source_language == 'auto'`.
      - Optional Bhashini (IndicTrans2) cross-verification & enrichment for low-resource Indian languages
        (ks, mni, sd, doi, mai, sat, brx, kok) with graceful timeout fallback.
    """

    def __init__(
        self,
        bhashini_service: Optional[BhashiniService] = None,
        settings: Optional[Settings] = None,
        genai_client: Optional[genai.Client] = None,
    ) -> None:
        self.settings = settings or get_settings()
        self.bhashini_service = bhashini_service or BhashiniService(settings=self.settings)
        self._client = genai_client

    def _get_client(self) -> genai.Client:
        if self._client is not None:
            return self._client
        if not self.settings.has_gemini_key:
            raise WorksheetAiUpstreamError(
                "GEMINI_API_KEY is not configured in backend/.env."
            )
        self._client = genai.Client(api_key=self.settings.gemini_api_key.strip())
        return self._client

    def _build_system_prompt(self, req: WorksheetRequest, source_lang: str) -> str:
        src_desc = format_language_descriptor(source_lang)
        tgt_desc = format_language_descriptor(req.target_language)
        short_answer_rule = (
            "Generate exactly 2 short_answers with kid-friendly 1–2 sentence model answers."
            if req.grade >= 3
            else "Keep short_answers empty ([]) for Grades 1–2 so young readers focus on visual/objective practice."
        )
        mode_guidance = (
            "The user pasted a textbook passage. Ground EVERY summary, vocabulary term, and comprehension "
            "question strictly in facts present in that passage."
            if req.input_mode == InputMode.TEXTBOOK_PASSAGE
            else "The user provided a concise topic title. Create a complete, accurate NCERT/State Board "
                 f"Grade {req.grade} classroom lesson worksheet for this topic."
        )

        return (
            "You are a Master Indian Primary School (Grades 1–5) Bilingual Curriculum Architect aligned with "
            "NEP 2020 and NCERT / State Board pedagogy.\n\n"
            f"DIRECTION: Bridge SOURCE LANGUAGE {src_desc} -> TARGET LANGUAGE {tgt_desc}.\n"
            f"GRADE & DIFFICULTY: Grade {req.grade} | Difficulty: {req.difficulty.value}.\n"
            f"INPUT MODE: {mode_guidance}\n\n"
            "NON-NEGOTIABLE QUALITY & SCRIPT RULES:\n"
            f"1. NATIVE SCRIPTS ONLY: Write every `*_source` field strictly in authentic {src_desc} native script "
            f"and every `*_target` field strictly in authentic {tgt_desc} native script. NEVER output Romanized "
            "transliteration inside `*_source` or `*_target` fields — ONLY put phonetic pronunciation guides inside "
            "`vocabulary_bridge[*].pronunciation_hint`.\n"
            "2. INDIAN PRIMARY PEDAGOGY: Use warm, encouraging language, short sentences, and culturally familiar "
            "Indian daily-life examples (monsoon rain, neem/mango trees, village/town bazaar, rangoli, Indian rupees, rivers).\n"
            "3. EXACT SECTION COUNTS:\n"
            "   - `concept_summary`: 2–3 clear sentences side-by-side in source and target language.\n"
            "   - `vocabulary_bridge`: 4 to 6 essential terms with phonetic pronunciation_hint and simple meaning_target.\n"
            "   - `mcq_questions`: 3 to 5 items, each with exactly 4 `options_source` and 4 matching `options_target`, "
            "valid `correct_index` (0–3), and concise bilingual explanations.\n"
            "   - `fill_in_blanks`: 3 to 4 items containing `____` in BOTH `sentence_source` and `sentence_target`, "
            "exact `answer_source`, exact `answer_target`, and a 4-item `hint_bank` in target language that includes `answer_target`.\n"
            "   - `match_pairs`: exactly 4 pairs (`left_source` in source language mapped to `right_target` in target language).\n"
            "   - `true_false`: 2 to 3 unambiguous statements with `is_true` and `explanation_target`.\n"
            f"   - `short_answers`: {short_answer_rule}\n"
            "4. STRICT JSON: Output ONLY valid UTF-8 JSON matching the provided response schema."
        )

    def _build_user_prompt(self, req: WorksheetRequest, source_lang: str) -> str:
        return (
            f"source_language: {source_lang}\n"
            f"target_language: {req.target_language}\n"
            f"grade: {req.grade}\n"
            f"difficulty: {req.difficulty.value}\n"
            f"input_mode: {req.input_mode.value}\n"
            f"topic_or_text:\n\"\"\"\n{req.topic_or_text}\n\"\"\"\n"
        )

    async def _enrich_low_resource_with_bhashini(
        self,
        worksheet: WorksheetResponse,
        source_lang: str,
        target_lang: str,
    ) -> WorksheetResponse:
        if target_lang not in LOW_RESOURCE_LANGUAGES or source_lang == target_lang:
            return worksheet
        if not self.bhashini_service.is_configured:
            return worksheet

        sources: List[str] = [
            worksheet.metadata.title_source,
            worksheet.concept_summary.summary_source,
        ] + [v.term_source for v in worksheet.vocabulary_bridge]

        try:
            translated = await self.bhashini_service.translate_batch(
                texts=sources,
                source_lang=source_lang,
                target_lang=target_lang,
            )
            if len(translated) == len(sources):
                if translated[0]:
                    worksheet.metadata.title_target = translated[0]
                if translated[1]:
                    worksheet.concept_summary.summary_target = translated[1]
                for idx, vocab in enumerate(worksheet.vocabulary_bridge):
                    if translated[idx + 2]:
                        vocab.term_target = translated[idx + 2]
        except BhashiniError as exc:
            logger.warning(
                "Bhashini low-resource verification fallback for %s->%s: %s",
                source_lang,
                target_lang,
                exc,
            )
        return worksheet

    async def generate_worksheet(self, request: WorksheetRequest) -> Tuple[WorksheetResponse, str]:
        """Generate a schema-validated cross-lingual worksheet and return `(WorksheetResponse, resolved_source_lang)`."""
        resolved_source = (
            detect_language_code(request.topic_or_text)
            if request.source_language == "auto"
            else request.source_language
        )

        client = self._get_client()
        config = types.GenerateContentConfig(
            system_instruction=self._build_system_prompt(request, resolved_source),
            response_mime_type="application/json",
            response_schema=WorksheetResponse,
            temperature=0.35,
        )
        user_prompt = self._build_user_prompt(request, resolved_source)

        last_err: Optional[Exception] = None
        worksheet: Optional[WorksheetResponse] = None

        for attempt in range(self.settings.ai_max_retries + 1):
            try:
                response = await asyncio.wait_for(
                    client.aio.models.generate_content(
                        model=self.settings.gemini_model,
                        contents=user_prompt,
                        config=config,
                    ),
                    timeout=self.settings.ai_timeout_seconds,
                )

                parsed = getattr(response, "parsed", None)
                if isinstance(parsed, WorksheetResponse):
                    worksheet = parsed
                    break

                raw_text = (getattr(response, "text", None) or "").strip()
                if not raw_text:
                    raise WorksheetAiUpstreamError("Gemini returned an empty response body.")
                worksheet = WorksheetResponse.model_validate_json(raw_text)
                break

            except asyncio.TimeoutError:
                last_err = WorksheetAiTimeoutError(
                    f"Worksheet AI generation timed out after {self.settings.ai_timeout_seconds}s"
                )
                logger.warning("Gemini worksheet timeout (attempt %d/%d)", attempt + 1, self.settings.ai_max_retries + 1)
            except ValidationError as exc:
                last_err = WorksheetAiUpstreamError(f"Gemini JSON failed schema validation: {exc}")
                logger.warning("Schema validation retry %d/%d: %s", attempt + 1, self.settings.ai_max_retries + 1, exc)
            except Exception as exc:
                last_err = (
                    exc
                    if isinstance(exc, WorksheetAiError)
                    else WorksheetAiUpstreamError(f"Gemini upstream error: {exc}")
                )
                logger.warning("Gemini worksheet error (attempt %d/%d): %s", attempt + 1, self.settings.ai_max_retries + 1, exc)

            if attempt < self.settings.ai_max_retries:
                await asyncio.sleep(0.75 * (2**attempt))

        if worksheet is None:
            assert last_err is not None
            raise last_err

        # Enforce exact metadata invariants
        worksheet.metadata.source_language = resolved_source
        worksheet.metadata.target_language = request.target_language
        worksheet.metadata.grade = request.grade
        worksheet.metadata.difficulty = request.difficulty
        worksheet.metadata.generated_mode = GeneratedMode.ONLINE_AI

        worksheet = await self._enrich_low_resource_with_bhashini(
            worksheet=worksheet,
            source_lang=resolved_source,
            target_lang=request.target_language,
        )
        return worksheet, resolved_source
