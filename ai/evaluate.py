"""Calcule la précision et le rappel du détecteur d'anomalies.

    python evaluate.py

Les résultats sont aussi écrits dans evaluation_results.json, lu par le service.
"""

import json
from pathlib import Path

from smartbank_ai.evaluation import evaluate

if __name__ == "__main__":
    m = evaluate()
    print("Évaluation du détecteur de transactions inhabituelles")
    print(f"  Utilisateurs fictifs   : {m.users}")
    print(f"  Transactions           : {m.transactions}")
    print(f"  Anomalies injectées    : {m.anomalies}")
    print(f"  Alertes émises         : {m.alerts} (dont {m.true_positives} correctes)")
    print(f"  Précision              : {m.precision:.1%}")
    print(f"  Rappel                 : {m.recall:.1%}")
    print(f"  F1                     : {m.f1:.1%}")

    Path(__file__).with_name("evaluation_results.json").write_text(json.dumps({
        "method": "Isolation Forest (scikit-learn) + écart robuste par catégorie",
        "users": m.users, "transactions": m.transactions, "anomalies": m.anomalies,
        "alerts": m.alerts, "precision": m.precision, "recall": m.recall, "f1": m.f1,
    }, ensure_ascii=False, indent=2), encoding="utf-8")
