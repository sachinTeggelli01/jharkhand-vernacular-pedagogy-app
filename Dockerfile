FROM python:3.12-slim

LABEL org.opencontainers.image.source="https://github.com/sachinTeggelli01/jharkhand-vernacular-pedagogy-app"
LABEL org.opencontainers.image.title="Learn in Your Own Language — Jharkhand Tribal & Vernacular Suite"
LABEL org.opencontainers.image.description="100% Offline Jharkhand Tribal (Santali, Ho, Mundari) & Vernacular Pedagogy API, Interactive Classroom Simulator & Datasets"
LABEL org.opencontainers.image.licenses="MIT"

ENV PYTHONDONTWRITEBYTECODE=1 \
    PYTHONUNBUFFERED=1 \
    APP_MODE=all \
    PYTHONPATH=/app/backend:/app/ml-pipeline

WORKDIR /app

# Install curl for container health checks
RUN apt-get update \
    && apt-get install -y --no-install-recommends curl \
    && rm -rf /var/lib/apt/lists/*

# Install Python dependencies first for clean Docker layer caching
COPY backend/requirements.txt /app/backend/requirements.txt
RUN pip install --no-cache-dir --upgrade pip \
    && pip install --no-cache-dir -r /app/backend/requirements.txt

# Copy project modules & offline Jharkhand datasets
COPY README.md /app/README.md
COPY backend/ /app/backend/
COPY datasets/ /app/datasets/
COPY ml-pipeline/ /app/ml-pipeline/
COPY simulator/ /app/simulator/
COPY tests/ /app/tests/
COPY docs/ /app/docs/
COPY android-app/app/src/main/assets/ /app/android-app/app/src/main/assets/
COPY scripts/docker_entrypoint.sh /app/scripts/docker_entrypoint.sh

# Normalize entrypoint line endings and pre-compile the offline SQLite FTS5 curriculum database
RUN sed -i 's/\r$//' /app/scripts/docker_entrypoint.sh \
    && chmod +x /app/scripts/docker_entrypoint.sh \
    && python /app/ml-pipeline/build_curriculum_db.py

EXPOSE 8000 8765

HEALTHCHECK --interval=30s --timeout=5s --start-period=15s --retries=3 \
    CMD curl -fsS http://127.0.0.1:8000/health || exit 1

ENTRYPOINT ["/app/scripts/docker_entrypoint.sh"]
