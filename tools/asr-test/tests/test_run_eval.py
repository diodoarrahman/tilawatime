"""Uji ujung ke ujung run_eval.py dengan model palsu (tanpa unduh model sungguhan)."""

from pathlib import Path

import numpy as np
import pytest

sf = pytest.importorskip("soundfile")

import run_eval  # noqa: E402
from asrtest.models import SAMPLE_RATE  # noqa: E402

QURAN = "112|1|قل هو الله أحد\n112|2|الله الصمد\n112|3|لم يلد ولم يولد\n112|4|ولم يكن له كفوا أحد\n"
# Model palsu: "mendengar" teks yang ditentukan oleh panjang audio (detik).
TRANSCRIPTS = {1: "قل هو الله احد", 2: "الله الصمد", 3: "لم يلد", 4: "بسم الله الرحمن الرحيم الله الصمد"}


class FakeRecognizer:
    name = "palsu"

    def transcribe(self, audio: np.ndarray) -> str:
        return TRANSCRIPTS[round(len(audio) / SAMPLE_RATE)]


def write_clip(path: Path, seconds: int) -> None:
    path.parent.mkdir(parents=True, exist_ok=True)
    sf.write(str(path), np.zeros(seconds * SAMPLE_RATE, dtype=np.float32), SAMPLE_RATE)


def test_laporan_dibuat(tmp_path: Path, monkeypatch: pytest.MonkeyPatch):
    (tmp_path / "quran.txt").write_text(QURAN, encoding="utf-8")
    wav = tmp_path / "wav"
    write_clip(wav / "P1" / "112_001_benar.wav", 1)
    write_clip(wav / "P1" / "112_002_benar.wav", 2)
    write_clip(wav / "P2" / "112_003_salah.wav", 3)  # berhenti di tengah: harus ditolak
    write_clip(wav / "P2" / "112_002_berisik.wav", 4)  # diawali basmalah: tetap diterima
    models_root = tmp_path / "models"
    (models_root / "quran-asr-tiny").mkdir(parents=True)

    monkeypatch.setattr(run_eval, "QURAN", tmp_path / "quran.txt")
    monkeypatch.setattr(run_eval, "WAV", wav)
    monkeypatch.setattr(run_eval, "MODELS_ROOT", models_root)
    monkeypatch.setattr(run_eval, "RESULTS", tmp_path / "results")
    monkeypatch.setattr(run_eval, "load", lambda spec, root, threads: FakeRecognizer())
    monkeypatch.setattr("sys.argv", ["run_eval.py"])

    assert run_eval.main() == 0

    [out] = (tmp_path / "results").iterdir()
    report = (out / "report.md").read_text(encoding="utf-8")
    trials = (out / "trials.csv").read_text(encoding="utf-8").splitlines()
    assert "## quran-asr-tiny" in report
    assert "**LULUS**" in report
    # 4 klip + 3 percobaan "ayat_lain" untuk klip yang seharusnya diterima.
    assert len(trials) == 1 + 4 + 3


def test_folder_data_bisa_dipilih(tmp_path: Path, monkeypatch: pytest.MonkeyPatch):
    (tmp_path / "quran.txt").write_text(QURAN, encoding="utf-8")
    other = tmp_path / "publik"
    write_clip(other / "R0001" / "112_002_benar_1.wav", 2)
    models_root = tmp_path / "models"
    (models_root / "quran-asr-tiny").mkdir(parents=True)

    monkeypatch.setattr(run_eval, "QURAN", tmp_path / "quran.txt")
    monkeypatch.setattr(run_eval, "WAV", tmp_path / "tidak-ada")
    monkeypatch.setattr(run_eval, "MODELS_ROOT", models_root)
    monkeypatch.setattr(run_eval, "RESULTS", tmp_path / "results")
    monkeypatch.setattr(run_eval, "load", lambda spec, root, threads: FakeRecognizer())
    monkeypatch.setattr("sys.argv", ["run_eval.py", "--data", str(other)])

    assert run_eval.main() == 0

    [out] = (tmp_path / "results").iterdir()
    report = (out / "report.md").read_text(encoding="utf-8")
    assert "Data: publik" in report
    assert "R0001" in report
