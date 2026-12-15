#!/usr/bin/env python3
"""Unduh teks rujukan Al-Qur'an dari Tanzil (simple-clean, format surah|ayat|teks).

Teks Tanzil berlisensi CC-BY-3.0 dan hanya dipakai untuk menilai model di laptop,
bukan dibundel ke aplikasi. Bila unduhan otomatis gagal, unduh manual di
https://tanzil.net/download/ (pilih "Simple Clean" + "Text (with aya numbers)")
lalu simpan sebagai data/quran-simple-clean.txt.
"""

from __future__ import annotations

import hashlib
import sys
import urllib.request
from pathlib import Path

from asrtest.quran import AYAH_COUNT_TOTAL, QuranText

HERE = Path(__file__).resolve().parent
TARGET = HERE / "data" / "quran-simple-clean.txt"
URL = "https://tanzil.net/pub/download/index.php?quranType=simple-clean&outType=txt-2&agree=true"


def main() -> int:
    TARGET.parent.mkdir(parents=True, exist_ok=True)
    if not TARGET.exists():
        print(f"Mengunduh {URL}")
        request = urllib.request.Request(URL, headers={"User-Agent": "tilawatime-asr-test"})
        with urllib.request.urlopen(request, timeout=60) as response:  # noqa: S310 (URL tetap)
            TARGET.write_bytes(response.read())
    quran = QuranText.from_file(TARGET)
    if len(quran) != AYAH_COUNT_TOTAL:
        print(f"Jumlah ayat {len(quran)}, seharusnya {AYAH_COUNT_TOTAL}. File rusak? Hapus lalu ulangi.")
        return 1
    digest = hashlib.sha256(TARGET.read_bytes()).hexdigest()
    print(f"OK: {len(quran)} ayat, sha256 {digest}")
    print(f"Contoh 1:1 -> {quran.ayah(1, 1)}")
    return 0


if __name__ == "__main__":
    sys.exit(main())
