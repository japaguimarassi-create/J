import argparse
import json
import random
import re
from pathlib import Path
from typing import Iterable

import numpy as np
from tokenizers import Tokenizer
from tokenizers.decoders import ByteLevel as ByteLevelDecoder
from tokenizers.models import BPE
from tokenizers.pre_tokenizers import ByteLevel
from tokenizers.trainers import BpeTrainer

SPECIAL_TOKENS = ["<pad>", "<unk>", "<bos>", "<eos>", "<fim_prefix>", "<fim_middle>", "<fim_suffix>"]
CODE_EXTENSIONS = {
    ".py", ".js", ".jsx", ".ts", ".tsx", ".java", ".kt", ".kts", ".go", ".rs",
    ".c", ".h", ".cpp", ".hpp", ".cs", ".php", ".rb", ".swift", ".html", ".htm",
    ".css", ".scss", ".sass", ".sql", ".json", ".yaml", ".yml", ".toml", ".md",
    ".sh", ".bat", ".ps1", ".xml", ".vue", ".svelte", ".astro", ".graphql", ".gql"
}
EXCLUDED_PARTS = {".git", "node_modules", ".next", ".vercel", "dist", "build", "coverage", "vendor", "target"}
SECRET_PATTERNS = [
    re.compile(r"(?i)(api[_-]?key|access[_-]?token|secret|password|private[_-]?key)\s*[:=]\s*['\"]?[^\s'\"]{8,}"),
    re.compile(r"-----BEGIN [A-Z ]*PRIVATE KEY-----[\s\S]*?-----END [A-Z ]*PRIVATE KEY-----"),
    re.compile(r"\bAIza[0-9A-Za-z_-]{30,}\b"),
    re.compile(r"\bgh[pousr]_[A-Za-z0-9_]{20,}\b"),
]


def clean_text(value: str) -> str:
    for pattern in SECRET_PATTERNS:
        value = pattern.sub("[REDACTED_SECRET]", value)
    return value.strip()


def serialize_record(record) -> str:
    if isinstance(record, str):
        return clean_text(record)
    if not isinstance(record, dict):
        return ""
    if isinstance(record.get("text"), str):
        return clean_text(record["text"])
    if isinstance(record.get("prompt"), str) and isinstance(record.get("completion"), str):
        return clean_text("### Instruction\n" + record["prompt"] + "\n### Response\n" + record["completion"])
    messages = record.get("messages")
    if isinstance(messages, list):
        chunks = []
        for message in messages:
            if isinstance(message, dict) and isinstance(message.get("content"), str):
                role = str(message.get("role", "user")).lower()
                chunks.append("### " + role + "\n" + message["content"])
        return clean_text("\n\n".join(chunks))
    return ""


def read_jsonl(path: Path) -> Iterable[str]:
    with path.open("r", encoding="utf-8", errors="replace") as handle:
        for line in handle:
            try:
                text = serialize_record(json.loads(line))
            except json.JSONDecodeError:
                text = clean_text(line)
            if len(text) >= 20:
                yield text


def read_project(root: Path, max_file_bytes: int):
    for path in root.rglob("*"):
        if not path.is_file() or any(part in EXCLUDED_PARTS for part in path.parts):
            continue
        if path.name.lower().startswith(".env") or path.name.lower() in {".npmrc", "credentials.json", "secrets.json"}:
            continue
        if path.suffix.lower() not in CODE_EXTENSIONS or path.stat().st_size > max_file_bytes:
            continue
        try:
            text = clean_text(path.read_text(encoding="utf-8", errors="replace"))
        except OSError:
            continue
        if len(text) >= 30:
            yield "### File: " + path.name + "\n" + text


def main():
    parser = argparse.ArgumentParser()
    parser.add_argument("--input", type=Path, required=True, help="JSONL corpus or project folder")
    parser.add_argument("--output", type=Path, default=Path("data"))
    parser.add_argument("--vocab-size", type=int, default=16384)
    parser.add_argument("--validation-ratio", type=float, default=0.02)
    parser.add_argument("--seed", type=int, default=42)
    parser.add_argument("--max-file-bytes", type=int, default=1000000)
    args = parser.parse_args()

    args.output.mkdir(parents=True, exist_ok=True)
    if args.input.is_dir():
        documents = list(read_project(args.input, args.max_file_bytes))
    elif args.input.suffix.lower() == ".jsonl":
        documents = list(read_jsonl(args.input))
    else:
        raise SystemExit("Input must be a folder of source files or a .jsonl corpus.")
    documents = list(dict.fromkeys(text for text in documents if len(text) >= 30))
    if len(documents) < 10:
        raise SystemExit("At least 10 distinct, non-empty training documents are required.")

    random.Random(args.seed).shuffle(documents)
    validation_count = max(1, int(len(documents) * args.validation_ratio))
    validation_docs = documents[:validation_count]
    training_docs = documents[validation_count:]

    tokenizer = Tokenizer(BPE(unk_token="<unk>"))
    tokenizer.pre_tokenizer = ByteLevel(add_prefix_space=False)
    tokenizer.decoder = ByteLevelDecoder()
    trainer = BpeTrainer(vocab_size=args.vocab_size, min_frequency=2, special_tokens=SPECIAL_TOKENS)
    tokenizer.train_from_iterator(training_docs, trainer=trainer, length=len(training_docs))
    tokenizer.save(str(args.output / "tokenizer.json"))
    bos_id = tokenizer.token_to_id("<bos>")
    eos_id = tokenizer.token_to_id("<eos>")

    def write_tokens(name, docs):
        path = args.output / name
        count = 0
        with path.open("wb") as output:
            for document in docs:
                ids = [bos_id] + tokenizer.encode(document).ids + [eos_id]
                np.asarray(ids, dtype=np.uint16).tofile(output)
                count += len(ids)
        return count

    train_tokens = write_tokens("train.bin", training_docs)
    valid_tokens = write_tokens("valid.bin", validation_docs)
    config_path = Path(__file__).with_name("config.json")
    if config_path.exists():
        config = json.loads(config_path.read_text(encoding="utf-8"))
        config["vocab_size"] = tokenizer.get_vocab_size()
        (args.output / "model_config.json").write_text(json.dumps(config, indent=2), encoding="utf-8")
    metadata = {
        "documents": len(documents),
        "training_documents": len(training_docs),
        "validation_documents": len(validation_docs),
        "training_tokens": train_tokens,
        "validation_tokens": valid_tokens,
        "vocab_size": tokenizer.get_vocab_size(),
        "dtype": "uint16",
        "secret_redaction": "enabled",
        "seed": args.seed,
    }
    (args.output / "dataset.json").write_text(json.dumps(metadata, indent=2), encoding="utf-8")
    print(json.dumps(metadata, indent=2))


if __name__ == "__main__":
    main()
