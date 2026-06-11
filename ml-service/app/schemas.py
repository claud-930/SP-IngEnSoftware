from typing import Any

from pydantic import BaseModel, Field


class TramiteFeatures(BaseModel):
    id: str
    politicaId: str | None = None
    departamento: str | None = None
    diasEnCurso: int = 0
    prioridad: int = 1
    estado: str = "EN_CURSO"
    currentNodeId: str | None = None


class TramiteBatchRequest(BaseModel):
    tramites: list[TramiteFeatures] = Field(default_factory=list)


class DelayRiskResponse(BaseModel):
    tramiteId: str
    riskScore: float
    riskLevel: str
    predictedDelayDays: int
    confidence: float


class PriorityRecommendation(BaseModel):
    tramiteId: str
    score: float
    rank: int
    reason: str


class AnomalyDetection(BaseModel):
    tramiteId: str
    anomalyScore: float
    isAnomaly: bool
    anomalyType: str
    details: str


class DashboardInsights(BaseModel):
    totalTramites: int
    highRiskCount: int
    anomalyCount: int
    topPriority: list[PriorityRecommendation]
    delayRisks: list[DelayRiskResponse]
    anomalies: list[AnomalyDetection]
    modelVersion: str
