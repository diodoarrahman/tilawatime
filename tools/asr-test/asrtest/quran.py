"""Membaca teks Al-Qur'an rujukan (Tanzil, format "surah|ayat|teks")."""

from __future__ import annotations

from pathlib import Path

from asrtest.text import BASMALAH

AYAH_COUNT_TOTAL = 6236


class QuranText:
    def __init__(self, verses: dict[tuple[int, int], str]):
        if not verses:
            raise ValueError("Teks Al-Qur'an kosong")
        self._verses = verses
        self._last_ayah: dict[int, int] = {}
        for surah, ayah in verses:
            self._last_ayah[surah] = max(ayah, self._last_ayah.get(surah, 0))

    @classmethod
    def from_file(cls, path: Path) -> QuranText:
        verses: dict[tuple[int, int], str] = {}
        for line in path.read_text(encoding="utf-8").splitlines():
            line = line.strip().lstrip("﻿")
            if not line or line.startswith("#"):
                continue
            parts = line.split("|", 2)
            if len(parts) != 3:
                raise ValueError(f"Baris tidak sesuai format surah|ayat|teks: {line[:40]!r}")
            surah, ayah, text = int(parts[0]), int(parts[1]), parts[2]
            # Tanzil menempelkan basmalah di depan ayat 1. Itu bagian ayat hanya di Al-Fatihah.
            if ayah == 1 and surah != 1:
                text = text.removeprefix(f"{BASMALAH} ")
            verses[(surah, ayah)] = text
        return cls(verses)

    def __len__(self) -> int:
        return len(self._verses)

    def ayah(self, surah: int, ayah: int) -> str:
        try:
            return self._verses[(surah, ayah)]
        except KeyError as exc:
            raise KeyError(f"Ayat {surah}:{ayah} tidak ada di teks rujukan") from exc

    def surah(self, surah: int) -> list[tuple[int, str]]:
        """Semua (nomor ayat, teks) dalam satu surah."""
        return [(a, text) for (s, a), text in self._verses.items() if s == surah]

    def neighbour(self, surah: int, ayah: int) -> tuple[int, int]:
        """Ayat tetangga untuk uji 'salah ayat': ayat berikutnya, atau sebelumnya bila ayat terakhir."""
        if ayah < self._last_ayah[surah]:
            return surah, ayah + 1
        return surah, ayah - 1
