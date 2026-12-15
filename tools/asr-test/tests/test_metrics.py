import math

from asrtest.metrics import Trial, best_threshold, latency_summary, rate_by_kind, sweep


def trial(kind: str, accept: bool, score: float) -> Trial:
    return Trial("m", "P1", "f.wav", kind, accept, score, score)


TRIALS = [
    *[trial("benar", True, s) for s in (0.99, 0.97, 0.95, 0.93, 0.91, 0.90, 0.89, 0.88, 0.86, 0.60)],
    *[trial("salah", False, s) for s in (0.85, 0.70, 0.50, 0.40, 0.30)],
    *[trial("ayat_lain", False, s) for s in (0.35, 0.30, 0.25, 0.20, 0.10)],
]


def test_sweep_menghitung_tar_dan_far():
    result = {r.threshold: r for r in sweep(TRIALS, thresholds=(0.5, 0.875))}
    assert result[0.875].tar == 0.8  # 8 dari 10 bacaan benar >= 0.875
    assert result[0.875].far == 0.0
    assert result[0.5].tar == 1.0
    assert result[0.5].far == 0.3  # 0.85, 0.70, 0.50 lolos


def test_ambang_terbaik_memenuhi_batas_lolos_salah():
    best = best_threshold(sweep(TRIALS, thresholds=(0.5, 0.6, 0.7, 0.8, 0.86)))
    assert best is not None
    assert best.far <= 0.10
    assert best.threshold == 0.86  # TAR sama dengan 0.8, tetapi lolos-salah lebih kecil
    assert best.tar == 0.9
    assert best.passes


def test_tidak_ada_ambang_yang_memenuhi():
    bad = [trial("salah", False, 0.99), trial("benar", True, 0.5)]
    assert best_threshold(sweep(bad, thresholds=(0.5, 0.9))) is None


def test_rate_per_jenis():
    rates = rate_by_kind(TRIALS, 0.875)
    assert rates["benar"] == 0.8
    assert rates["ayat_lain"] == 0.0


def test_ringkasan_waktu():
    summary = latency_summary([0.1, 0.2, 0.3, 0.4, 1.0])
    assert summary["median"] == 0.3
    assert summary["max"] == 1.0
    assert math.isnan(latency_summary([])["median"])
