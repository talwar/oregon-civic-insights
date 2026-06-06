# Oregon Civic Insights

Analytics companion to the **Oregon Citizen Services** portal — the analytics layer on top of citizen services. Three small microservices (Java, Python, Node.js) expose public-records lookup, citizen-service insights, and report generation.

---

## ⚠️ INTENTIONALLY VULNERABLE — DEMO USE ONLY

> **This repository CONTAINS KNOWN VULNERABLE DEPENDENCIES for the express purpose of demonstrating IBM Concert's vulnerability scanning and risk correlation capabilities.**
>
> **DO NOT DEPLOY TO PRODUCTION. DO NOT USE IN ANY CONTEXT WHERE REAL DATA OR REAL USERS WILL TOUCH IT.**
>
> All vulnerabilities are deliberate. The pinned dependency versions map to real, public CVEs (listed below). No live exploit payloads are embedded in this repository — only the vulnerable dependency versions and the code paths that reach them. See `SECURITY.md`.

---

## Architecture

```mermaid
graph TD
    Portal[Oregon Citizen Services Portal] --> CivicInsights[Oregon Civic Insights<br/>Analytics Layer]
    CivicInsights --> Java[java-records-api<br/>Spring Boot · :8080<br/>Public Records lookup]
    CivicInsights --> Python[python-insights-api<br/>FastAPI · :8000<br/>311 / transit / utility analytics]
    CivicInsights --> Node[node-reporting-service<br/>Express · :3000<br/>Report generation]

    Concert[IBM Concert] -. scans source via GitHub connector .-> CivicInsights
    Concert -. scans images via registry connector .-> Registry[(Quay.io images)]
    Concert -. correlates runtime via Instana .-> OpenShift[(OpenShift: civic-insights ns)]
```

## Services

| Service | Stack | Port | Theme |
|---------|-------|------|-------|
| `services/java-records-api` | Java 11 / Spring Boot 2.5.6 | 8080 | Public Records lookup API |
| `services/python-insights-api` | Python 3.9 / FastAPI | 8000 | Citizen Insights analytics API |
| `services/node-reporting-service` | Node 14 / Express | 3000 | Report generation service |

## Quick start (local)

```bash
# All three at once
docker-compose up --build

# Or individually — see each service's README
```

| Service | URL |
|---------|-----|
| Java | http://localhost:8080/api/records/health |
| Python | http://localhost:8000/health |
| Node | http://localhost:3000/health |

## Deployment (OpenShift)

```bash
cd kubernetes
# Edit image URLs in the manifests first (see comments), then:
./99-deploy.sh
```

Deploys all three services into the `civic-insights` namespace with Deployment + Service + Route each. See `INSTRUCTIONS.md` for the full push → build → deploy → Concert flow.

## CVEs included

### java-records-api
| CVE | Library | Version | Severity |
|-----|---------|---------|----------|
| CVE-2021-44228 | log4j-core | 2.14.1 | Critical (Log4Shell) |
| CVE-2022-22965 | spring-beans | 5.3.15 | Critical (Spring4Shell) |
| CVE-2020-36518 | jackson-databind | 2.12.0 | High |
| CVE-2022-22978 | spring-security | 5.5.6 | High |
| CVE-2020-13935 | tomcat-embed-core | 9.0.36 | High |

### python-insights-api
| CVE | Library | Version | Severity |
|-----|---------|---------|----------|
| CVE-2023-43804 | urllib3 | 1.26.5 | Critical |
| CVE-2020-1747 | pyyaml | 5.1 | Critical |
| CVE-2018-18074 | requests | 2.19.1 | Critical |
| CVE-2019-10906 | jinja2 | 2.10 | Medium |
| CVE-2018-1000656 | flask | 0.12.2 | High |

### node-reporting-service
| CVE | Library | Version | Severity |
|-----|---------|---------|----------|
| CVE-2021-23337 | lodash | 4.17.11 | Critical |
| CVE-2019-10744 | lodash | 4.17.11 | High |
| CVE-2019-10742 | axios | 0.18.0 | High |
| CVE-2017-18214 | moment | 2.19.2 | Medium |
| CVE-2020-7598 | minimist | 1.2.0 | Medium |

**15 distinct CVEs across 3 services — 5 Critical, 6 High, 4 Medium.**

## License

MIT — see note in `SECURITY.md` about the bundled vulnerable libraries.
