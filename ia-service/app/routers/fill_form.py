"""Llenado de formulario por voz — Ciclo 1/2 (~80% HECHO)."""

from fastapi import APIRouter, File, UploadFile
from pydantic import BaseModel

router = APIRouter()


class FormField(BaseModel):
    name: str
    type: str
    label: str


class FillFormRequest(BaseModel):
    fields: list[FormField]


class FillFormResponse(BaseModel):
    values: dict[str, str | int | float | bool]
    confidence: float


@router.post("/fill-from-audio", response_model=FillFormResponse)
async def fill_from_audio(
    audio: UploadFile = File(...),
    schema_json: str = "[]",
):
    return FillFormResponse(
        values={"motivo": "Solicitud de medidor nuevo", "direccion": "Av. Principal 123"},
        confidence=0.89,
    )
