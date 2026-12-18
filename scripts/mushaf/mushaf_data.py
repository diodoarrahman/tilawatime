"""Membaca sumber teks mushaf (Tanzil) dan membangun data bundel (ADR-0013).

Aturan L-07: teks Al-Qur'an hanya disalin dari sumber. Modul ini tidak mengetik, mengubah, atau
memotong kata. Kata diperoleh dengan memecah teks ayat pada spasi, persis seperti di sumber.
"""

from __future__ import annotations

import hashlib
import json
import re

JUMLAH_AYAT = 6236
JUMLAH_HALAMAN = 604
FORMAT_BUNDEL = 1

Ayat = tuple[int, int, str]
AwalHalaman = tuple[int, int]

_HALAMAN_RE = re.compile(r'<page\s+index="(\d+)"\s+sura="(\d+)"\s+aya="(\d+)"\s*/>')
_SURAT_RE = re.compile(r'<sura\s+index="(\d+)"\s+ayas="(\d+)"[^>]*?\sname="([^"]+)"\s+tname="([^"]+)"')
_JUZ_RE = re.compile(r'<juz\s+index="(\d+)"\s+sura="(\d+)"\s+aya="(\d+)"\s*/>')
JUMLAH_SURAT = 114
JUMLAH_JUZ = 30

# Tanda yang berdiri sendiri di teks Tanzil bila opsi marks/sajdah/rub dipakai (ADR-0013 poin 1).
# Bukan huruf, jadi tidak dihitung sebagai kata (BR-01); nama ini hanya untuk pesan pemeriksa.
TANDA = {
    "\u06d6": "waqaf sad-lam-ya (صلى)",
    "\u06d7": "waqaf qaf-lam-ya (قلى)",
    "\u06d8": "waqaf mim (م)",
    "\u06d9": "waqaf lam-alif (لا)",
    "\u06da": "waqaf jim (ج)",
    "\u06db": "waqaf tiga titik",
    "\u06dc": "waqaf sin (sakta)",
    "\u06de": "rub' hizb",
    "\u06e9": "sajdah",
}


class DataRusak(ValueError):
    """Sumber atau bundel tidak sesuai format yang diharapkan."""


def baca_teks(isi: str) -> tuple[list[Ayat], list[str]]:
    """Baca berkas Tanzil `surat|ayat|teks`. Kembalikan (daftar ayat, baris komentar apa adanya)."""
    ayat: list[Ayat] = []
    komentar: list[str] = []
    for baris in isi.lstrip("\ufeff").splitlines():
        if baris.startswith("#"):
            komentar.append(baris)
            continue
        if not baris.strip():
            continue
        bagian = baris.split("|", 2)
        if len(bagian) != 3 or not bagian[0].isdigit() or not bagian[1].isdigit():
            raise DataRusak(f"Baris tidak sesuai format surat|ayat|teks: {baris[:40]!r}")
        ayat.append((int(bagian[0]), int(bagian[1]), bagian[2]))
    _periksa_urutan_ayat(ayat)
    return ayat, komentar


def _periksa_urutan_ayat(ayat: list[Ayat]) -> None:
    if len(ayat) != JUMLAH_AYAT:
        raise DataRusak(f"Jumlah ayat {len(ayat)}, seharusnya {JUMLAH_AYAT}")
    surat_sebelumnya = 0
    ayat_sebelumnya = 0
    for surat, nomor, teks in ayat:
        if not teks.strip():
            raise DataRusak(f"Teks kosong di {surat}:{nomor}")
        if surat == surat_sebelumnya:
            if nomor != ayat_sebelumnya + 1:
                raise DataRusak(f"Nomor ayat melompat di {surat}:{nomor}")
        elif surat == surat_sebelumnya + 1 and nomor == 1:
            surat_sebelumnya = surat
        else:
            raise DataRusak(f"Urutan surat salah di {surat}:{nomor}")
        ayat_sebelumnya = nomor


def baca_halaman(xml: str) -> list[AwalHalaman]:
    """Baca awal tiap halaman (surat, ayat) dari metadata Tanzil. Indeks 1..604 berurutan."""
    temuan = _HALAMAN_RE.findall(xml)
    if len(temuan) != JUMLAH_HALAMAN:
        raise DataRusak(f"Jumlah halaman {len(temuan)}, seharusnya {JUMLAH_HALAMAN}")
    halaman: list[AwalHalaman] = []
    for urutan, (indeks, surat, ayat) in enumerate(temuan, start=1):
        if int(indeks) != urutan:
            raise DataRusak(f"Indeks halaman {indeks} di urutan {urutan}")
        halaman.append((int(surat), int(ayat)))
    return halaman


def baca_daftar(xml: str) -> dict:
    """Daftar surat (nama Arab dan Latin) dan awal tiap juz, disalin apa adanya dari metadata Tanzil."""
    surat = _SURAT_RE.findall(xml)
    juz = _JUZ_RE.findall(xml)
    if len(surat) != JUMLAH_SURAT:
        raise DataRusak(f"Jumlah surat {len(surat)}, seharusnya {JUMLAH_SURAT}")
    if len(juz) != JUMLAH_JUZ:
        raise DataRusak(f"Jumlah juz {len(juz)}, seharusnya {JUMLAH_JUZ}")
    for urutan, satu in enumerate(surat, start=1):
        if int(satu[0]) != urutan:
            raise DataRusak(f"Indeks surat {satu[0]} di urutan {urutan}")
    for urutan, satu in enumerate(juz, start=1):
        if int(satu[0]) != urutan:
            raise DataRusak(f"Indeks juz {satu[0]} di urutan {urutan}")
    return {
        "format": FORMAT_BUNDEL,
        "surat": [
            {"nomor": int(n), "ayat": int(a), "arab": arab, "latin": latin} for n, a, arab, latin in surat
        ],
        "juz": [[int(su), int(ay)] for _, su, ay in juz],
    }


def checksum_ayat(ayat: list[Ayat]) -> str:
    """SHA-256 atas isi data saja (tanpa baris komentar yang memuat tahun hak cipta)."""
    isi = "".join(f"{surat}|{nomor}|{teks}\n" for surat, nomor, teks in ayat)
    return hashlib.sha256(isi.encode("utf-8")).hexdigest()


def hitung_tanda(ayat: list[Ayat]) -> dict[str, int]:
    """Jumlah tiap tanda waqaf/sajdah/rub' di seluruh teks (kunci = karakter tanda)."""
    return {tanda: sum(teks.count(tanda) for _, _, teks in ayat) for tanda in TANDA}


def bangun_bundel(ayat: list[Ayat], halaman: list[AwalHalaman], checksum_sumber: dict[str, str]) -> dict:
    kunci_ayat = {(surat, nomor) for surat, nomor, _ in ayat}
    for urutan, awal in enumerate(halaman, start=1):
        if awal not in kunci_ayat:
            raise DataRusak(f"Halaman {urutan} dimulai di ayat yang tidak ada: {awal}")
    return {
        "format": FORMAT_BUNDEL,
        "sumber": dict(sorted(checksum_sumber.items())),
        "halaman": [list(awal) for awal in halaman],
        "ayat": [list(satu) for satu in ayat],
    }


def ke_json(bundel: dict) -> str:
    return json.dumps(bundel, ensure_ascii=False, separators=(",", ":")) + "\n"


def periksa_bundel(bundel: dict, ayat: list[Ayat], halaman: list[AwalHalaman]) -> list[str]:
    """Bandingkan bundel dengan sumber (L-07). Kembalikan daftar masalah; kosong = lolos."""
    masalah: list[str] = []
    if bundel.get("format") != FORMAT_BUNDEL:
        masalah.append(f"format bundel {bundel.get('format')!r}, seharusnya {FORMAT_BUNDEL}")
    if [tuple(awal) for awal in bundel.get("halaman", [])] != halaman:
        masalah.append("awal halaman di bundel berbeda dari sumber")
    ayat_bundel = bundel.get("ayat", [])
    if len(ayat_bundel) != len(ayat):
        masalah.append(f"jumlah ayat bundel {len(ayat_bundel)}, sumber {len(ayat)}")
        return masalah
    for (surat, nomor, teks), satu in zip(ayat, ayat_bundel, strict=True):
        if [satu[0], satu[1]] != [surat, nomor]:
            masalah.append(f"urutan ayat berbeda di {surat}:{nomor}")
            continue
        kata_sumber = teks.split(" ")
        kata_bundel = str(satu[2]).split(" ")
        if kata_bundel != kata_sumber:
            masalah.append(f"kata berbeda di {surat}:{nomor}")
    ayat_dari_bundel = [(int(s), int(a), str(t)) for s, a, t in ayat_bundel]
    sumber_tanda, bundel_tanda = hitung_tanda(ayat), hitung_tanda(ayat_dari_bundel)
    for tanda, nama in TANDA.items():
        if sumber_tanda[tanda] != bundel_tanda[tanda]:
            masalah.append(f"jumlah tanda {nama} bundel {bundel_tanda[tanda]}, sumber {sumber_tanda[tanda]}")
    return masalah


def buat_notice(komentar_tanzil: list[str], lisensi_font: str, lisensi_font_judul: str = "") -> str:
    """Pemberitahuan sumber untuk data bundel dan layar Tentang (BR-20). Isi sumber disalin apa adanya."""
    bagian = [
        "TilawaTime - sumber teks dan font mushaf",
        "",
        "== Teks Al-Qur'an ==",
        "Sumber: Tanzil Project, teks Uthmani. https://tanzil.net",
        "Pembaruan teks: http://tanzil.net/updates/",
        "Pemberitahuan hak cipta di bawah disalin apa adanya dari berkas sumber:",
        "",
        *komentar_tanzil,
        "",
        "== Metadata halaman ==",
        "Sumber: Tanzil Project, quran-data. https://tanzil.net/res/text/metadata/quran-data.xml",
        "Copyright (C) 2008-2009 Tanzil.info. License: Creative Commons Attribution 3.0",
        "",
        "== Font: Amiri Quran ==",
        "Sumber: https://fonts.google.com/specimen/Amiri+Quran (berkas lisensi di bawah disalin apa adanya)",
        "",
        lisensi_font.rstrip("\n"),
        "",
    ]
    if lisensi_font_judul:
        bagian += [
            "== Font nama surat: Aref Ruqaa Bold ==",
            "Sumber: https://fonts.google.com/specimen/Aref+Ruqaa (lisensi di bawah disalin apa adanya)",
            "",
            lisensi_font_judul.rstrip("\n"),
            "",
        ]
    return "\n".join(bagian)
