from fastapi import APIRouter

from app.schemas import (
    AnomalyDetection,
    DelayRiskResponse,
    PriorityRecommendation,
    TramiteBatchRequest,
    TramiteFeatures,
)
from app.services.feature_engineering import batch_features, tramite_to_features
from app.services.model_manager import MODEL_VERSION, model_manager

router = APIRouter()


def _risk_level(score: float) -> str:
    if score >= 0.75:
        return "ALTO"
    if score >= 0.45:
        return "MEDIO"
    return "BAJO"


@router.post("/delay-risk", response_model=DelayRiskResponse)
def predict_delay_risk(tramite: TramiteFeatures):
    features = tramite_to_features(tramite.model_dump())
    score, confidence = model_manager.predict_delay(features)
    predicted_days = int(score * 30)

    return DelayRiskResponse(
        tramiteId=tramite.id,
        riskScore=round(score, 4),
        riskLevel=_risk_level(score),
        predictedDelayDays=predicted_days,
        confidence=round(confidence, 4),
    )


@router.post("/priority", response_model=list[PriorityRecommendation])
def recommend_priority(request: TramiteBatchRequest):
    tramites = [t.model_dump() for t in request.tramites]
    features = batch_features(tramites)
    scores = model_manager.predict_priority(features)

    ranked = sorted(
        zip(request.tramites, scores),
        key=lambda x: x[1],
        reverse=True,
    )

    results = []
    for rank, (tramite, score) in enumerate(ranked, start=1):
        reason = "Alta prioridad por antigüedad y carga departamental"
        if tramite.diasEnCurso > 20:
            reason = "Trámite con demora prolongada"
        elif tramite.prioridad >= 3:
            reason = "Prioridad administrativa elevada"

        results.append(
            PriorityRecommendation(
                tramiteId=tramite.id,
                score=round(float(score), 4),
                rank=rank,
                reason=reason,
            )
        )
    return results


@router.post("/anomalies", response_model=list[AnomalyDetection])
def detect_anomalies(request: TramiteBatchRequest):
    tramites = [t.model_dump() for t in request.tramites]
    features = batch_features(tramites)
    scores, predictions = model_manager.detect_anomalies(features)

    results = []
    for tramite, score, pred in zip(request.tramites, scores, predictions):
        is_anomaly = pred == -1
        anomaly_type = "NINGUNA"
        details = "Comportamiento dentro de lo esperado"

        if is_anomaly:
            if tramite.diasEnCurso > 25:
                anomaly_type = "DEMORA_EXTREMA"
                details = f"Trámite lleva {tramite.diasEnCurso} días, fuera del patrón histórico"
            elif tramite.prioridad <= 1 and tramite.diasEnCurso > 15:
                anomaly_type = "PRIORIDAD_INCONSISTENTE"
                details = "Baja prioridad con tiempo excesivo en curso"
            else:
                anomaly_type = "FLUJO_ATIPICO"
                details = "Patrón de proceso atípico detectado por IsolationForest"

        results.append(
            AnomalyDetection(
                tramiteId=tramite.id,
                anomalyScore=round(float(score), 4),
                isAnomaly=is_anomaly,
                anomalyType=anomaly_type,
                details=details,
            )
        )
    return results


@router.get("/model-info")
def model_info():
    return {"version": MODEL_VERSION, "framework": "TensorFlow 2.18", "anomaly": "IsolationForest"}
