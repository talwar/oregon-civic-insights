# java-records-api

Public Records lookup API — part of **Oregon Civic Insights**.

> ⚠️ **INTENTIONALLY VULNERABLE — DEMO USE ONLY.** This service pins known-vulnerable dependency versions so IBM Concert can detect and correlate them. Do not deploy to production.

## What it does

A mock Oregon public-records service. Citizens query public records (permits, contracts, filings, licenses) via REST.

## Endpoints

| Method | Path | Description |
|--------|------|-------------|
| GET | `/api/records/search?q={query}` | Search records by title, agency, case number, or type |
| GET | `/api/records/{id}` | Fetch a single record |
| POST | `/api/records` | Submit a new record (JSON body, jackson deserialization) |
| GET | `/api/records/health` | Health check |

## Planted CVEs

| CVE | Library | Version | Severity |
|-----|---------|---------|----------|
| CVE-2021-44228 | log4j-core | 2.14.1 | Critical (Log4Shell) |
| CVE-2022-22965 | spring-beans | 5.3.15 | Critical (Spring4Shell) |
| CVE-2020-36518 | jackson-databind | 2.12.0 | High |
| CVE-2022-22978 | spring-security | 5.5.6 | High |
| CVE-2020-13935 | tomcat-embed-core | 9.0.36 | High |

## Build & run

```bash
# Local (Maven + JDK 11)
mvn clean package -DskipTests
java -jar target/java-records-api.jar

# Docker
docker build -t civic-insights-java:0.1.0 .
docker run -p 8080:8080 civic-insights-java:0.1.0
```

## Quick test

```bash
curl "http://localhost:8080/api/records/search?q=portland"
curl "http://localhost:8080/api/records/1001"
curl "http://localhost:8080/api/records/health"
```
