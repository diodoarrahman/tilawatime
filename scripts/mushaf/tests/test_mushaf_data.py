"""Test skrip mushaf. Data uji memakai kata tiruan (kata1, kata2, ...), bukan teks Al-Qur'an."""

from __future__ import annotations

import hashlib
import json
import unicodedata
import unittest
from pathlib import Path

from mushaf_data import (
    JUMLAH_AYAT,
    JUMLAH_HALAMAN,
    TANDA,
    DataRusak,
    baca_daftar,
    baca_halaman,
    baca_teks,
    bangun_bundel,
    buat_notice,
    checksum_ayat,
    hitung_tanda,
    ke_json,
    periksa_bundel,
)

AKAR = Path(__file__).resolve().parents[3]
RESOURCES = AKAR / "composeApp" / "src" / "commonMain" / "composeResources"
CHECKSUM = Path(__file__).resolve().parents[1] / "sumber.sha256.json"


def ayat_tiruan() -> list[tuple[int, int, str]]:
    """114 surat tiruan, total 6236 ayat, tiap ayat 3 kata."""
    jumlah = [54] * 113 + [JUMLAH_AYAT - 54 * 113]
    return [
        (s, a, f"kata{s}x{a} kata2 kata3")
        for s, banyak in enumerate(jumlah, start=1)
        for a in range(1, banyak + 1)
    ]


def teks_dari(ayat: list[tuple[int, int, str]]) -> str:
    return "\n".join(f"{s}|{a}|{t}" for s, a, t in ayat) + "\n# komentar tiruan\n"


def xml_halaman(jumlah: int = JUMLAH_HALAMAN) -> str:
    isi = "".join(f'<page index="{i}" sura="{(i - 1) // 6 + 1}" aya="1" />\n' for i in range(1, jumlah + 1))
    return f"<pages>\n{isi}</pages>"


class TesBacaTeks(unittest.TestCase):
    def test_bacaTeksMemisahkanAyatDanKomentar(self) -> None:
        ayat, komentar = baca_teks(teks_dari(ayat_tiruan()))
        self.assertEqual(len(ayat), JUMLAH_AYAT)
        self.assertEqual(ayat[0], (1, 1, "kata1x1 kata2 kata3"))
        self.assertEqual(komentar, ["# komentar tiruan"])

    def test_bacaTeksMenolakJumlahAyatSalah(self) -> None:
        with self.assertRaisesRegex(DataRusak, "Jumlah ayat"):
            baca_teks(teks_dari(ayat_tiruan()[:-1]))

    def test_bacaTeksMenolakNomorAyatMelompat(self) -> None:
        ayat = ayat_tiruan()
        ayat[10] = (ayat[10][0], ayat[10][1] + 1, ayat[10][2])
        with self.assertRaisesRegex(DataRusak, "melompat"):
            baca_teks(teks_dari(ayat))

    def test_bacaTeksMenolakFormatSalah(self) -> None:
        with self.assertRaisesRegex(DataRusak, "format"):
            baca_teks("bukan format\n")

    def test_checksumAyatTidakTergantungKomentar(self) -> None:
        ayat = ayat_tiruan()
        dari_a, _ = baca_teks(teks_dari(ayat))
        dari_b, _ = baca_teks(teks_dari(ayat).replace("# komentar tiruan", "# komentar lain 2099"))
        self.assertEqual(checksum_ayat(dari_a), checksum_ayat(dari_b))
        ubah = [*ayat[:-1], (ayat[-1][0], ayat[-1][1], "kata lain")]
        self.assertNotEqual(checksum_ayat(ubah), checksum_ayat(dari_a))


class TesBacaHalaman(unittest.TestCase):
    def test_bacaHalamanMembaca604Entri(self) -> None:
        halaman = baca_halaman(xml_halaman())
        self.assertEqual(len(halaman), JUMLAH_HALAMAN)
        self.assertEqual(halaman[0], (1, 1))

    def test_bacaHalamanMenolakJumlahDanIndeksSalah(self) -> None:
        with self.assertRaisesRegex(DataRusak, "Jumlah halaman"):
            baca_halaman(xml_halaman(603))
        terbalik = xml_halaman().replace('index="2"', 'index="9"', 1)
        with self.assertRaisesRegex(DataRusak, "Indeks halaman"):
            baca_halaman(terbalik)


class TesBundel(unittest.TestCase):
    def setUp(self) -> None:
        self.ayat = ayat_tiruan()
        self.halaman = baca_halaman(xml_halaman())

    def test_bangunBundelMenolakHalamanDiAyatYangTidakAda(self) -> None:
        salah = [*self.halaman]
        salah[5] = (200, 1)
        with self.assertRaisesRegex(DataRusak, "tidak ada"):
            bangun_bundel(self.ayat, salah, {})

    def test_periksaBundelLolosBilaSamaDenganSumber(self) -> None:
        bundel = bangun_bundel(self.ayat, self.halaman, {})
        self.assertEqual(periksa_bundel(bundel, self.ayat, self.halaman), [])

    def test_periksaBundelMenangkapKataBerubah(self) -> None:
        bundel = bangun_bundel(self.ayat, self.halaman, {})
        bundel["ayat"][100][2] = bundel["ayat"][100][2].replace("kata2", "kataX")
        masalah = periksa_bundel(bundel, self.ayat, self.halaman)
        self.assertEqual(len(masalah), 1)
        self.assertIn("kata berbeda", masalah[0])

    def test_periksaBundelMenangkapJumlahTandaWaqafBerbeda(self) -> None:
        ayat = [(1, 1, "kata1 \u06d6 kata2"), (1, 2, "kata3 \u06e9")]
        halaman = [(1, 1)] * JUMLAH_HALAMAN
        bundel = bangun_bundel(ayat, halaman, {})
        self.assertEqual(periksa_bundel(bundel, ayat, halaman), [])
        self.assertEqual(hitung_tanda(ayat)["\u06d6"], 1)
        bundel["ayat"][0][2] = "kata1 kata2"
        masalah = periksa_bundel(bundel, ayat, halaman)
        self.assertTrue(any("jumlah tanda waqaf sad-lam-ya" in m for m in masalah), masalah)

    def test_periksaBundelMenangkapAyatHilangDanHalamanBeda(self) -> None:
        bundel = bangun_bundel(self.ayat, self.halaman, {})
        bundel["halaman"][3] = [1, 2]
        self.assertTrue(any("halaman" in m for m in periksa_bundel(bundel, self.ayat, self.halaman)))
        bundel["ayat"].pop()
        self.assertTrue(any("jumlah ayat" in m for m in periksa_bundel(bundel, self.ayat, self.halaman)))

    def test_bundelDeterministik(self) -> None:
        pertama = ke_json(bangun_bundel(self.ayat, self.halaman, {"a": "1"}))
        kedua = ke_json(bangun_bundel(self.ayat, self.halaman, {"a": "1"}))
        self.assertEqual(pertama, kedua)


class TesNotice(unittest.TestCase):
    def test_noticeMenyalinKomentarSumberApaAdanya(self) -> None:
        komentar = ["# SALIN APA ADANYA", "#  - baris 2"]
        notice = buat_notice(komentar, "LISENSI FONT\n")
        self.assertIn("\n".join(komentar), notice)
        self.assertIn("LISENSI FONT", notice)
        self.assertIn("https://tanzil.net", notice)


class TesBundelDiRepo(unittest.TestCase):
    def test_bundelDiRepoUtuhDanCocokChecksum(self) -> None:
        """Tanpa internet; perbandingan dengan sumber asli dilakukan `bangun.py --periksa` di CI."""
        bundel = json.loads((RESOURCES / "files" / "mushaf" / "mushaf.json").read_text(encoding="utf-8"))
        checksum = json.loads(CHECKSUM.read_text(encoding="utf-8"))
        self.assertEqual(bundel["sumber"], checksum)
        self.assertEqual(len(bundel["ayat"]), JUMLAH_AYAT)
        self.assertEqual(len(bundel["halaman"]), JUMLAH_HALAMAN)
        ayat = [(s, a, t) for s, a, t in bundel["ayat"]]
        self.assertEqual(checksum_ayat(ayat), checksum["tanzil-uthmani.txt"])
        font = (RESOURCES / "font" / "amiri_quran.ttf").read_bytes()
        self.assertEqual(hashlib.sha256(font).hexdigest(), checksum["AmiriQuran-Regular.ttf"])
        judul = (RESOURCES / "font" / "aref_ruqaa_bold.ttf").read_bytes()
        self.assertEqual(hashlib.sha256(judul).hexdigest(), checksum["ArefRuqaa-Bold.ttf"])

    def test_br21BasmalahTanzilDiAwalAyatSatuSetiapSuratKecualiFatihahDanTaubah(self) -> None:
        """Empat kata pertama ayat 1 = basmalah (surat 95 dan 97 memakai ejaan dengan syaddah tambahan)."""
        bundel = json.loads((RESOURCES / "files" / "mushaf" / "mushaf.json").read_text(encoding="utf-8"))
        teks = {(s, a): t for s, a, t in bundel["ayat"]}
        basmalah = teks[(1, 1)].split(" ")
        syaddah = "\u0651"
        for surat in range(2, 115):
            kata = teks[(surat, 1)].split(" ")
            if surat == 9:
                self.assertNotEqual(
                    [k.replace(syaddah, "") for k in kata[:4]], [k.replace(syaddah, "") for k in basmalah]
                )
                continue
            self.assertEqual(
                [k.replace(syaddah, "") for k in kata[:4]], [k.replace(syaddah, "") for k in basmalah], surat
            )
            self.assertGreater(len(kata), 4, surat)

    def test_tokenTanpaHurufHanyalahTandaWaqafSajdahDanRubDanSemuaTandaAda(self) -> None:
        bundel = json.loads((RESOURCES / "files" / "mushaf" / "mushaf.json").read_text(encoding="utf-8"))
        for surat, ayat, teks in bundel["ayat"]:
            for kata in teks.split(" "):
                if not any(unicodedata.category(c).startswith("L") for c in kata):
                    self.assertIn(kata, TANDA, (surat, ayat))
        jumlah = hitung_tanda([(s, a, t) for s, a, t in bundel["ayat"]])
        for tanda, nama in TANDA.items():
            self.assertGreater(jumlah[tanda], 0, nama)
        self.assertEqual(jumlah["\u06e9"], 15)


class TesDaftar(unittest.TestCase):
    def xml(self, surat: int = 114, juz: int = 30) -> str:
        isi = "".join(
            f'<sura index="{i}" ayas="7" start="0" name="nama{i}" tname="Latin-{i}" ename="e" type="x" />\n'
            for i in range(1, surat + 1)
        )
        isi += "".join(f'<juz index="{i}" sura="{i}" aya="1" />\n' for i in range(1, juz + 1))
        return isi

    def test_bacaDaftarMembaca114SuratDan30Juz(self) -> None:
        daftar = baca_daftar(self.xml())
        self.assertEqual(len(daftar["surat"]), 114)
        self.assertEqual(daftar["surat"][1], {"nomor": 2, "ayat": 7, "arab": "nama2", "latin": "Latin-2"})
        self.assertEqual(daftar["juz"][29], [30, 1])

    def test_bacaDaftarMenolakJumlahSalah(self) -> None:
        with self.assertRaisesRegex(DataRusak, "Jumlah surat"):
            baca_daftar(self.xml(surat=113))
        with self.assertRaisesRegex(DataRusak, "Jumlah juz"):
            baca_daftar(self.xml(juz=29))
