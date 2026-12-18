#!/usr/bin/env python3
"""Bangun data bundel mushaf dari `sumber/` atau periksa bundel yang ada (SPEC L-07).

Pemakaian:
    python scripts/mushaf/bangun.py            # tulis bundel
    python scripts/mushaf/bangun.py --periksa  # bandingkan bundel di repo dengan sumber; exit 1 bila beda
"""

from __future__ import annotations

import argparse
import json
import sys
from pathlib import Path

from ambil_sumber import BERKAS_TEKS, CHECKSUM, SUMBER
from mushaf_data import (
    baca_daftar,
    baca_halaman,
    baca_teks,
    bangun_bundel,
    buat_notice,
    ke_json,
    periksa_bundel,
)

AKAR = Path(__file__).resolve().parents[2]
RESOURCES = AKAR / "composeApp" / "src" / "commonMain" / "composeResources"
BUNDEL = RESOURCES / "files" / "mushaf" / "mushaf.json"
DAFTAR = RESOURCES / "files" / "mushaf" / "daftar.json"
NOTICE = RESOURCES / "files" / "mushaf" / "NOTICE.txt"
OFL_FONT = RESOURCES / "files" / "mushaf" / "OFL-AmiriQuran.txt"
FONT = RESOURCES / "font" / "amiri_quran.ttf"
OFL_JUDUL = RESOURCES / "files" / "mushaf" / "OFL-ArefRuqaa.txt"
FONT_JUDUL = RESOURCES / "font" / "aref_ruqaa_bold.ttf"


def muat_sumber():
    ayat, komentar = baca_teks((SUMBER / BERKAS_TEKS).read_text(encoding="utf-8"))
    halaman = baca_halaman((SUMBER / "tanzil-quran-data.xml").read_text(encoding="utf-8"))
    return ayat, komentar, halaman


def main() -> int:
    penguraian = argparse.ArgumentParser(description=__doc__)
    penguraian.add_argument("--periksa", action="store_true")
    argumen = penguraian.parse_args()

    ayat, komentar, halaman = muat_sumber()
    checksum = json.loads(CHECKSUM.read_text(encoding="utf-8"))

    if argumen.periksa:
        masalah = periksa_bundel(json.loads(BUNDEL.read_text(encoding="utf-8")), ayat, halaman)
        if (SUMBER / "AmiriQuran-Regular.ttf").read_bytes() != FONT.read_bytes():
            masalah.append("font di composeResources berbeda dari sumber")
        if (SUMBER / "AmiriQuran-OFL.txt").read_bytes() != OFL_FONT.read_bytes():
            masalah.append("OFL-AmiriQuran.txt berbeda dari sumber")
        if (SUMBER / "ArefRuqaa-Bold.ttf").read_bytes() != FONT_JUDUL.read_bytes():
            masalah.append("font judul di composeResources berbeda dari sumber")
        if (SUMBER / "ArefRuqaa-OFL.txt").read_bytes() != OFL_JUDUL.read_bytes():
            masalah.append("OFL-ArefRuqaa.txt berbeda dari sumber")
        if ke_json(bangun_bundel(ayat, halaman, checksum)) != BUNDEL.read_text(encoding="utf-8"):
            masalah.append("mushaf.json tidak sama dengan hasil bangun ulang; jalankan bangun.py")
        daftar = ke_json(baca_daftar((SUMBER / "tanzil-quran-data.xml").read_text(encoding="utf-8")))
        if daftar != DAFTAR.read_text(encoding="utf-8"):
            masalah.append("daftar.json tidak sama dengan hasil bangun ulang; jalankan bangun.py")
        for satu in masalah[:20]:
            print(f"L-07: {satu}")
        if masalah:
            return 1
        print(f"OK: {len(ayat)} ayat dan {len(halaman)} halaman sama dengan sumber.")
        return 0

    BUNDEL.parent.mkdir(parents=True, exist_ok=True)
    BUNDEL.write_text(ke_json(bangun_bundel(ayat, halaman, checksum)), encoding="utf-8", newline="\n")
    DAFTAR.write_text(
        ke_json(baca_daftar((SUMBER / "tanzil-quran-data.xml").read_text(encoding="utf-8"))),
        encoding="utf-8",
        newline="\n",
    )
    lisensi_font = (SUMBER / "AmiriQuran-OFL.txt").read_text(encoding="utf-8")
    OFL_FONT.write_bytes((SUMBER / "AmiriQuran-OFL.txt").read_bytes())
    OFL_JUDUL.write_bytes((SUMBER / "ArefRuqaa-OFL.txt").read_bytes())
    FONT_JUDUL.parent.mkdir(parents=True, exist_ok=True)
    FONT_JUDUL.write_bytes((SUMBER / "ArefRuqaa-Bold.ttf").read_bytes())
    NOTICE.write_text(
        buat_notice(komentar, lisensi_font, (SUMBER / "ArefRuqaa-OFL.txt").read_text(encoding="utf-8")),
        encoding="utf-8",
        newline="\n",
    )
    FONT.parent.mkdir(parents=True, exist_ok=True)
    FONT.write_bytes((SUMBER / "AmiriQuran-Regular.ttf").read_bytes())
    print(f"Ditulis: {BUNDEL.relative_to(AKAR)}, {NOTICE.name}, {FONT.name}")
    return 0


if __name__ == "__main__":
    sys.exit(main())
