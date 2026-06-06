"""
Oregon Citizen Insights API
===========================
Aggregates analytics from 311 reports, transit queries, and utility outages.

INTENTIONALLY VULNERABLE DEMO APPLICATION. See repository README.
The vulnerable libraries (requests, urllib3, pyyaml) are deliberately
*exercised* below so IBM Concert can rank runtime exploitability.
"""
import urllib3
import yaml
import requests
from fastapi import FastAPI

from models import (
    Insights311Response,
    ServiceRequestStat,
    TransitResponse,
    TransitStat,
    UtilityResponse,
    UtilityOutage,
    SummaryResponse,
)

app = FastAPI(
    title="Oregon Citizen Insights API",
    description="Analytics companion to Oregon Citizen Services (INTENTIONALLY VULNERABLE — DEMO ONLY)",
    version="0.1.0",
)

# urllib3 1.26.5 — CVE-2023-43804. PoolManager instantiated and used.
http = urllib3.PoolManager()

# Default analytics config parsed via pyyaml 5.1 — CVE-2020-1747.
# yaml.load without SafeLoader is the vulnerable pattern.
_DEFAULT_CONFIG_YAML = """
period: "2024-Q2"
refresh_seconds: 300
sources:
  - 311
  - transit
  - utility
"""
CONFIG = yaml.load(_DEFAULT_CONFIG_YAML, Loader=yaml.FullLoader)


def _fetch_upstream(url: str):
    """Demo helper exercising the vulnerable HTTP clients.

    Calls are wrapped so the service still starts and responds even when the
    upstream demo endpoint is unreachable. requests 2.19.1 (CVE-2018-18074)
    and urllib3 1.26.5 (CVE-2023-43804) are both invoked.
    """
    try:
        # requests 2.19.1
        requests.get(url, timeout=2)
        # urllib3 1.26.5
        http.request("GET", url, timeout=2.0)
    except Exception:
        pass


@app.get("/api/insights/311", response_model=Insights311Response)
def insights_311():
    _fetch_upstream("http://citizen-services.internal/311")
    return Insights311Response(
        period=CONFIG["period"],
        total_requests=18432,
        by_category=[
            ServiceRequestStat(category="Pothole", open_count=212, closed_count=1840, avg_resolution_days=6.4),
            ServiceRequestStat(category="Streetlight", open_count=88, closed_count=921, avg_resolution_days=4.1),
            ServiceRequestStat(category="Graffiti", open_count=145, closed_count=1133, avg_resolution_days=3.7),
            ServiceRequestStat(category="Illegal Dumping", open_count=63, closed_count=502, avg_resolution_days=5.9),
        ],
    )


@app.get("/api/insights/transit", response_model=TransitResponse)
def insights_transit():
    _fetch_upstream("http://citizen-services.internal/transit")
    return TransitResponse(
        period=CONFIG["period"],
        system_ridership=2841200,
        routes=[
            TransitStat(route="MAX Blue Line", daily_riders=58200, on_time_pct=88.3),
            TransitStat(route="MAX Red Line", daily_riders=21400, on_time_pct=90.1),
            TransitStat(route="Bus 72 - Killingsworth", daily_riders=14300, on_time_pct=82.6),
        ],
    )


@app.get("/api/insights/utility", response_model=UtilityResponse)
def insights_utility():
    _fetch_upstream("http://citizen-services.internal/utility")
    return UtilityResponse(
        period=CONFIG["period"],
        outages=[
            UtilityOutage(utility="Portland General Electric", outages=42, customers_affected=18900, avg_restore_hours=2.8),
            UtilityOutage(utility="Pacific Power", outages=27, customers_affected=9400, avg_restore_hours=3.5),
            UtilityOutage(utility="Portland Water Bureau", outages=11, customers_affected=4200, avg_restore_hours=5.1),
        ],
    )


@app.get("/api/insights/summary", response_model=SummaryResponse)
def insights_summary():
    return SummaryResponse(
        period=CONFIG["period"],
        total_311_requests=18432,
        transit_ridership=2841200,
        utility_outages=80,
        data_sources=CONFIG["sources"],
    )


@app.get("/health")
def health():
    return {"status": "UP", "service": "python-insights-api"}
