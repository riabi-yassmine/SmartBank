"""Service IA de SmartBank (FastAPI).

Appelé uniquement par le backend Spring Boot, sur la machine locale :
    uvicorn app:app --host 127.0.0.1 --port 8000

Endpoints :
    GET  /health                 état du service
    POST /anomalies/detect       analyse les transactions d'un utilisateur
    GET  /anomalies/evaluation   précision et rappel du détecteur
"""

from __future__ import annotations

import json
from datetime import date
from functools import lru_cache
from pathlib import Path

from fastapi import FastAPI
from pydantic import BaseModel

from smartbank_ai.detector import Tx, detect
from smartbank_ai.evaluation import evaluate

app = FastAPI(title="SmartBank IA", version="1.0.0")


class TransactionIn(BaseModel):
    id: int
    type: str
    amount: float
    date: date
    category: str


class DetectRequest(BaseModel):
    transactions: list[TransactionIn]


class DetectionOut(BaseModel):
    id: int
    suspicious: bool
    score: float
    reason: str | None


class EvaluationOut(BaseModel):
    method: str
    users: int
    transactions: int
    anomalies: int
    alerts: int
    precision: float
    recall: float
    f1: float


@app.get("/health")
def health() -> dict:
    return {"status": "UP"}


@app.post("/anomalies/detect", response_model=list[DetectionOut])
def detect_anomalies(request: DetectRequest) -> list[DetectionOut]:
    txs = [Tx(t.id, t.type, t.amount, t.date, t.category) for t in request.transactions]
    return [DetectionOut(**d.__dict__) for d in detect(txs)]


RESULTS_FILE = Path(__file__).with_name("evaluation_results.json")


@lru_cache(maxsize=1)
def _evaluation() -> EvaluationOut:
    # Résultats produits par « python evaluate.py » (le calcul prend ~30 s) ;
    # recalculés seulement si le fichier est absent.
    if RESULTS_FILE.exists():
        return EvaluationOut(**json.loads(RESULTS_FILE.read_text(encoding="utf-8")))
    m = evaluate()
    return EvaluationOut(
        method="Isolation Forest (scikit-learn) + écart robuste par catégorie",
        users=m.users, transactions=m.transactions, anomalies=m.anomalies,
        alerts=m.alerts, precision=m.precision, recall=m.recall, f1=m.f1,
    )


@app.get("/anomalies/evaluation", response_model=EvaluationOut)
def evaluation() -> EvaluationOut:
    return _evaluation()
