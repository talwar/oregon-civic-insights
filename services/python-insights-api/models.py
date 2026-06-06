"""Pydantic models for the Oregon Citizen Insights API responses."""
from typing import List
from pydantic import BaseModel


class ServiceRequestStat(BaseModel):
    category: str
    open_count: int
    closed_count: int
    avg_resolution_days: float


class Insights311Response(BaseModel):
    period: str
    total_requests: int
    by_category: List[ServiceRequestStat]


class TransitStat(BaseModel):
    route: str
    daily_riders: int
    on_time_pct: float


class TransitResponse(BaseModel):
    period: str
    system_ridership: int
    routes: List[TransitStat]


class UtilityOutage(BaseModel):
    utility: str
    outages: int
    customers_affected: int
    avg_restore_hours: float


class UtilityResponse(BaseModel):
    period: str
    outages: List[UtilityOutage]


class SummaryResponse(BaseModel):
    period: str
    total_311_requests: int
    transit_ridership: int
    utility_outages: int
    data_sources: List[str]
