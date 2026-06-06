# python-insights-api

Citizen Insights API — part of **Oregon Civic Insights**.

> ⚠️ **INTENTIONALLY VULNERABLE — DEMO USE ONLY.** Pins known-vulnerable dependencies for IBM Concert detection. Do not deploy to production.

## What it does

Aggregates citizen-service analytics: 311 reports, transit ridership, utility outages.

## Endpoints

| Method | Path | Description |
|--------|------|-------------|
| GET | `/api/insights/311` | 311 service-request analytics |
| GET | `/api/insights/transit` | Transit ridership |
| GET | `/api/insights/utility` | Utility outage trends |
| GET | `/api/insights/summary` | Cross-domain summary |
| GET | `/health` | Health check |

## Planted CVEs

| CVE | Library | Version | Severity |
|-----|---------|---------|----------|
| CVE-2023-43804 | urllib3 | 1.26.5 | Critical |
| CVE-2020-1747 | pyyaml | 5.1 | Critical |
| CVE-2018-18074 | requests | 2.19.1 | Critical |
| CVE-2019-10906 | jinja2 | 2.10 | Medium |
| CVE-2018-1000656 | flask | 0.12.2 | High |

The vulnerable `requests`, `urllib3`, and `pyyaml` calls are exercised in `main.py` so the libraries are reachable at runtime.

## Build & run

```bash
# Local
pip install -r requirements.txt
uvicorn main:app --host 0.0.0.0 --port 8000

# Docker
docker build -t civic-insights-python:0.1.0 .
docker run -p 8000:8000 civic-insights-python:0.1.0
```

## Quick test

```bash
curl "http://localhost:8000/api/insights/summary"
curl "http://localhost:8000/health"
```
