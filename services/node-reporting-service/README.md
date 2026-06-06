# node-reporting-service

Reporting service — part of **Oregon Civic Insights**.

> ⚠️ **INTENTIONALLY VULNERABLE — DEMO USE ONLY.** Pins known-vulnerable dependencies for IBM Concert detection. Do not deploy to production.

## What it does

Generates downloadable citizen-service reports (CSV / JSON) across 311, transit, utility, and records domains.

## Endpoints

| Method | Path | Description |
|--------|------|-------------|
| GET | `/api/reports/list` | List available reports |
| GET | `/api/reports/:id/download` | Download a report (CSV) |
| POST | `/api/reports/generate` | Generate a new report (JSON body) |
| GET | `/api/reports/refresh` | Refresh from upstream (axios) |
| GET | `/health` | Health check |

## Planted CVEs

| CVE | Library | Version | Severity |
|-----|---------|---------|----------|
| CVE-2019-10744 | lodash | 4.17.11 | High |
| CVE-2021-23337 | lodash | 4.17.11 | Critical |
| CVE-2019-10742 | axios | 0.18.0 | High |
| CVE-2017-18214 | moment | 2.19.2 | Medium |
| CVE-2020-7598 | minimist | 1.2.0 | Medium |

`lodash.merge()`, `axios.get()`, `moment()`, and `minimist()` are all exercised in `server.js`.

## Build & run

```bash
# Local
npm install
node server.js

# Docker
docker build -t civic-insights-node:0.1.0 .
docker run -p 3000:3000 civic-insights-node:0.1.0
```

## Quick test

```bash
curl "http://localhost:3000/api/reports/list"
curl "http://localhost:3000/health"
```
