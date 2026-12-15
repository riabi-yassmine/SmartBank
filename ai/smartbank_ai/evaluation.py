"""Évaluation du détecteur avec la précision et le rappel (CDC 3.8).

Aucune donnée réelle n'est étiquetée « fraude » : on génère donc des
utilisateurs fictifs avec 12 mois de dépenses habituelles, puis on injecte
des anomalies connues (montants anormalement élevés, grosses dépenses dans
une catégorie rare). On compare ensuite les alertes du détecteur à ces
étiquettes.

- Précision = alertes correctes / alertes émises
- Rappel    = anomalies détectées / anomalies injectées
"""

from __future__ import annotations

from dataclasses import dataclass
from datetime import date

import numpy as np

from .detector import EXPENSE, Tx, detect

# Dépenses habituelles : (catégorie, montant typique en TND, nombre par mois)
HABITS = [
    ("Alimentation", 85.0, 4),
    ("Transport", 25.0, 4),
    ("Factures", 95.0, 1),
    ("Loisirs", 45.0, 2),
    ("Santé", 30.0, 1),
]
RARE_CATEGORIES = ["Autres", "Éducation"]


@dataclass(frozen=True)
class Metrics:
    users: int
    transactions: int
    anomalies: int
    alerts: int
    true_positives: int
    precision: float
    recall: float
    f1: float


def generate_user(rng: np.random.Generator, user_index: int, anomaly_rate: float = 0.03):
    """Renvoie (transactions, ids des anomalies injectées) pour un utilisateur fictif."""
    scale = rng.uniform(0.7, 1.6)  # chaque utilisateur a son propre niveau de dépenses
    txs: list[Tx] = []
    anomalies: set[int] = set()
    next_id = user_index * 100_000

    for month in range(1, 13):
        txs.append(Tx(next_id, "REVENU", round(1500 * scale, 2), date(2026, month, 1), "Salaire"))
        next_id += 1
        for category, typical, per_month in HABITS:
            for _ in range(per_month):
                amount = typical * scale * rng.lognormal(0.0, 0.25)
                day = int(rng.integers(2, 28))
                if rng.random() < anomaly_rate:
                    amount *= rng.uniform(3.0, 8.0)  # montant anormal dans une catégorie habituelle
                    anomalies.add(next_id)
                txs.append(Tx(next_id, EXPENSE, round(amount, 2), date(2026, month, day), category))
                next_id += 1
        # Petite dépense ponctuelle normale dans une catégorie rare
        if rng.random() < 0.15:
            category = RARE_CATEGORIES[int(rng.integers(len(RARE_CATEGORIES)))]
            amount = 40 * scale * rng.lognormal(0.0, 0.3)
            txs.append(Tx(next_id, EXPENSE, round(amount, 2), date(2026, month, 15), category))
            next_id += 1
        # Grosse dépense dans une catégorie rare (anomalie)
        if rng.random() < anomaly_rate:
            category = RARE_CATEGORIES[int(rng.integers(len(RARE_CATEGORIES)))]
            amount = 85 * scale * rng.uniform(6.0, 15.0)
            txs.append(Tx(next_id, EXPENSE, round(amount, 2), date(2026, month, 20), category))
            anomalies.add(next_id)
            next_id += 1

    return txs, anomalies


def evaluate(users: int = 200, seed: int = 2026) -> Metrics:
    rng = np.random.default_rng(seed)
    total_tx = total_anomalies = total_alerts = tp = 0

    for u in range(users):
        txs, anomalies = generate_user(rng, u)
        flagged = {d.id for d in detect(txs) if d.suspicious}
        total_tx += len(txs)
        total_anomalies += len(anomalies)
        total_alerts += len(flagged)
        tp += len(flagged & anomalies)

    precision = tp / total_alerts if total_alerts else 0.0
    recall = tp / total_anomalies if total_anomalies else 0.0
    f1 = 2 * precision * recall / (precision + recall) if precision + recall else 0.0
    return Metrics(users, total_tx, total_anomalies, total_alerts, tp,
                   round(precision, 3), round(recall, 3), round(f1, 3))
