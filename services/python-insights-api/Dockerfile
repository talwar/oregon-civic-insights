# ============================================================
# Oregon Citizen Insights API — INTENTIONALLY VULNERABLE DEMO
# Multi-stage build
# ============================================================

# ---- Build stage ----
FROM python:3.9-slim AS build
WORKDIR /build
COPY requirements.txt .
RUN pip install --no-cache-dir --prefix=/install -r requirements.txt

# ---- Runtime stage ----
FROM python:3.9-slim
WORKDIR /app
COPY --from=build /install /usr/local
COPY main.py models.py ./
EXPOSE 8000
CMD ["uvicorn", "main:app", "--host", "0.0.0.0", "--port", "8000"]
