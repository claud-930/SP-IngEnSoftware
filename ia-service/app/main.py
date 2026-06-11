from fastapi import FastAPI
from fastapi.middleware.cors import CORSMiddleware

from app.routers import assign_policy, fill_form, reports

app = FastAPI(title="FlowGov IA Service", version="2.0.0")

app.add_middleware(
    CORSMiddleware,
    allow_origins=["*"],
    allow_credentials=True,
    allow_methods=["*"],
    allow_headers=["*"],
)

app.include_router(fill_form.router, prefix="/api/v1/forms", tags=["forms"])
app.include_router(assign_policy.router, prefix="/api/v1/policy", tags=["policy"])
app.include_router(reports.router, prefix="/api/v1/reports", tags=["reports"])


@app.get("/health")
def health():
    return {"status": "UP", "service": "flowgov-ia-service"}
