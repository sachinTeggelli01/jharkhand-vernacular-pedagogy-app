from __future__ import annotations

import asyncio
import logging
from typing import Optional, Tuple

from google import genai
from google.genai import types
from pydantic import ValidationError

from config import Settings, get_settings
from schemas import FlashcardDeckOutput, FlashcardGenerateRequest
from services.language_utils import detect_language_code, format_language_descriptor
from services.worksheet_service import WorksheetAiTimeoutError, WorksheetAiUpstreamError

logger = logging.getLogger(__name__)


class FlashcardService:
    """Structured Bilingual Flashcard Deck Generator powered by Google Gemini (`google-genai`)."""

    def __init__(
        self,
        settings: Optional[Settings] = None,
        genai_client: Optional[genai.Client] = None,
    ) -> None:
        self.settings = settings or get_settings()
        self._client = genai_client

    def _get_client(self) -> genai.Client:
        if self._client is not None:
            return self._client
        if not self.settings.has_gemini_key:
            raise WorksheetAiUpstreamError("GEMINI_API_KEY is not configured in backend/.env.")
        self._client = genai.Client(api_key=self.settings.gemini_api_key.strip())
        return self._client

    async def generate_deck(
        self, request: FlashcardGenerateRequest
    ) -> Tuple[FlashcardDeckOutput, str]:
        resolved_source = (
            detect_language_code(request.topic_or_text)
            if request.source_lang == "auto"
            else request.source_lang
        )
        src_desc = format_language_descriptor(resolved_source)
        tgt_desc = format_language_descriptor(request.target_lang)

        system_prompt = (
            f"You are an Indian primary school teacher creating Grade {request.grade} bilingual study flashcards "
            f"bridging {src_desc} -> {tgt_desc}.\n"
            "Rules:\n"
            f"1. Write `front` strictly in authentic {src_desc} native script.\n"
            f"2. Write `back` and `example_sentence_target` strictly in authentic {tgt_desc} native script.\n"
            "3. Put a simple phonetic guide inside `pronunciation_hint`.\n"
            "4. Keep every card short, clear, and joyful for ages 6–11.\n"
            "5. Output ONLY valid UTF-8 JSON matching the schema."
        )
        user_prompt = (
            f"Deck Name: {request.deck_name}\n"
            f"Card Count: {request.card_count}\n"
            f"Grade: {request.grade}\n"
            f"Topic / Passage: {request.topic_or_text}\n"
        )

        client = self._get_client()
        config = types.GenerateContentConfig(
            system_instruction=system_prompt,
            response_mime_type="application/json",
            response_schema=FlashcardDeckOutput,
            temperature=0.35,
        )

        last_err: Optional[Exception] = None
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
                if isinstance(parsed, FlashcardDeckOutput):
                    return parsed, resolved_source
                raw_text = (getattr(response, "text", None) or "").strip()
                if not raw_text:
                    raise WorksheetAiUpstreamError("Gemini returned an empty flashcard deck.")
                return FlashcardDeckOutput.model_validate_json(raw_text), resolved_source
            except asyncio.TimeoutError:
                last_err = WorksheetAiTimeoutError(
                    f"Flashcard generation timed out after {self.settings.ai_timeout_seconds}s"
                )
            except (ValidationError, Exception) as exc:
                last_err = WorksheetAiUpstreamError(f"Flashcard generation failed: {exc}")
                logger.warning("Flashcard generation attempt %d failed: %s", attempt + 1, exc)

            if attempt < self.settings.ai_max_retries:
                await asyncio.sleep(0.75 * (2**attempt))

        assert last_err is not None
        raise last_err
