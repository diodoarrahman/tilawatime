"""Hitung tingkat diterima/lolos pada berbagai ambang dan tentukan lulus/tidak.

Istilah:
- Diterima benar (TAR): dari bacaan yang benar, berapa persen diterima. Target >= 90%.
- Lolos salah (FAR): dari bacaan salah atau ayat lain, berapa persen ikut diterima. Target <= 10%.
"""

from __future__ import annotations

import statistics
from collections.abc import Iterable, Sequence
from dataclasses import dataclass

TARGET_TAR = 0.90
TARGET_FAR = 0.10
TARGET_SECONDS = 2.0
DEFAULT_THRESHOLDS = tuple(round(0.50 + 0.025 * i, 3) for i in range(19))  # 0.50 .. 0.95


@dataclass(frozen=True)
class Trial:
    """Satu percobaan: satu klip dicocokkan dengan satu teks ayat."""

    model: str
    speaker: str
    clip: str
    kind: str  # benar/berisik/cepat/salah/ayat_lain
    should_accept: bool
    char_score: float
    word_score: float


@dataclass(frozen=True)
class ThresholdResult:
    threshold: float
    tar: float
    far: float
    n_positive: int
    n_negative: int

    @property
    def passes(self) -> bool:
        return self.tar >= TARGET_TAR and self.far <= TARGET_FAR


def _rate(values: Sequence[bool]) -> float:
    return sum(values) / len(values) if values else float("nan")


def sweep(
    trials: Iterable[Trial],
    score: str = "char_score",
    thresholds: Sequence[float] = DEFAULT_THRESHOLDS,
) -> list[ThresholdResult]:
    trials = list(trials)
    positives = [getattr(t, score) for t in trials if t.should_accept]
    negatives = [getattr(t, score) for t in trials if not t.should_accept]
    results = []
    for th in thresholds:
        results.append(
            ThresholdResult(
                threshold=th,
                tar=_rate([s >= th for s in positives]),
                far=_rate([s >= th for s in negatives]),
                n_positive=len(positives),
                n_negative=len(negatives),
            )
        )
    return results


def best_threshold(results: Sequence[ThresholdResult]) -> ThresholdResult | None:
    """Ambang dengan TAR tertinggi yang FAR-nya masih <= target. None bila tidak ada."""
    eligible = [r for r in results if r.far <= TARGET_FAR]
    if not eligible:
        return None
    return max(eligible, key=lambda r: (r.tar, -r.far, -r.threshold))


def rate_by_kind(trials: Iterable[Trial], threshold: float, score: str = "char_score") -> dict[str, float]:
    """Persentase diterima per jenis rekaman pada ambang tertentu."""
    grouped: dict[str, list[bool]] = {}
    for t in trials:
        grouped.setdefault(t.kind, []).append(getattr(t, score) >= threshold)
    return {kind: _rate(v) for kind, v in sorted(grouped.items())}


def latency_summary(seconds: Sequence[float]) -> dict[str, float]:
    if not seconds:
        return {"median": float("nan"), "p90": float("nan"), "max": float("nan")}
    ordered = sorted(seconds)
    p90_index = max(0, round(0.9 * len(ordered)) - 1)
    return {
        "median": statistics.median(ordered),
        "p90": ordered[p90_index],
        "max": ordered[-1],
    }
