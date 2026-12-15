#!/usr/bin/env python3
"""Ubah rekaman dari HP (m4a, ogg/opus WhatsApp, mp3, wav) jadi WAV 16 kHz mono.

    data/raw/<penutur>/<surah>_<ayat>_<jenis>.<ext>  ->  data/wav/<penutur>/<...>.wav

Butuh ffmpeg terpasang (https://ffmpeg.org/download.html). Nama file dicek dulu
supaya kesalahan penamaan ketahuan sebelum evaluasi.
"""

from __future__ import annotations

import shutil
import subprocess
import sys
from pathlib import Path

from asrtest.dataset import parse_name

HERE = Path(__file__).resolve().parent
RAW = HERE / "data" / "raw"
WAV = HERE / "data" / "wav"
AUDIO_SUFFIXES = {".m4a", ".mp3", ".ogg", ".opus", ".wav", ".aac", ".flac", ".3gp", ".amr"}


def main() -> int:
    if shutil.which("ffmpeg") is None:
        print("ffmpeg tidak ditemukan. Pasang dulu, lalu ulangi.")
        return 1
    if not RAW.exists():
        print(f"Folder {RAW} belum ada. Lihat PANDUAN_REKAM.md.")
        return 1

    errors: list[str] = []
    converted = 0
    for speaker_dir in sorted(p for p in RAW.iterdir() if p.is_dir()):
        for src in sorted(speaker_dir.iterdir()):
            if src.suffix.lower() not in AUDIO_SUFFIXES:
                continue
            try:
                parse_name(src, speaker_dir.name)
            except ValueError as exc:
                errors.append(str(exc))
                continue
            dst = WAV / speaker_dir.name / f"{src.stem}.wav"
            dst.parent.mkdir(parents=True, exist_ok=True)
            subprocess.run(
                [
                    "ffmpeg",
                    "-loglevel",
                    "error",
                    "-y",
                    "-i",
                    str(src),
                    "-ac",
                    "1",
                    "-ar",
                    "16000",
                    "-sample_fmt",
                    "s16",
                    str(dst),
                ],
                check=True,
            )
            converted += 1

    print(f"{converted} file diubah ke {WAV}")
    if errors:
        print("\nFile yang dilewati karena namanya salah:")
        for err in errors:
            print(f"  - {err}")
        return 1
    return 0


if __name__ == "__main__":
    sys.exit(main())
