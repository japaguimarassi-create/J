import unicodedata
from typing import Iterable

EOS_ID = 0x110000
BOS_ID = 0x110001
PAD_ID = 0x110002
UNICODE_MAX = 0x10FFFF
SURROGATE_START = 0xD800
SURROGATE_END = 0xDFFF


def normalize_text(text: str) -> str:
    text = unicodedata.normalize("NFC", text)
    return "".join("\uFFFD" if SURROGATE_START <= ord(ch) <= SURROGATE_END else ch for ch in text)


def encode(text: str, add_bos: bool = False, add_eos: bool = False) -> list[int]:
    normalized = normalize_text(text)
    ids = [ord(ch) for ch in normalized]
    if add_bos:
        ids.insert(0, BOS_ID)
    if add_eos:
        ids.append(EOS_ID)
    return ids


def decode(ids: Iterable[int], skip_special: bool = True) -> str:
    chars = []
    for value in ids:
        value = int(value)
        if value in (BOS_ID, EOS_ID, PAD_ID):
            if skip_special:
                continue
            chars.append({BOS_ID: "<BOS>", EOS_ID: "<EOS>", PAD_ID: "<PAD>"}[value])
            continue
        if 0 <= value <= UNICODE_MAX:
            if SURROGATE_START <= value <= SURROGATE_END:
                chars.append("\uFFFD")
            else:
                chars.append(chr(value))
    return "".join(chars)


def split_codepoint(value):
    return (value >> 14) & 127, (value >> 7) & 127, value & 127
