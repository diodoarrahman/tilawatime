"""Menemukan rekaman dan membaca labelnya dari nama file.

Susunan folder (lihat PANDUAN_REKAM.md):
    data/wav/<penutur>/<surah>_<ayat>_<jenis>[_<nomor>].wav
Contoh: data/wav/P1/001_002_benar.wav, data/wav/P3/067_001_salah_2.wav
"""

from __future__ import annotations

import re
from dataclasses import dataclass
from pathlib import Path

# Jenis rekaman dan apakah seharusnya DITERIMA verifikator.
KINDS: dict[str, bool] = {
    "benar": True,  # dibaca benar, tempat tenang
    "berisik": True,  # dibaca benar, ada suara latar
    "cepat": True,  # dibaca benar, tempo cepat
    "salah": False,  # sengaja salah: lompat kata, ganti kata, berhenti di tengah
}

_NAME = re.compile(r"^(\d{3})_(\d{3})_([a-z]+)(?:_(\d+))?$")


@dataclass(frozen=True)
class Clip:
    path: Path
    speaker: str
    surah: int
    ayah: int
    kind: str

    @property
    def should_accept(self) -> bool:
        return KINDS[self.kind]


def parse_name(path: Path, speaker: str) -> Clip:
    match = _NAME.match(path.stem)
    if not match:
        raise ValueError(f"Nama file tidak sesuai pola SSS_AAA_jenis[_n]: {speaker}/{path.name}")
    surah, ayah, kind = int(match.group(1)), int(match.group(2)), match.group(3)
    if kind not in KINDS:
        raise ValueError(f"Jenis '{kind}' tidak dikenal di {speaker}/{path.name}; pilihan: {sorted(KINDS)}")
    if not 1 <= surah <= 114 or ayah < 1:
        raise ValueError(f"Nomor surah/ayat tidak masuk akal di {speaker}/{path.name}")
    return Clip(path=path, speaker=speaker, surah=surah, ayah=ayah, kind=kind)


def discover(root: Path, suffix: str = ".wav") -> list[Clip]:
    """Kumpulkan semua klip di root/<penutur>/*.wav, urut berdasarkan penutur lalu nama."""
    clips: list[Clip] = []
    for speaker_dir in sorted(p for p in root.iterdir() if p.is_dir()):
        for file in sorted(speaker_dir.glob(f"*{suffix}")):
            clips.append(parse_name(file, speaker_dir.name))
    return clips
