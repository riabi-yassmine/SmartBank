from datetime import date

from fastapi.testclient import TestClient

from app import app
from smartbank_ai.detector import EXPENSE, Tx, detect
from smartbank_ai.evaluation import evaluate


def regular_history():
    txs, next_id = [], 1
    for month in range(1, 13):
        txs.append(Tx(next_id, "REVENU", 1500, date(2026, month, 1), "Salaire")); next_id += 1
        txs.append(Tx(next_id, EXPENSE, 320 + month * 3, date(2026, month, 6), "Alimentation")); next_id += 1
        txs.append(Tx(next_id, EXPENSE, 45 + month % 3 * 5, date(2026, month, 12), "Transport")); next_id += 1
        txs.append(Tx(next_id, EXPENSE, 95, date(2026, month, 18), "Factures")); next_id += 1
    return txs, next_id


def test_regular_history_has_no_alert():
    txs, _ = regular_history()
    assert not any(d.suspicious for d in detect(txs))


def test_unusual_amount_is_flagged_with_reason():
    txs, next_id = regular_history()
    txs.append(Tx(next_id, EXPENSE, 1200, date(2026, 12, 10), "Alimentation"))
    result = {d.id: d for d in detect(txs)}
    assert result[next_id].suspicious
    assert "Alimentation" in result[next_id].reason
    assert sum(d.suspicious for d in result.values()) == 1


def test_large_expense_in_rare_category_is_flagged():
    txs, next_id = regular_history()
    txs.append(Tx(next_id, EXPENSE, 1450, date(2026, 9, 3), "Autres"))
    assert {d.id for d in detect(txs) if d.suspicious} == {next_id}


def test_income_is_never_flagged():
    txs, next_id = regular_history()
    txs.append(Tx(next_id, "REVENU", 9000, date(2026, 12, 1), "Salaire"))
    assert not any(d.suspicious for d in detect(txs))


def test_short_history_gives_no_alert():
    txs = [Tx(i, EXPENSE, 50 if i < 5 else 900, date(2026, 1, i + 1), "Alimentation") for i in range(6)]
    assert not any(d.suspicious for d in detect(txs))


def test_evaluation_meets_quality_targets():
    m = evaluate(users=60)
    assert m.precision >= 0.8
    assert m.recall >= 0.8


def test_api_detect_endpoint():
    txs, next_id = regular_history()
    payload = [{"id": t.id, "type": t.type, "amount": t.amount, "date": t.date.isoformat(), "category": t.category}
               for t in txs]
    payload.append({"id": next_id, "type": EXPENSE, "amount": 1300, "date": "2026-12-10", "category": "Alimentation"})
    response = TestClient(app).post("/anomalies/detect", json={"transactions": payload})
    assert response.status_code == 200
    flagged = [d["id"] for d in response.json() if d["suspicious"]]
    assert flagged == [next_id]
