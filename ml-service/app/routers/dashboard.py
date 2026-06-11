from fastapi import APIRouter

from app.routers import predict
from app.schemas import DashboardInsights, TramiteBatchRequest

router = APIRouter()


@router.post("/insights", response_model=DashboardInsights)
def dashboard_insights(request: TramiteBatchRequest):
    delay_risks = [
        predict.predict_delay_risk(t) for t in request.tramites
    ]
    priorities = predict.recommend_priority(request)
    anomalies = predict.detect_anomalies(request)

    high_risk = sum(1 for d in delay_risks if d.riskLevel in ("ALTO", "MEDIO"))
    anomaly_count = sum(1 for a in anomalies if a.isAnomaly)

    return DashboardInsights(
        totalTramites=len(request.tramites),
        highRiskCount=high_risk,
        anomalyCount=anomaly_count,
        topPriority=priorities[:5],
        delayRisks=delay_risks,
        anomalies=[a for a in anomalies if a.isAnomaly],
        modelVersion="tf-2.18-flowgov-v1",
    )
