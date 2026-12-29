class ByteTokenizer:
    pad_id = 0
    bos_id = 1
    eos_id = 2
    offset = 4
    vocab_size = 260

    def encode(self, text, add_special_tokens=True):
        ids = [b + self.offset for b in text.encode("utf-8")]
        return ([self.bos_id] + ids + [self.eos_id]) if add_special_tokens else ids

    def decode(self, ids, skip_special_tokens=True):
        data = bytearray()
        for token in ids:
            token = int(token)
            if token >= self.offset and token < self.vocab_size:
                data.append(token - self.offset)
            elif not skip_special_tokens and token in (self.bos_id, self.eos_id):
                continue
        return data.decode("utf-8", errors="replace")
