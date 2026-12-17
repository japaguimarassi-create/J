from flyer.representations.encoding import (
    ByteTokenizer,
    decode_binary,
    decode_morse,
    encode_binary,
    encode_morse,
)


def test_byte_tokenizer_round_trip_multilingual():
    tokenizer = ByteTokenizer()
    source = "Olá, 世界 — привет — مرحبا"
    assert tokenizer.decode(tokenizer.encode(source)) == source
    assert tokenizer.vocab_size == 259


def test_morse_round_trip_including_unicode_and_case():
    source = "SOS olá 世界 🙂"
    assert decode_morse(encode_morse(source)) == source


def test_binary_round_trip_multilingual():
    source = "Flyer-AI: ação, 東京, 🧠"
    assert decode_binary(encode_binary(source)) == source
