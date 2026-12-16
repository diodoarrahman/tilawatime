from pathlib import Path

import pytest

from asrtest.dataset import discover, parse_name
from asrtest.quran import QuranText


def test_nama_file_dibaca(tmp_path: Path):
    clip = parse_name(tmp_path / "067_001_berisik_2.wav", "P2")
    assert (clip.surah, clip.ayah, clip.kind, clip.speaker) == (67, 1, "berisik", "P2")
    assert clip.should_accept


def test_jenis_salah_harus_ditolak(tmp_path: Path):
    assert not parse_name(tmp_path / "001_002_salah.wav", "P1").should_accept


@pytest.mark.parametrize("name", ["1_2_benar.wav", "001_002_bagus.wav", "200_001_benar.wav", "fatihah.wav"])
def test_nama_file_salah_ditolak(tmp_path: Path, name: str):
    with pytest.raises(ValueError):
        parse_name(tmp_path / name, "P1")


def test_discover(tmp_path: Path):
    (tmp_path / "P1").mkdir()
    (tmp_path / "P1" / "001_001_benar.wav").write_bytes(b"")
    (tmp_path / "P1" / "catatan.txt").write_text("abaikan")
    (tmp_path / "P2").mkdir()
    (tmp_path / "P2" / "112_001_cepat.wav").write_bytes(b"")
    clips = discover(tmp_path)
    assert [(c.speaker, c.surah) for c in clips] == [("P1", 1), ("P2", 112)]


def _quran(tmp_path: Path) -> QuranText:
    path = tmp_path / "q.txt"
    path.write_text(
        "﻿112|1|قل هو الله أحد\n112|2|الله الصمد\n112|3|لم يلد ولم يولد\n\n# Tanzil notice\n",
        encoding="utf-8",
    )
    return QuranText.from_file(path)


def test_teks_rujukan_dibaca(tmp_path: Path):
    quran = _quran(tmp_path)
    assert len(quran) == 3
    assert quran.ayah(112, 2) == "الله الصمد"


def test_ayat_tetangga(tmp_path: Path):
    quran = _quran(tmp_path)
    assert quran.neighbour(112, 1) == (112, 2)
    assert quran.neighbour(112, 3) == (112, 2)


def test_ayat_tidak_ada(tmp_path: Path):
    with pytest.raises(KeyError):
        _quran(tmp_path).ayah(1, 1)


def _quran_berbasmalah(tmp_path: Path) -> QuranText:
    # Tanzil menempelkan basmalah di depan ayat 1 setiap surah.
    path = tmp_path / "b.txt"
    path.write_text(
        "1|1|بسم الله الرحمن الرحيم\n103|1|بسم الله الرحمن الرحيم والعصر\n103|2|إن الإنسان لفي خسر\n",
        encoding="utf-8",
    )
    return QuranText.from_file(path)


def test_basmalah_pembuka_bukan_bagian_ayat_satu(tmp_path: Path):
    assert _quran_berbasmalah(tmp_path).ayah(103, 1) == "والعصر"


def test_basmalah_tetap_menjadi_al_fatihah_ayat_satu(tmp_path: Path):
    assert _quran_berbasmalah(tmp_path).ayah(1, 1) == "بسم الله الرحمن الرحيم"
