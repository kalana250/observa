from pydantic import BaseModel, Field
from typing import List, Optional
from datetime import datetime
from enum import Enum


class AnomalySeverity(str, Enum):
    LOW = "LOW"
    MEDIUM = "MEDIUM"
    HIGH = "HIGH"
    CRITICAL = "CRITICAL"


class MetricInput(BaseModel):
    server_id: str
    cpu_usage: float = Field(..., ge=0, le=100)
    memory_usage: float = Field(..., ge=0, le=100)
    disk_usage: float = Field(..., ge=0, le=100)
    network_in: int = Field(default=0, ge=0)
    network_out: int = Field(default=0, ge=0)
    timestamp: Optional[datetime] = None


class AnomalyDetectionRequest(BaseModel):
    metrics: List[MetricInput]


class AnomalyResult(BaseModel):
    server_id: str
    is_anomaly: bool
    anomaly_score: float
    severity: AnomalySeverity
    confidence: float
    reason: str
    timestamp: datetime


class AnomalyDetectionResponse(BaseModel):
    results: List[AnomalyResult]
    total_anomalies: int
    processed_at: datetime


class PredictionRequest(BaseModel):
    server_id: str
    historical_data: List[MetricInput]
    prediction_minutes: int = Field(default=30, ge=5, le=120)


class PredictionPoint(BaseModel):
    timestamp: datetime
    predicted_cpu: float
    predicted_memory: float
    confidence: float


class PredictionResponse(BaseModel):
    server_id: str
    predictions: List[PredictionPoint]
    will_breach_threshold: bool
    breach_time: Optional[datetime] = None
    recommendation: str
    generated_at: datetime


class RootCauseRequest(BaseModel):
    incident_id: str
    server_id: str
    affected_metric: str
    incident_time: datetime
    related_metrics: List[MetricInput]


class CauseChain(BaseModel):
    step: int
    description: str
    metric: str
    timestamp: datetime


class RootCauseResponse(BaseModel):
    incident_id: str
    root_cause: str
    confidence: float
    cause_chain: List[CauseChain]
    recommended_fix: str
    similar_incidents_count: int
    analyzed_at: datetime


class ApiResponse(BaseModel):
    success: bool
    message: str
    data: Optional[dict] = None
    timestamp: datetime = Field(default_factory=datetime.now)