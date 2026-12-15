"""Pembungkus model pengenal bacaan. Semua model punya bentuk yang sama: audio 16 kHz -> teks.

Paket berat (sherpa-onnx, onnxruntime) di-import di dalam fungsi supaya test unit
bisa jalan tanpa memasangnya.
"""

from __future__ import annotations

import hashlib
import json
from dataclasses import dataclass
from pathlib import Path
from typing import Protocol

import numpy as np

from asrtest.ctc import greedy_decode, load_vocab

SAMPLE_RATE = 16_000


class Recognizer(Protocol):
    name: str

    def transcribe(self, audio: np.ndarray) -> str: ...


@dataclass(frozen=True)
class ModelSpec:
    """Keterangan satu model kandidat: dari mana diunduh dan file apa yang dibutuhkan."""

    name: str
    repo_id: str
    files: tuple[str, ...]
    kind: str  # "sherpa_ctc" atau "onnx_ctc"
    license: str
    role: str


MODELS: dict[str, ModelSpec] = {
    "quran-asr-small": ModelSpec(
        name="quran-asr-small",
        repo_id="Abdou/quran-asr-small",
        files=("model.int8.onnx", "tokens.txt"),
        kind="sherpa_ctc",
        license="MIT",
        role="calon utama",
    ),
    "quran-asr-tiny": ModelSpec(
        name="quran-asr-tiny",
        repo_id="Abdou/quran-asr-tiny",
        files=("model.int8.onnx", "tokens.txt"),
        kind="sherpa_ctc",
        license="MIT",
        role="cadangan HP lemah",
    ),
    "tilawi": ModelSpec(
        name="tilawi",
        repo_id="muhdur/tilawi-fastconformer-quran",
        files=("fastconformer_full_mixed.onnx", "vocab.json", "SHA256SUMS"),
        kind="onnx_ctc",
        license="CC-BY-4.0",
        role="pembanding",
    ),
}


def sha256(path: Path) -> str:
    digest = hashlib.sha256()
    with path.open("rb") as fh:
        for chunk in iter(lambda: fh.read(1 << 20), b""):
            digest.update(chunk)
    return digest.hexdigest()


class SherpaCtcRecognizer:
    """Model Conformer-CTC berformat sherpa-onnx (quran-asr-small / tiny)."""

    def __init__(self, name: str, model_dir: Path, num_threads: int = 2):
        import sherpa_onnx

        self.name = name
        self._rec = sherpa_onnx.OfflineRecognizer.from_zipformer_ctc(
            model=str(model_dir / "model.int8.onnx"),
            tokens=str(model_dir / "tokens.txt"),
            num_threads=num_threads,
        )

    def transcribe(self, audio: np.ndarray) -> str:
        stream = self._rec.create_stream()
        stream.accept_waveform(SAMPLE_RATE, audio)
        self._rec.decode_stream(stream)
        return stream.result.text


class OnnxCtcRecognizer:
    """Model ONNX yang menerima audio mentah dan mengeluarkan log-probabilitas CTC (Tilawi).

    Masukan: audio float32 [1, N] + panjang int64 [1]. Keluaran: [1, T, V]. Token blank = indeks terakhir.
    """

    def __init__(self, name: str, model_dir: Path, num_threads: int = 2):
        import onnxruntime as ort

        self.name = name
        options = ort.SessionOptions()
        options.intra_op_num_threads = num_threads
        onnx_files = sorted(model_dir.glob("*.onnx"))
        if not onnx_files:
            raise FileNotFoundError(f"Tidak ada file .onnx di {model_dir}")
        self._session = ort.InferenceSession(
            str(onnx_files[0]), sess_options=options, providers=["CPUExecutionProvider"]
        )
        self._vocab = load_vocab(json.loads((model_dir / "vocab.json").read_text(encoding="utf-8")))
        inputs = self._session.get_inputs()
        self._audio_input = next(i.name for i in inputs if "len" not in i.name.lower())
        self._length_input = next((i.name for i in inputs if "len" in i.name.lower()), None)

    def transcribe(self, audio: np.ndarray) -> str:
        feeds = {self._audio_input: audio.astype(np.float32)[np.newaxis, :]}
        if self._length_input:
            feeds[self._length_input] = np.array([audio.shape[0]], dtype=np.int64)
        logprobs = self._session.run(None, feeds)[0]
        if logprobs.ndim == 3:
            logprobs = logprobs[0]
        blank_id = logprobs.shape[-1] - 1
        vocab = self._vocab + [""] * max(0, logprobs.shape[-1] - len(self._vocab))
        return greedy_decode(logprobs.argmax(axis=-1).tolist(), vocab, blank_id)


def load(spec: ModelSpec, models_root: Path, num_threads: int = 2) -> Recognizer:
    model_dir = models_root / spec.name
    missing = [f for f in spec.files if not (model_dir / f).exists()]
    if missing:
        raise FileNotFoundError(
            f"File model {spec.name} belum ada: {missing}. Jalankan: python download_models.py"
        )
    verify_checksums(model_dir)
    if spec.kind == "sherpa_ctc":
        return SherpaCtcRecognizer(spec.name, model_dir, num_threads)
    if spec.kind == "onnx_ctc":
        return OnnxCtcRecognizer(spec.name, model_dir, num_threads)
    raise ValueError(f"Jenis model tidak dikenal: {spec.kind}")


def verify_checksums(model_dir: Path) -> None:
    """Cocokkan checksum file model dengan catatan saat diunduh (checksums.json / SHA256SUMS)."""
    record = model_dir / "checksums.json"
    if record.exists():
        expected = json.loads(record.read_text(encoding="utf-8"))
        for filename, digest in expected.items():
            actual = sha256(model_dir / filename)
            if actual != digest:
                raise ValueError(f"Checksum {model_dir.name}/{filename} tidak cocok; unduh ulang model")
