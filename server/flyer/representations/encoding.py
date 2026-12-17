from __future__ import annotations

import string


BOS_ID = 256
EOS_ID = 257
PAD_ID = 258
VOCAB_SIZE = 259


class ByteTokenizer:
    """UTF-8 byte tokenizer with three reserved sequence-control tokens."""

    bos_id = BOS_ID
    eos_id = EOS_ID
    pad_id = PAD_ID
    vocab_size = VOCAB_SIZE

    def encode(self, text: str, *, add_special_tokens: bool = True) -> list[int]:
        values = list(text.encode("utf-8"))
        return [BOS_ID, *values, EOS_ID] if add_special_tokens else values

    def decode(self, token_ids: list[int], *, skip_special_tokens: bool = True) -> str:
        values = []
        for token in token_ids:
            if token in (BOS_ID, EOS_ID, PAD_ID) and skip_special_tokens:
                continue
            if 0 <= token <= 255:
                values.append(token)
            elif not skip_special_tokens:
                raise ValueError(f"unsupported special token: {token}")
        return bytes(values).decode("utf-8", errors="replace")


_MORSE = {
    "A": ".-", "B": "-...", "C": "-.-.", "D": "-..", "E": ".", "F": "..-.",
    "G": "--.", "H": "....", "I": "..", "J": ".---", "K": "-.-", "L": ".-..",
    "M": "--", "N": "-.", "O": "---", "P": ".--.", "Q": "--.-", "R": ".-.",
    "S": "...", "T": "-", "U": "..-", "V": "...-", "W": ".--", "X": "-..-",
    "Y": "-.--", "Z": "--..", "0": "-----", "1": ".----", "2": "..---",
    "3": "...--", "4": "....-", "5": ".....", "6": "-....", "7": "--...",
    "8": "---..", "9": "----.", ".": ".-.-.-", ",": "--..--", "?": "..--..",
    "'": ".----.", "!": "-.-.--", "/": "-..-.", "(": "-.--.", ")": "-.--.-",
    "&": ".-...", ":": "---...", ";": "-.-.-.", "=": "-...-", "+": ".-.-.",
    "-": "-....-", "_": "..--.-", '"': ".-..-.", "$": "...-..-", "@": ".--.-."
}
_MORSE_REVERSE = {value: key for key, value in _MORSE.items()}
_HEX = set(string.hexdigits.upper())


def encode_morse(text: str) -> str:
    """Encode uppercase Morse symbols and reversibly escape other Unicode codepoints."""
    tokens: list[str] = []
    for character in text:
        if character == " ":
            tokens.append("/")
        elif character in _MORSE:
            tokens.append(_MORSE[character])
        else:
            hex_value = format(ord(character), "X")
            encoded_hex = " ".join(_MORSE[digit] for digit in hex_value)
            tokens.append(f"~{encoded_hex}~")
    return " | ".join(tokens)


def decode_morse(encoded: str) -> str:
    output: list[str] = []
    for token in encoded.split(" | ") if encoded else []:
        if token == "/":
            output.append(" ")
        elif token.startswith("~") and token.endswith("~"):
            digits = token[1:-1].split()
            hex_value = "".join(_MORSE_REVERSE[item] for item in digits)
            if not hex_value or any(character not in _HEX for character in hex_value):
                raise ValueError("invalid Morse Unicode escape")
            output.append(chr(int(hex_value, 16)))
        else:
            if token not in _MORSE_REVERSE:
                raise ValueError(f"unknown Morse token: {token}")
            output.append(_MORSE_REVERSE[token])
    return "".join(output)


def encode_binary(text: str) -> str:
    return "".join(f"{byte:08b}" for byte in text.encode("utf-8"))


def decode_binary(bits: str) -> str:
    if any(bit not in "01" for bit in bits):
        raise ValueError("binary input may contain only 0 and 1")
    if len(bits) % 8:
        raise ValueError("binary length must be a multiple of 8")
    raw = bytes(int(bits[index:index + 8], 2) for index in range(0, len(bits), 8))
    return raw.decode("utf-8", errors="strict")
