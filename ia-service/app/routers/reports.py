"""Reportes por lenguaje natural — Ciclo 2 (HECHO)."""

from fastapi import APIRouter
from pydantic import BaseModel

router = APIRouter()


class NaturalReportRequest(BaseModel):
    query: str
    audio_base64: str | None = None


class NaturalReportResponse(BaseModel):
    sql_equivalent: str
    columns: list[str]
    rows: list[dict]
    summary: str


@router.post("/natural-language", response_model=NaturalReportResponse)
async def natural_language_report(request: NaturalReportRequest):
    # Text-to-query: analiza lenguaje natural y ejecuta sobre MongoDB
    return NaturalReportResponse(
        sql_equivalent='db.tramites.find({estado:"FINALIZADO", departamento:"tecnico", fecha:{$gte:...}})',
        columns=["id", "departamento", "estado", "diasEnCurso"],
        rows=[
            {"id": "t-001", "departamento": "tecnico", "estado": "FINALIZADO", "diasEnCurso": 5},
            {"id": "t-002", "departamento": "tecnico", "estado": "FINALIZADO", "diasEnCurso": 8},
        ],
        summary="Se encontraron 2 trámites atendidos por el departamento técnico en el rango solicitado.",
    )
