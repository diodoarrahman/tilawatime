from pathlib import Path

from asrtest.dataset import parse_name
from asrtest.quran import QuranText
from asrtest.retasy import convert, find_ayah

VERSES = {
    (1, 1): "بسم الله الرحمن الرحيم",
    (1, 2): "الحمد لله رب العالمين",
    (112, 1): "قل هو الله أحد",
    (112, 2): "الله الصمد",
}


def _row(surah: str, aya: str, label: str | None, reciter: str = "a", duration_ms: int = 3000) -> dict:
    return {
        "Surah": surah,
        "Aya": aya,
        "final_label": label,
        "reciter_id": reciter,
        "duration_ms": duration_ms,
        "audio": {"bytes": b"RIFF"},
    }


def test_ayat_utsmani_dicocokkan_ke_nomor():
    assert find_ayah(QuranText(VERSES), "Al-Ikhlas", "قُلۡ هُوَ ٱللَّهُ أَحَدٌ") == (112, 1)


def test_istiadzah_dan_surah_tak_dikenal_tidak_dicocokkan():
    quran = QuranText(VERSES)
    assert find_ayah(quran, "Al-Faatihah", "أَعُوذُ بِاللَّهِ مِنَ الشَّيْطَانِ الرَّجِيْمِ") is None
    assert find_ayah(quran, "Adhan", "الله الصمد") is None
    # Ayat Kursi di dataset berupa potongan, bukan ayat penuh.
    assert find_ayah(quran, "Ayat al-Kursi", "الله الصمد") is None


def test_konversi_memberi_nama_sesuai_label(tmp_path: Path):
    rows = [
        _row("Al-Ikhlas", "قل هو الله أحد", "correct"),
        _row("Al-Ikhlas", "قل هو الله أحد", "correct"),
        _row("Al-Ikhlas", "الله الصمد", "in_complete", reciter="b"),
        _row("Al-Ikhlas", "الله الصمد", "not_match_aya", reciter="b"),
    ]
    written = []

    def fake_write(audio: bytes, dst: Path) -> None:
        written.append(dst.relative_to(tmp_path).as_posix())

    stats = convert(rows, QuranText(VERSES), tmp_path, fake_write)

    assert written == [
        "R0001/112_001_benar_1.wav",
        "R0001/112_001_benar_2.wav",
        "R0002/112_002_salah_1.wav",
        "R0002/112_002_salah_2.wav",
    ]
    assert stats == {"benar": 2, "salah": 2}
    for name in written:
        parse_name(tmp_path / name, "R")  # nama harus diterima run_eval


def test_baris_yang_tidak_layak_dilewati_dan_dihitung(tmp_path: Path):
    rows = [
        _row("Al-Ikhlas", "الله الصمد", None),
        _row("Al-Ikhlas", "الله الصمد", "in_correct"),  # bisa jadi hanya salah harakat
        _row("Al-Ikhlas", "الله الصمد", "correct", duration_ms=90),
        _row("Adhan", "الله الصمد", "correct"),
    ]
    stats = convert(rows, QuranText(VERSES), tmp_path, lambda audio, dst: None)
    assert stats == {"label_tidak_dipakai": 2, "terlalu_pendek": 1, "ayat_tidak_cocok": 1}
