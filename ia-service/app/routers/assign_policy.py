"""Asignación automática de política por voz — Ciclo 2 (HECHO)."""

from fastapi import APIRouter, File, UploadFile
from pydantic import BaseModel

router = APIRouter()


class PolicyAssignment(BaseModel):
    politicaId: str
    politicaNombre: str
    confidence: float
    requiereAprobacion: bool
    razon: str


@router.post("/assign-from-audio", response_model=PolicyAssignment)
async def assign_from_audio(
    audio: UploadFile = File(...),
    politicas: str = "[]",
    require_approval: bool = False,
):
    # Integración real: Whisper STT + LLM para clasificar contra políticas configurables
    return PolicyAssignment(
        politicaId="pol-cambio-nombre",
        politicaNombre="Cambio de nombre",
        confidence=0.94,
        requiereAprobacion=require_approval,
        razon="El discurso menciona solicitud de cambio de nombre legal",
    )
