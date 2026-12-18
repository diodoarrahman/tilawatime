#!/usr/bin/env python3
"""Unduh sumber mushaf ke `scripts/mushaf/sumber/` (tidak masuk git) dan cocokkan dengan checksum di repo.

Pemakaian:
    python scripts/mushaf/ambil_sumber.py                      # unduh + cocokkan
    python scripts/mushaf/ambil_sumber.py --perbarui-checksum  # tulis ulang sumber.sha256.json
"""

from __future__ import annotations

import argparse
import hashlib
import json
import sys
import urllib.request
from pathlib import Path

from mushaf_data import baca_teks, checksum_ayat

FOLDER = Path(__file__).resolve().parent
SUMBER = FOLDER / "sumber"
CHECKSUM = FOLDER / "sumber.sha256.json"

# Nama berkas lokal -> alamat unduh. Teks: Tanzil Uthmani 1.1 dengan opsi tanda waqaf (marks), tanda sajdah (sajdah), dan rub' hizb (rub).
# Font: Amiri Quran 1.003 dari repo Google Fonts, dikunci ke satu commit supaya tidak bergeser.
COMMIT_FONT = "2e4388d444fb67f7e20cc75a72d1f3addfd18d31"
ALAMAT_FONT = f"https://raw.githubusercontent.com/google/fonts/{COMMIT_FONT}/ofl/amiriquran"
ALAMAT_FONT_JUDUL = f"https://raw.githubusercontent.com/google/fonts/{COMMIT_FONT}/ofl/arefruqaa"
UNDUHAN = {
    "tanzil-uthmani.txt": "https://tanzil.net/pub/download/index.php?quranType=uthmani&marks=true&sajdah=true&rub=true&outType=txt-2&agree=true",
    "tanzil-quran-data.xml": "https://tanzil.net/res/text/metadata/quran-data.xml",
    "AmiriQuran-Regular.ttf": f"{ALAMAT_FONT}/AmiriQuran-Regular.ttf",
    "AmiriQuran-OFL.txt": f"{ALAMAT_FONT}/OFL.txt",
    "ArefRuqaa-Bold.ttf": f"{ALAMAT_FONT_JUDUL}/ArefRuqaa-Bold.ttf",
    "ArefRuqaa-OFL.txt": f"{ALAMAT_FONT_JUDUL}/OFL.txt",
}
BERKAS_TEKS = "tanzil-uthmani.txt"


def unduh(nama: str, alamat: str) -> Path:
    tujuan = SUMBER / nama
    if not tujuan.exists():
        print(f"Mengunduh {alamat}")
        permintaan = urllib.request.Request(alamat, headers={"User-Agent": "tilawatime-mushaf"})  # noqa: S310
        with urllib.request.urlopen(permintaan, timeout=60) as respons:  # noqa: S310 (alamat tetap, https)
            tujuan.write_bytes(respons.read())
    return tujuan


def checksum_berkas(nama: str, jalur: Path) -> str:
    """Teks Tanzil dihitung atas baris data saja: baris komentarnya memuat tahun yang berganti."""
    if nama == BERKAS_TEKS:
        ayat, _ = baca_teks(jalur.read_text(encoding="utf-8"))
        return checksum_ayat(ayat)
    return hashlib.sha256(jalur.read_bytes()).hexdigest()


def main() -> int:
    penguraian = argparse.ArgumentParser(description=__doc__)
    penguraian.add_argument("--perbarui-checksum", action="store_true")
    argumen = penguraian.parse_args()

    SUMBER.mkdir(exist_ok=True)
    hasil = {nama: checksum_berkas(nama, unduh(nama, alamat)) for nama, alamat in UNDUHAN.items()}

    if argumen.perbarui_checksum:
        CHECKSUM.write_text(json.dumps(hasil, indent=2, sort_keys=True) + "\n", encoding="utf-8")
        print(f"Checksum ditulis ke {CHECKSUM.name}. Tinjau perbedaannya sebelum commit.")
        return 0

    tetap = json.loads(CHECKSUM.read_text(encoding="utf-8"))
    berbeda = [nama for nama, nilai in hasil.items() if tetap.get(nama) != nilai]
    if berbeda:
        print("Checksum berbeda dari yang tercatat: " + ", ".join(berbeda))
        return 1
    print("OK: semua sumber cocok dengan checksum.")
    return 0


if __name__ == "__main__":
    sys.exit(main())
