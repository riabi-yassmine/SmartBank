"""Détection des transactions inhabituelles (US25).

Principe : une dépense est jugée inhabituelle lorsque son montant s'écarte
fortement des habitudes de l'utilisateur.

1. Score robuste par catégorie : z = (montant - médiane) / (1,4826 x MAD).
   La médiane et la MAD résistent aux valeurs extrêmes, contrairement à la
   moyenne et à l'écart-type.
2. Isolation Forest (scikit-learn), entraîné sur les dépenses de l'utilisateur,
   donne un score d'anomalie global (montant, écart à la catégorie, fréquence
   de la catégorie).

Une transaction est signalée lorsque l'écart à la catégorie est fort ET que le
montant est nettement supérieur à l'habitude. Le score d'Isolation Forest sert
à classer les alertes. Les résultats sont des alertes « à vérifier », jamais
une confirmation de fraude.
"""

from __future__ import annotations

from dataclasses import dataclass
from datetime import date

import numpy as np
from sklearn.ensemble import IsolationForest

EXPENSE = "DEPENSE"

# Seuils (réglés avec evaluate.py sur des données synthétiques étiquetées)
MIN_EXPENSES = 10        # en dessous, pas assez d'historique pour juger
MIN_CATEGORY_SIZE = 4    # en dessous, la catégorie est jugée « rare »
Z_THRESHOLD = 3.5        # écart robuste minimal
RATIO_THRESHOLD = 1.8    # montant minimal par rapport à l'habitude
MIN_GAP = 20.0           # écart minimal en TND (évite d'alerter sur de petits montants)


@dataclass(frozen=True)
class Tx:
    id: int
    type: str
    amount: float
    date: date
    category: str


@dataclass(frozen=True)
class Detection:
    id: int
    suspicious: bool
    score: float
    reason: str | None


def _median_mad(values: np.ndarray) -> tuple[float, float]:
    median = float(np.median(values))
    mad = float(np.median(np.abs(values - median)))
    return median, mad


def _robust_scale(median: float, mad: float) -> float:
    # Plancher : 10 % de la médiane, pour ne pas alerter sur des dépenses
    # très régulières (abonnements) qui varient de quelques dinars.
    return 1.4826 * max(mad, 0.10 * median, 1.0)


def detect(transactions: list[Tx], random_state: int = 42) -> list[Detection]:
    """Analyse les transactions d'un utilisateur et renvoie un résultat par transaction."""
    expenses = [t for t in transactions if t.type == EXPENSE and t.amount > 0]
    results: dict[int, Detection] = {
        t.id: Detection(t.id, False, 0.0, None) for t in transactions
    }
    if len(expenses) < MIN_EXPENSES:
        return [results[t.id] for t in transactions]

    amounts = np.array([t.amount for t in expenses], dtype=float)
    global_median, global_mad = _median_mad(amounts)
    global_scale = _robust_scale(global_median, global_mad)

    by_category: dict[str, list[float]] = {}
    for t in expenses:
        by_category.setdefault(t.category, []).append(t.amount)
    stats = {}
    for name, values in by_category.items():
        arr = np.array(values, dtype=float)
        if len(arr) >= MIN_CATEGORY_SIZE:
            median, mad = _median_mad(arr)
            stats[name] = (median, _robust_scale(median, mad), False)
        else:
            # Catégorie rare : on compare à l'ensemble des dépenses
            stats[name] = (global_median, global_scale, True)

    z_scores = np.empty(len(expenses))
    references = np.empty(len(expenses))
    frequencies = np.empty(len(expenses))
    for i, t in enumerate(expenses):
        median, scale, _ = stats[t.category]
        z_scores[i] = (t.amount - median) / scale
        references[i] = median
        frequencies[i] = len(by_category[t.category]) / len(expenses)

    features = np.column_stack([
        np.log1p(amounts),
        np.clip(z_scores, -10, 10),
        frequencies,
    ])
    forest = IsolationForest(n_estimators=200, contamination="auto", random_state=random_state)
    forest.fit(features)
    # score_samples : plus la valeur est basse, plus le point est isolé.
    iso = -forest.score_samples(features)
    lo, hi = float(iso.min()), float(iso.max())
    iso_norm = (iso - lo) / (hi - lo) if hi > lo else np.zeros_like(iso)

    for i, t in enumerate(expenses):
        median, _, rare = stats[t.category]
        ratio = t.amount / median if median > 0 else float("inf")
        flagged = (
            z_scores[i] >= Z_THRESHOLD
            and ratio >= RATIO_THRESHOLD
            and t.amount - median >= MIN_GAP
        )
        reason = None
        if flagged:
            times = f"{ratio:.1f}".replace(".", ",")
            if rare:
                reason = (
                    f"Dépense élevée dans une catégorie peu utilisée ({t.category}) : "
                    f"{times} fois votre dépense habituelle ({median:.0f} TND)."
                )
            else:
                reason = (
                    f"Montant {times} fois supérieur à vos dépenses habituelles "
                    f"en {t.category} ({median:.0f} TND)."
                )
        score = 0.5 * min(max(z_scores[i], 0.0) / (2 * Z_THRESHOLD), 1.0) + 0.5 * float(iso_norm[i])
        results[t.id] = Detection(t.id, flagged, round(score, 3), reason)

    return [results[t.id] for t in transactions]
