"""Normalisasi teks Arab dan ukuran kemiripan.

Model mengeluarkan huruf gundul dengan ejaan Utsmani (mis. "السموت"), sedangkan teks rujukan
Tanzil "simple-clean" memakai ejaan imla'i ("السماوات"). Supaya adil, keduanya diubah ke
"kerangka huruf" yang sama: harakat dan tanda waqaf dibuang, variasi hamzah disatukan, dan
alif dibuang seluruhnya (perbedaan Utsmani vs imla'i paling banyak ada di alif).
"""

from __future__ import annotations

import re

# Harakat, tanda Qur'ani kecil, tatweel, dan alif kecil (khanjariyah).
_DIACRITICS = re.compile("[ؐ-ًؚ-ٰٟۖ-ۭـ࣓-ࣿ]")
_MAP = str.maketrans(
    {
        "أ": "",  # أ
        "إ": "",  # إ
        "آ": "",  # آ
        "ٱ": "",  # ٱ alif wasla
        "ا": "",  # ا
        "ء": "",  # ء
        "ؤ": "و",  # ؤ -> و
        "ئ": "ي",  # ئ -> ي
        "ى": "ي",  # ى -> ي
        "ة": "ه",  # ة -> ه
        "ی": "ي",  # ی Persia -> ي
        "ک": "ك",  # ک Persia -> ك
    }
)
_NON_ARABIC_LETTER = re.compile("[^ء-يٱکی ]")
_SPACES = re.compile(r"\s+")

BASMALAH = "بسم الله الرحمن الرحيم"
ISTIADZAH = "أعوذ بالله من الشيطان الرجيم"


def normalize(text: str) -> str:
    """Ubah teks Arab ke kerangka huruf yang dibandingkan. Spasi antar kata dipertahankan."""
    text = _DIACRITICS.sub("", text)
    text = _NON_ARABIC_LETTER.sub(" ", text)
    words = [w.translate(_MAP) for w in text.split()]
    return _SPACES.sub(" ", " ".join(w for w in words if w)).strip()


def strip_opening(hypothesis: str, reference: str) -> str:
    """Buang ta'awudz/basmalah di awal hasil model bila teks rujukan tidak diawali itu.

    Keduanya harus sudah dinormalisasi. Pembaca sering memulai dengan ta'awudz/basmalah,
    dan itu bukan kesalahan.
    """
    for opening in (normalize(ISTIADZAH), normalize(BASMALAH)):
        if hypothesis.startswith(opening) and not reference.startswith(opening):
            hypothesis = hypothesis[len(opening) :].strip()
    return hypothesis


def levenshtein(a: list[str] | str, b: list[str] | str) -> int:
    """Jarak edit: jumlah sisip/hapus/ganti minimal untuk mengubah a menjadi b."""
    if len(a) < len(b):
        a, b = b, a
    previous = list(range(len(b) + 1))
    for i, ca in enumerate(a, start=1):
        current = [i]
        for j, cb in enumerate(b, start=1):
            current.append(min(previous[j] + 1, current[j - 1] + 1, previous[j - 1] + (ca != cb)))
        previous = current
    return previous[-1]


def char_score(hypothesis: str, reference: str) -> float:
    """Kemiripan tingkat huruf, 0..1. 1 = identik. Sama dengan 1 - CER, dibatasi minimal 0."""
    ref = reference.replace(" ", "")
    hyp = hypothesis.replace(" ", "")
    if not ref:
        return 1.0 if not hyp else 0.0
    return max(0.0, 1.0 - levenshtein(hyp, ref) / len(ref))


def word_score(hypothesis: str, reference: str) -> float:
    """Kemiripan tingkat kata, 0..1. Sama dengan 1 - WER, dibatasi minimal 0."""
    ref = reference.split()
    hyp = hypothesis.split()
    if not ref:
        return 1.0 if not hyp else 0.0
    return max(0.0, 1.0 - levenshtein(hyp, ref) / len(ref))
