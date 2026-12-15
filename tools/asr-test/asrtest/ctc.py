"""Dekode CTC rakus (greedy) untuk model yang hanya mengeluarkan probabilitas per token."""

from __future__ import annotations

from collections.abc import Sequence

WORD_BOUNDARY = "▁"  # "▁" penanda awal kata SentencePiece


def greedy_decode(frame_ids: Sequence[int], vocab: Sequence[str], blank_id: int) -> str:
    """Gabungkan token berulang, buang token kosong (blank), lalu susun jadi teks.

    Contoh: [5, 5, blank, 5, 7] -> token 5, 5, 7 (blank memisahkan dua huruf sama).
    """
    pieces: list[str] = []
    previous = None
    for token_id in frame_ids:
        if token_id != previous and token_id != blank_id:
            pieces.append(vocab[token_id])
        previous = token_id
    text = "".join(pieces).replace(WORD_BOUNDARY, " ")
    return " ".join(text.split())


def load_vocab(raw: object) -> list[str]:
    """Terima beberapa bentuk vocab.json: list token, {token: id}, atau {id: token}."""
    if isinstance(raw, list):
        return [str(t) for t in raw]
    if isinstance(raw, dict):
        if all(isinstance(v, int) for v in raw.values()):
            size = max(raw.values()) + 1
            vocab = [""] * size
            for token, idx in raw.items():
                vocab[idx] = token
            return vocab
        if all(str(k).isdigit() for k in raw):
            size = max(int(k) for k in raw) + 1
            vocab = [""] * size
            for idx, token in raw.items():
                vocab[int(idx)] = str(token)
            return vocab
        for key in ("vocab", "tokens", "labels", "id_to_token"):
            if key in raw:
                return load_vocab(raw[key])
    raise ValueError("Format vocab.json tidak dikenali")
