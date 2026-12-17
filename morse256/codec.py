from __future__ import annotations

MORSE = {
    "A": ".-", "B": "-...", "C": "-.-.", "D": "-..", "E": ".",
    "F": "..-.", "G": "--.", "H": "....", "I": "..", "J": ".---",
    "K": "-.-", "L": ".-..", "M": "--", "N": "-.", "O": "---",
    "P": ".--.", "Q": "--.-", "R": ".-.", "S": "...", "T": "-",
    "U": "..-", "V": "...-", "W": ".--", "X": "-..-", "Y": "-.--",
    "Z": "--..", "0": "-----", "1": ".----", "2": "..---",
    "3": "...--", "4": "....-", "5": ".....", "6": "-....",
    "7": "--...", "8": "---..", "9": "----.",
    ".": ".-.-.-", ",": "--..--", "?": "..--..", "'": ".----.",
    "!": "-.-.--", "/": "-..-.", "(": "-.--.", ")": "-.--.-",
    "&": ".-...", ":": "---...", ";": "-.-.-.", "=": "-...-",
    "+": ".-.-.", "-": "-....-", "_": "..--.-", '"': ".-..-.",
    "$": "...-..-", "@": ".--.-."
}
REVERSE = {value: key for key, value in MORSE.items()}
DOT, DASH, SEP, SPECIAL = 0, 1, 2, 3
BOS = 256
SYMBOL_BASE = 257


def encode(text: str) -> list[int]:
    result: list[int] = []
    for char in text:
        code = MORSE.get(char.upper())
        if char == " ":
            result.extend((SEP, SEP))
        elif code is not None and len(char) == 1 and char.isascii():
            result.extend(DOT if symbol == "." else DASH for symbol in code)
            result.append(SEP)
        else:
            result.append(SPECIAL)
            for byte in char.encode("utf-8"):
                result.extend(DOT if (byte >> shift) & 1 == 0 else DASH
                              for shift in range(7, -1, -1))
            result.append(SEP)
    result.extend((SPECIAL, *([DOT] * 8)))
    return result


def decode(tokens: list[int]) -> str:
    output: list[str] = []
    segment: list[int] = []
    segments: list[list[int]] = []
    for token in tokens:
        if token == SEP:
            segments.append(segment)
            segment = []
        elif token in (DOT, DASH, SPECIAL):
            segment.append(token)
        else:
            raise ValueError(f"Invalid Morse token: {token}")
    if segment:
        segments.append(segment)

    for part in segments:
        if not part:
            output.append(" ")
            continue
        if part[0] == SPECIAL:
            bits = part[1:]
            if len(bits) % 8:
                raise ValueError("Malformed special-character byte sequence")
            data = bytearray()
            for offset in range(0, len(bits), 8):
                value = 0
                for bit in bits[offset:offset + 8]:
                    value = (value << 1) | (1 if bit == DASH else 0)
                if value == 0:
                    return "".join(output)
                data.append(value)
            output.append(data.decode("utf-8"))
        else:
            code = "".join("." if bit == DOT else "-" for bit in part)
            if code not in REVERSE:
                raise ValueError(f"Unknown Morse sequence: {code}")
            output.append(REVERSE[code])
    return "".join(output)
