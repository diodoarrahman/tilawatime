import pytest

from asrtest.ctc import greedy_decode, load_vocab

VOCAB = ["▁قل", "▁هو", "▁الله", "▁احد", "ا", "<blank>"]
BLANK = 5


def test_token_berulang_digabung_dan_blank_dibuang():
    frames = [0, 0, BLANK, 1, 1, 2, BLANK, BLANK, 3]
    assert greedy_decode(frames, VOCAB, BLANK) == "قل هو الله احد"


def test_blank_memisahkan_token_sama():
    assert greedy_decode([4, BLANK, 4], VOCAB, BLANK) == "اا"
    assert greedy_decode([4, 4], VOCAB, BLANK) == "ا"


@pytest.mark.parametrize(
    "raw",
    [
        ["a", "b", "c"],
        {"a": 0, "b": 1, "c": 2},
        {"0": "a", "1": "b", "2": "c"},
        {"vocab": ["a", "b", "c"]},
    ],
)
def test_berbagai_format_vocab(raw):
    assert load_vocab(raw) == ["a", "b", "c"]


def test_format_vocab_asing_ditolak():
    with pytest.raises(ValueError):
        load_vocab("bukan vocab")
