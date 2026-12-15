"""Membaca rekaman WAV 16 kHz mono (hasil prepare_audio.py)."""

from __future__ import annotations

from pathlib import Path

import numpy as np

from asrtest.models import SAMPLE_RATE


def read_wav(path: Path) -> np.ndarray:
    import soundfile as sf

    audio, sr = sf.read(str(path), dtype="float32", always_2d=False)
    if sr != SAMPLE_RATE:
        raise ValueError(f"{path} berfrekuensi {sr} Hz; jalankan prepare_audio.py dulu (butuh 16000 Hz)")
    if audio.ndim > 1:
        audio = audio.mean(axis=1)
    return np.ascontiguousarray(audio, dtype=np.float32)
