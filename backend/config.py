from __future__ import annotations

from functools import lru_cache
from typing import List

from pydantic_settings import BaseSettings, SettingsConfigDict


class Settings(BaseSettings):
    """Centralized, type-safe application configuration loaded from environment / `.env`."""

    model_config = SettingsConfigDict(
        env_file=".env",
        env_file_encoding="utf-8",
        extra="ignore",
    )

    # Google Gemini (google-genai SDK)
    gemini_api_key: str = ""
    gemini_model: str = "gemini-2.5-flash"

    # Bhashini (IndicTrans2)
    bhashini_user_id: str = ""
    bhashini_ulca_api_key: str = ""
    bhashini_pipeline_id: str = "64392f96daac500b55c543cd"
    bhashini_config_url: str = (
        "https://meity-auth.ulcacontrib.org/ulca/apis/v0/model/getModelsPipeline"
    )
    bhashini_timeout_seconds: float = 12.0

    # Persistence
    database_url: str = "sqlite:///./learn_in_your_own_language.db"

    # Reliability & CORS
    ai_timeout_seconds: float = 40.0
    ai_max_retries: int = 2
    allowed_origins: str = "*"
    log_level: str = "INFO"

    @property
    def cors_origins_list(self) -> List[str]:
        origins = [o.strip() for o in self.allowed_origins.split(",") if o.strip()]
        return origins or ["*"]

    @property
    def has_gemini_key(self) -> bool:
        k = self.gemini_api_key.strip()
        return bool(k and not k.startswith("your_"))

    @property
    def has_bhashini_credentials(self) -> bool:
        u = self.bhashini_user_id.strip()
        k = self.bhashini_ulca_api_key.strip()
        return bool(u and k and not u.startswith("your_") and not k.startswith("your_"))


@lru_cache(maxsize=1)
def get_settings() -> Settings:
    return Settings()
