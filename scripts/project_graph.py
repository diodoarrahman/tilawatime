#!/usr/bin/env python3
"""Membuat docs/PROJECT_GRAPH.md dari modul Gradle dan ketergantungannya.

Pemakaian:
    python3 scripts/project_graph.py          # tulis ulang file
    python3 scripts/project_graph.py --check  # gagal (exit 1) bila file basi; dipakai CI
"""

from __future__ import annotations

import argparse
import re
import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
OUTPUT = ROOT / "docs" / "PROJECT_GRAPH.md"

INCLUDE_RE = re.compile(r'include\(\s*"(:[\w\-:]+)"\s*\)')
PROJECT_DEP_RE = re.compile(r"(\w+)\(\s*projects\.([\w.]+)\s*\)")
PLUGIN_RE = re.compile(r"alias\(libs\.plugins\.([\w.]+)\)")


def accessor_to_path(accessor: str) -> str:
    """`projects.composeApp` -> `:composeApp` (Gradle memakai nama apa adanya bila tanpa tanda hubung)."""
    return ":" + ":".join(accessor.split("."))


def modules() -> list[str]:
    settings = (ROOT / "settings.gradle.kts").read_text(encoding="utf-8")
    return INCLUDE_RE.findall(settings)


def module_dir(path: str) -> Path:
    return ROOT / path.lstrip(":").replace(":", "/")


def describe(path: str) -> tuple[list[str], list[tuple[str, str]]]:
    build = module_dir(path) / "build.gradle.kts"
    text = build.read_text(encoding="utf-8") if build.exists() else ""
    plugins = sorted(set(PLUGIN_RE.findall(text)))
    deps = sorted({(accessor_to_path(acc), conf) for conf, acc in PROJECT_DEP_RE.findall(text)})
    return plugins, deps


def render() -> str:
    mods = modules()
    lines = [
        "# Graf proyek",
        "",
        "<!-- File ini dibuat otomatis oleh scripts/project_graph.py. Jangan diedit manual. -->",
        "",
        "## Modul Gradle",
        "",
        "| Modul | Plugin | Bergantung pada |",
        "|---|---|---|",
    ]
    edges: list[tuple[str, str]] = []
    for mod in mods:
        plugins, deps = describe(mod)
        dep_text = ", ".join(f"`{d}` ({c})" for d, c in deps) or "-"
        plugin_text = ", ".join(f"`{p}`" for p in plugins) or "-"
        lines.append(f"| `{mod}` | {plugin_text} | {dep_text} |")
        edges.extend((mod, d) for d, _ in deps)

    lines += ["", "## Diagram", "", "```mermaid", "graph TD"]
    for mod in mods:
        node = mod.lstrip(":").replace(":", "_")
        lines.append(f'    {node}["{mod}"]')
    for src, dst in sorted(set(edges)):
        lines.append(f"    {src.lstrip(':').replace(':', '_')} --> {dst.lstrip(':').replace(':', '_')}")
    lines += ["```", ""]
    lines += [
        "## Tabel database",
        "",
        "Belum ada. Bagian ini diisi otomatis dari skema Room (`*/schemas/`) mulai milestone M2.",
        "",
    ]
    return "\n".join(lines)


def main() -> int:
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--check", action="store_true", help="gagal bila PROJECT_GRAPH.md basi")
    args = parser.parse_args()

    content = render()
    if args.check:
        current = OUTPUT.read_text(encoding="utf-8") if OUTPUT.exists() else ""
        if current != content:
            print("docs/PROJECT_GRAPH.md basi. Jalankan: python3 scripts/project_graph.py", file=sys.stderr)
            return 1
        print("docs/PROJECT_GRAPH.md sudah sesuai.")
        return 0

    OUTPUT.write_text(content, encoding="utf-8")
    print(f"Ditulis: {OUTPUT.relative_to(ROOT)}")
    return 0


if __name__ == "__main__":
    sys.exit(main())
