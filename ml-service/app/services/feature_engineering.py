import hashlib
import numpy as np

DEPARTAMENTOS = {
    "tecnico": 0,
    "comercial": 1,
    "legal": 2,
    "finanzas": 3,
    "atencion": 4,
}

ESTADOS = {
    "EN_CURSO": 0,
    "PENDIENTE": 1,
    "FINALIZADO": 2,
    "CANCELADO": 3,
}


def _hash_bucket(value: str | None, buckets: int = 16) -> float:
    if not value:
        return 0.0
    digest = hashlib.md5(value.encode()).hexdigest()
    return int(digest[:8], 16) % buckets / buckets


def tramite_to_features(tramite: dict) -> np.ndarray:
    dept = DEPARTAMENTOS.get((tramite.get("departamento") or "").lower(), 4)
    estado = ESTADOS.get(tramite.get("estado", "EN_CURSO"), 0)
    dias = float(tramite.get("diasEnCurso", 0))
    prioridad = float(tramite.get("prioridad", 1))
    politica_bucket = _hash_bucket(tramite.get("politicaId"))
    nodo_bucket = _hash_bucket(tramite.get("currentNodeId"))

    return np.array(
        [[dias, prioridad, dept, estado, politica_bucket, nodo_bucket]],
        dtype=np.float32,
    )


def batch_features(tramites: list[dict]) -> np.ndarray:
    if not tramites:
        return np.zeros((0, 6), dtype=np.float32)
    return np.vstack([tramite_to_features(t) for t in tramites])
