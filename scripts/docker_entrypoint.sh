#!/usr/bin/env bash
set -euo pipefail

MODE="${APP_MODE:-all}"

case "$MODE" in
  api)
    echo "[Docker] Starting Vernacular Pedagogy FastAPI Backend on 0.0.0.0:8000"
    cd /app/backend
    exec uvicorn main:app --host 0.0.0.0 --port 8000
    ;;
  simulator)
    echo "[Docker] Starting 100% Offline Jharkhand Classroom Simulator on 0.0.0.0:8765"
    cd /app
    exec python simulator/run_local_demo.py --host 0.0.0.0 --port 8765
    ;;
  all|*)
    echo "[Docker] Starting Classroom Simulator (port 8765) + FastAPI Backend (port 8000)"
    cd /app
    python simulator/run_local_demo.py --host 0.0.0.0 --port 8765 &
    SIM_PID=$!
    cd /app/backend
    uvicorn main:app --host 0.0.0.0 --port 8000 &
    API_PID=$!
    trap "kill $SIM_PID $API_PID 2>/dev/null || true" INT TERM
    wait -n $SIM_PID $API_PID
    EXIT_CODE=$?
    kill $SIM_PID $API_PID 2>/dev/null || true
    exit $EXIT_CODE
    ;;
esac
