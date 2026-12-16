"""Ubah baris dataset publik RetaSy/quranic_audio_dataset menjadi rekaman uji.

Dataset hanya memberi nama surah dan teks ayat (bukan nomor), jadi nomor ayat dicari
dengan mencocokkan teks itu ke teks rujukan Tanzil.
"""

from __future__ import annotations

from collections import Counter
from collections.abc import Callable, Iterable
from pathlib import Path

from asrtest.quran import QuranText
from asrtest.text import char_score, normalize

# Ayat Kursi sengaja tidak ada: di dataset ia berupa potongan, bukan ayat penuh.
SURAH_NUMBERS = {
    "Al-Faatihah": 1,
    "Al-NABAA": 78,
    "Al-Qadr": 97,
    "Al-Asr": 103,
    "Al-Humazah": 104,
    "Al-Fil": 105,
    "Quraish": 106,
    "Al-Maaoon": 107,
    "Al-Kauthar": 108,
    "Al-Kafiroon": 109,
    "An-Nasr": 110,
    "Al-Masad": 111,
    "Al-Ikhlas": 112,
    "Al-Falaq": 113,
    "An-Nas": 114,
}
# "in_correct" tidak dipakai: dinilai sampai harakat, sedangkan penilaian kita tanpa harakat.
LABEL_KINDS = {"correct": "benar", "in_complete": "salah", "not_match_aya": "salah"}
# Ejaan Utsmani vs imla'i masih menyisakan sedikit beda setelah dinormalisasi.
MIN_MATCH = 0.8
MIN_DURATION_MS = 500


def find_ayah(quran: QuranText, surah_name: str, aya_text: str) -> tuple[int, int] | None:
    surah = SURAH_NUMBERS.get(surah_name)
    if surah is None:
        return None
    wanted = normalize(aya_text).replace(" ", "")
    best_score, best_ayah = 0.0, 0
    for ayah, text in quran.surah(surah):
        score = char_score(wanted, normalize(text))
        if score > best_score:
            best_score, best_ayah = score, ayah
    return (surah, best_ayah) if best_score >= MIN_MATCH else None


def convert(
    rows: Iterable[dict],
    quran: QuranText,
    out_dir: Path,
    write_audio: Callable[[bytes, Path], None],
) -> dict[str, int]:
    """Tulis rekaman yang layak ke out_dir/<kode penutur>/. Mengembalikan jumlah per hasil."""
    stats: Counter[str] = Counter()
    speakers: dict[str, str] = {}
    takes: Counter[tuple[str, str]] = Counter()
    matches: dict[tuple[str, str], tuple[int, int] | None] = {}
    for row in rows:
        kind = LABEL_KINDS.get(row["final_label"])
        if kind is None:
            stats["label_tidak_dipakai"] += 1
            continue
        if row["duration_ms"] < MIN_DURATION_MS:
            stats["terlalu_pendek"] += 1
            continue
        key = (row["Surah"], row["Aya"])
        if key not in matches:
            matches[key] = find_ayah(quran, *key)
        if matches[key] is None:
            stats["ayat_tidak_cocok"] += 1
            continue
        surah, ayah = matches[key]
        # ID asli penutur diganti kode urut supaya tidak ikut tersebar ke laporan.
        speaker = speakers.setdefault(row["reciter_id"], f"R{len(speakers) + 1:04d}")
        stem = f"{surah:03d}_{ayah:03d}_{kind}"
        takes[(speaker, stem)] += 1
        write_audio(row["audio"]["bytes"], out_dir / speaker / f"{stem}_{takes[(speaker, stem)]}.wav")
        stats[kind] += 1
    return dict(stats)
