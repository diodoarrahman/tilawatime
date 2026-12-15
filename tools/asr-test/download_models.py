#!/usr/bin/env python3
"""Unduh model kandidat dari Hugging Face ke models/<nama>/ dan catat checksum + revisinya.

python download_models.py                 # semua model
python download_models.py quran-asr-tiny  # satu model
"""

from __future__ import annotations

import argparse
import json
import shutil
import sys
from pathlib import Path

from asrtest.models import MODELS, sha256

HERE = Path(__file__).resolve().parent
MODELS_ROOT = HERE / "models"


def check_sha256sums(model_dir: Path) -> None:
    """Bila repo model menyediakan SHA256SUMS, cocokkan dengan file yang diunduh."""
    sums = model_dir / "SHA256SUMS"
    if not sums.exists():
        return
    for line in sums.read_text(encoding="utf-8").splitlines():
        parts = line.split()
        if len(parts) != 2:
            continue
        digest, filename = parts[0], parts[1].lstrip("*")
        target = model_dir / filename
        if target.exists() and sha256(target) != digest:
            raise SystemExit(f"SHA256 {filename} tidak cocok dengan SHA256SUMS pembuat model. Hentikan.")


def download(name: str) -> None:
    from huggingface_hub import HfApi, hf_hub_download

    spec = MODELS[name]
    target = MODELS_ROOT / name
    target.mkdir(parents=True, exist_ok=True)
    revision = HfApi().model_info(spec.repo_id).sha
    print(f"[{name}] {spec.repo_id} @ {revision} ({spec.license}, {spec.role})")
    for filename in spec.files:
        cached = hf_hub_download(repo_id=spec.repo_id, filename=filename, revision=revision)
        shutil.copyfile(cached, target / filename)
        print(f"  - {filename}")
    check_sha256sums(target)
    checksums = {f: sha256(target / f) for f in spec.files if f != "SHA256SUMS"}
    (target / "checksums.json").write_text(json.dumps(checksums, indent=2), encoding="utf-8")
    (target / "revision.txt").write_text(f"{spec.repo_id}@{revision}\n", encoding="utf-8")


def main() -> int:
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("models", nargs="*", help=f"nama model: {', '.join(MODELS)} (kosong = semua)")
    args = parser.parse_args()
    unknown = [m for m in args.models if m not in MODELS]
    if unknown:
        parser.error(f"model tidak dikenal: {unknown}")
    for name in args.models or list(MODELS):
        download(name)
    print(f"Selesai. Model ada di {MODELS_ROOT}")
    return 0


if __name__ == "__main__":
    sys.exit(main())
