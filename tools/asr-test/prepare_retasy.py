#!/usr/bin/env python3
"""Ubah dataset publik RetaSy menjadi WAV 16 kHz mono di data/retasy_wav/.

    pip install -r requirements-dataset.txt
    hf download RetaSy/quranic_audio_dataset --repo-type dataset --local-dir data/retasy
    python prepare_retasy.py
    python run_eval.py --data data/retasy_wav

Lisensi dataset tidak dicantumkan pembuatnya: hanya untuk uji di laptop, jangan disebarkan.
"""

from __future__ import annotations

import shutil
import subprocess
import sys
from collections.abc import Iterator
from pathlib import Path

from asrtest.quran import QuranText
from asrtest.retasy import convert

HERE = Path(__file__).resolve().parent
PARQUET = HERE / "data" / "retasy" / "data"
OUT = HERE / "data" / "retasy_wav"
QURAN = HERE / "data" / "quran-simple-clean.txt"
COLUMNS = ["Surah", "Aya", "final_label", "reciter_id", "duration_ms", "audio"]


def read_rows(files: list[Path]) -> Iterator[dict]:
    import pyarrow.parquet as pq

    for file in files:
        for batch in pq.ParquetFile(file).iter_batches(batch_size=64, columns=COLUMNS):
            yield from batch.to_pylist()


def write_wav(audio: bytes, dst: Path) -> None:
    dst.parent.mkdir(parents=True, exist_ok=True)
    command = ["ffmpeg", "-loglevel", "error", "-y", "-i", "pipe:0"]
    command += ["-ac", "1", "-ar", "16000", "-sample_fmt", "s16", str(dst)]
    subprocess.run(command, input=audio, check=True)


def main() -> int:
    if shutil.which("ffmpeg") is None:
        print("ffmpeg tidak ditemukan. Pasang dulu, lalu ulangi.")
        return 1
    files = sorted(PARQUET.glob("*.parquet"))
    if not files or not QURAN.exists():
        print("Dataset atau teks rujukan belum ada. Lihat keterangan di atas file ini.")
        return 1
    stats = convert(read_rows(files), QuranText.from_file(QURAN), OUT, write_wav)
    for name, count in sorted(stats.items()):
        print(f"{name}: {count}")
    print(f"Hasil di {OUT}")
    return 0


if __name__ == "__main__":
    sys.exit(main())
