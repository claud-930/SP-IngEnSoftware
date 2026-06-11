from fastapi.testclient import TestClient

from app.main import app

client = TestClient(app)

SAMPLE = {
    "tramites": [
        {
            "id": "t-001",
            "politicaId": "pol-1",
            "departamento": "tecnico",
            "diasEnCurso": 22,
            "prioridad": 2,
            "estado": "EN_CURSO",
            "currentNodeId": "nodo-3",
        },
        {
            "id": "t-002",
            "politicaId": "pol-2",
            "departamento": "comercial",
            "diasEnCurso": 5,
            "prioridad": 1,
            "estado": "EN_CURSO",
            "currentNodeId": "nodo-1",
        },
    ]
}


def test_health():
    response = client.get("/health")
    assert response.status_code == 200
    assert response.json()["service"] == "flowgov-ml-service"


def test_delay_risk():
    response = client.post("/api/v1/predict/delay-risk", json=SAMPLE["tramites"][0])
    assert response.status_code == 200
    data = response.json()
    assert "riskScore" in data
    assert data["riskLevel"] in ("ALTO", "MEDIO", "BAJO")


def test_priority_recommendation():
    response = client.post("/api/v1/predict/priority", json=SAMPLE)
    assert response.status_code == 200
    data = response.json()
    assert len(data) == 2
    assert data[0]["rank"] == 1


def test_anomaly_detection():
    response = client.post("/api/v1/predict/anomalies", json=SAMPLE)
    assert response.status_code == 200
    assert len(response.json()) == 2


def test_dashboard_insights():
    response = client.post("/api/v1/dashboard/insights", json=SAMPLE)
    assert response.status_code == 200
    data = response.json()
    assert data["totalTramites"] == 2
    assert "modelVersion" in data
