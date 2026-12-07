from __future__ import annotations

import asyncio
import logging
from dataclasses import dataclass
from typing import Dict, List, Optional, Tuple

import httpx

from config import Settings, get_settings

logger = logging.getLogger(__name__)


class BhashiniError(Exception):
    """Base error raised by the Bhashini IndicTrans2 translation service."""


class BhashiniTimeoutError(BhashiniError):
    """Raised when Bhashini ULCA or inference API times out."""


class BhashiniUpstreamError(BhashiniError):
    """Raised when Bhashini returns HTTP >= 400 or an invalid payload."""


@dataclass(frozen=True)
class _CachedPipeline:
    callback_url: str
    auth_header: str
    auth_value: str
    service_id: str


class BhashiniService:
    """
    Async MeitY Bhashini (IndicTrans2) client powering `POST /translate` and
    low-resource language verification/enrichment inside `WorksheetService`.
    """

    def __init__(
        self,
        settings: Optional[Settings] = None,
        max_retries: Optional[int] = None,
    ) -> None:
        self.settings = settings or get_settings()
        self.max_retries = max_retries if max_retries is not None else self.settings.ai_max_retries
        self._pipeline_cache: Dict[Tuple[str, str], _CachedPipeline] = {}

    @property
    def is_configured(self) -> bool:
        return self.settings.has_bhashini_credentials

    async def _discover_pipeline(
        self,
        client: httpx.AsyncClient,
        source_lang: str,
        target_lang: str,
    ) -> _CachedPipeline:
        key = (source_lang, target_lang)
        if key in self._pipeline_cache:
            return self._pipeline_cache[key]

        payload = {
            "pipelineTasks": [
                {
                    "taskType": "translation",
                    "config": {
                        "language": {
                            "sourceLanguage": source_lang,
                            "targetLanguage": target_lang,
                        }
                    },
                }
            ],
            "pipelineRequestConfig": {"pipelineId": self.settings.bhashini_pipeline_id},
        }
        headers = {
            "userID": self.settings.bhashini_user_id.strip(),
            "ulcaApiKey": self.settings.bhashini_ulca_api_key.strip(),
            "Content-Type": "application/json; charset=utf-8",
        }

        resp = await client.post(self.settings.bhashini_config_url, json=payload, headers=headers)
        if resp.status_code >= 400:
            raise BhashiniUpstreamError(
                f"Bhashini pipeline discovery failed (HTTP {resp.status_code}): {resp.text[:240]}"
            )

        body = resp.json()
        try:
            endpoint = body["pipelineInferenceAPIEndPoint"]
            auth = endpoint["inferenceApiKey"]
            service_id = body["pipelineResponseConfig"][0]["config"][0]["serviceId"]
            cached = _CachedPipeline(
                callback_url=endpoint["callbackUrl"],
                auth_header=auth["name"],
                auth_value=auth["value"],
                service_id=service_id,
            )
        except (KeyError, IndexError, TypeError) as exc:
            raise BhashiniUpstreamError(f"Malformed Bhashini discovery response: {exc}") from exc

        self._pipeline_cache[key] = cached
        return cached

    async def translate_batch(
        self,
        texts: List[str],
        source_lang: str,
        target_lang: str,
    ) -> List[str]:
        if not texts:
            return []
        if source_lang == target_lang:
            return list(texts)
        if not self.is_configured:
            raise BhashiniUpstreamError(
                "Bhashini credentials (BHASHINI_USER_ID / BHASHINI_ULCA_API_KEY) are not configured."
            )

        timeout = httpx.Timeout(self.settings.bhashini_timeout_seconds, connect=6.0)
        last_error: Optional[Exception] = None

        for attempt in range(self.max_retries + 1):
            try:
                async with httpx.AsyncClient(timeout=timeout) as client:
                    pipeline = await self._discover_pipeline(client, source_lang, target_lang)

                    compute_body = {
                        "pipelineTasks": [
                            {
                                "taskType": "translation",
                                "config": {
                                    "language": {
                                        "sourceLanguage": source_lang,
                                        "targetLanguage": target_lang,
                                    },
                                    "serviceId": pipeline.service_id,
                                },
                            }
                        ],
                        "inputData": {"input": [{"source": t} for t in texts]},
                    }
                    compute_headers = {
                        pipeline.auth_header: pipeline.auth_value,
                        "Content-Type": "application/json; charset=utf-8",
                    }

                    resp = await client.post(
                        pipeline.callback_url,
                        json=compute_body,
                        headers=compute_headers,
                    )
                    if resp.status_code >= 400:
                        raise BhashiniUpstreamError(
                            f"Bhashini inference error (HTTP {resp.status_code}): {resp.text[:240]}"
                        )

                    data = resp.json()
                    outputs = data["pipelineResponse"][0]["output"]
                    translated = [str(item.get("target", "")).strip() for item in outputs]
                    if len(translated) != len(texts):
                        raise BhashiniUpstreamError(
                            f"Bhashini output size mismatch: expected {len(texts)}, got {len(translated)}"
                        )
                    return translated

            except httpx.TimeoutException:
                last_error = BhashiniTimeoutError(
                    f"Bhashini timed out after {self.settings.bhashini_timeout_seconds}s"
                )
                logger.warning("Bhashini timeout (attempt %d/%d)", attempt + 1, self.max_retries + 1)
            except (httpx.HTTPError, KeyError, IndexError, ValueError, BhashiniUpstreamError) as exc:
                last_error = exc if isinstance(exc, BhashiniError) else BhashiniUpstreamError(str(exc))
                logger.warning("Bhashini failure (attempt %d/%d): %s", attempt + 1, self.max_retries + 1, exc)

            if attempt < self.max_retries:
                await asyncio.sleep(0.5 * (2**attempt))

        assert last_error is not None
        raise last_error

    async def translate(self, text: str, source_lang: str, target_lang: str) -> str:
        outputs = await self.translate_batch([text], source_lang, target_lang)
        return outputs[0] if outputs else text
