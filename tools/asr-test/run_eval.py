#!/usr/bin/env python3
"""Jalankan uji mini: setiap rekaman dikenali oleh setiap model, lalu dinilai.

    python run_eval.py                       # semua model yang sudah diunduh
    python run_eval.py --models quran-asr-small quran-asr-tiny

Hasil:
    results/<waktu>/trials.csv   satu baris per percobaan (untuk dicek manual)
    results/<waktu>/report.md    ringkasan lulus/tidak per model
"""

from __future__ import annotations

import argparse
import csv
import sys
import time
from datetime import datetime
from pathlib import Path

from asrtest import metrics
from asrtest.audio import read_wav
from asrtest.dataset import discover
from asrtest.models import MODELS, SAMPLE_RATE, load
from asrtest.quran import QuranText
from asrtest.text import char_score, normalize, strip_opening, word_score

HERE = Path(__file__).resolve().parent
WAV = HERE / "data" / "wav"
QURAN = HERE / "data" / "quran-simple-clean.txt"
MODELS_ROOT = HERE / "models"
RESULTS = HERE / "results"


def score(hypothesis: str, reference: str) -> tuple[float, float]:
    ref = normalize(reference)
    hyp = strip_opening(normalize(hypothesis), ref)
    return char_score(hyp, ref), word_score(hyp, ref)


def evaluate_model(name, clips, quran, threads, rows) -> tuple[list[metrics.Trial], list[float], float]:
    recognizer = load(MODELS[name], MODELS_ROOT, threads)
    trials: list[metrics.Trial] = []
    latencies: list[float] = []
    audio_seconds = 0.0
    for i, clip in enumerate(clips, start=1):
        audio = read_wav(clip.path)
        start = time.perf_counter()
        hypothesis = recognizer.transcribe(audio)
        elapsed = time.perf_counter() - start
        latencies.append(elapsed)
        audio_seconds += len(audio) / SAMPLE_RATE

        # Percobaan 1: klip dicocokkan dengan ayat yang seharusnya.
        expected = quran.ayah(clip.surah, clip.ayah)
        cs, ws = score(hypothesis, expected)
        trials.append(
            metrics.Trial(name, clip.speaker, clip.path.name, clip.kind, clip.should_accept, cs, ws)
        )
        rows.append(
            [
                name,
                clip.speaker,
                clip.path.name,
                clip.kind,
                f"{clip.surah}:{clip.ayah}",
                int(clip.should_accept),
                f"{cs:.3f}",
                f"{ws:.3f}",
                f"{elapsed:.3f}",
                hypothesis,
            ]
        )

        # Percobaan 2 (hanya untuk bacaan benar): dicocokkan dengan ayat tetangga.
        # Ini meniru pengguna yang membaca ayat lain / melompat dari penanda (BR-06). Harus DITOLAK.
        if clip.should_accept:
            ns, na = quran.neighbour(clip.surah, clip.ayah)
            cs2, ws2 = score(hypothesis, quran.ayah(ns, na))
            trials.append(metrics.Trial(name, clip.speaker, clip.path.name, "ayat_lain", False, cs2, ws2))
            rows.append(
                [
                    name,
                    clip.speaker,
                    clip.path.name,
                    "ayat_lain",
                    f"{ns}:{na}",
                    0,
                    f"{cs2:.3f}",
                    f"{ws2:.3f}",
                    "",
                    hypothesis,
                ]
            )
        print(f"\r[{name}] {i}/{len(clips)}", end="", flush=True)
    print()
    return trials, latencies, audio_seconds


def pct(x: float) -> str:
    return "-" if x != x else f"{x * 100:.1f}%"  # x != x berarti NaN


def report_section(name, trials, latencies, audio_seconds) -> list[str]:
    spec = MODELS[name]
    lines = [f"## {name}", "", f"`{spec.repo_id}` · lisensi {spec.license} · peran: {spec.role}", ""]
    lat = metrics.latency_summary(latencies)
    rtf = sum(latencies) / audio_seconds if audio_seconds else float("nan")
    lines.append(
        f"Waktu per ayat di laptop: median {lat['median']:.2f} d, p90 {lat['p90']:.2f} d, "
        f"maks {lat['max']:.2f} d · RTF {rtf:.3f}"
    )
    lines.append("")
    for score_name, label in (("char_score", "kemiripan huruf"), ("word_score", "kemiripan kata")):
        sweep = metrics.sweep(trials, score_name)
        best = metrics.best_threshold(sweep)
        lines.append(f"### Penilaian dengan {label}")
        lines.append("")
        if best is None:
            lines.append(
                f"**TIDAK LULUS**: tidak ada ambang dengan lolos-salah <= {pct(metrics.TARGET_FAR)}."
            )
        else:
            verdict = "LULUS" if best.passes else "TIDAK LULUS"
            lines.append(
                f"**{verdict}** pada ambang {best.threshold:.3f}: diterima-benar {pct(best.tar)} "
                f"(target >= {pct(metrics.TARGET_TAR)}), lolos-salah {pct(best.far)} "
                f"(target <= {pct(metrics.TARGET_FAR)}), "
                f"{best.n_positive} positif / {best.n_negative} negatif."
            )
            lines.append("")
            lines.append("| Jenis | Diterima |")
            lines.append("|---|---|")
            for kind, rate in metrics.rate_by_kind(trials, best.threshold, score_name).items():
                lines.append(f"| {kind} | {pct(rate)} |")
        lines.append("")
        lines.append("<details><summary>Semua ambang</summary>")
        lines.append("")
        lines.append("| Ambang | Diterima benar | Lolos salah |")
        lines.append("|---|---|---|")
        for r in sweep:
            lines.append(f"| {r.threshold:.3f} | {pct(r.tar)} | {pct(r.far)} |")
        lines.append("")
        lines.append("</details>")
        lines.append("")
    return lines


def main() -> int:
    parser = argparse.ArgumentParser(
        description=__doc__, formatter_class=argparse.RawDescriptionHelpFormatter
    )
    parser.add_argument("--models", nargs="*", default=None, help=f"pilihan: {', '.join(MODELS)}")
    parser.add_argument("--threads", type=int, default=2, help="jumlah thread CPU (HP: 2-4)")
    parser.add_argument("--data", type=Path, default=None, help="folder WAV (bawaan: data/wav)")
    args = parser.parse_args()
    data = args.data or WAV

    if not QURAN.exists():
        print("Teks rujukan belum ada. Jalankan: python download_quran_text.py")
        return 1
    if not data.exists():
        print(f"Belum ada rekaman di {data}. Jalankan: python prepare_audio.py")
        return 1
    quran = QuranText.from_file(QURAN)
    clips = discover(data)
    if not clips:
        print(f"Tidak ada file .wav di {data}/<penutur>/")
        return 1

    names = args.models or [n for n in MODELS if (MODELS_ROOT / n).exists()]
    if not names:
        print("Belum ada model. Jalankan: python download_models.py")
        return 1

    out = RESULTS / datetime.now().strftime("%Y%m%d-%H%M%S")
    out.mkdir(parents=True, exist_ok=True)
    rows: list[list[object]] = []
    speakers = sorted({c.speaker for c in clips})
    report = [
        "# Hasil uji mini verifikasi bacaan",
        "",
        f"Data: {data.resolve().name}. {len(clips)} rekaman dari {len(speakers)} penutur "
        f"({', '.join(speakers[:10])}{', ...' if len(speakers) > 10 else ''}). "
        f"Diuji {datetime.now():%Y-%m-%d %H:%M}, {args.threads} thread CPU.",
        "",
        "Syarat lulus (ADR-0005): diterima-benar >= 90%, lolos-salah <= 10%, < 2 detik per ayat di HP.",
        "Waktu di bawah diukur di laptop; HP kelas menengah bawah biasanya 2-5x lebih lambat.",
        "",
    ]
    for name in names:
        trials, latencies, audio_seconds = evaluate_model(name, clips, quran, args.threads, rows)
        report += report_section(name, trials, latencies, audio_seconds)

    with (out / "trials.csv").open("w", newline="", encoding="utf-8") as fh:
        writer = csv.writer(fh)
        writer.writerow(
            [
                "model",
                "penutur",
                "file",
                "jenis",
                "ayat_dicocokkan",
                "harus_diterima",
                "kemiripan_huruf",
                "kemiripan_kata",
                "detik",
                "hasil_model",
            ]
        )
        writer.writerows(rows)
    (out / "report.md").write_text("\n".join(report), encoding="utf-8")
    print(f"Laporan: {out / 'report.md'}")
    return 0


if __name__ == "__main__":
    sys.exit(main())
