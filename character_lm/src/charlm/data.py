import argparse
import array
import json
from pathlib import Path
import unicodedata

from datasets import load_dataset

from .unicode_codec import BOS_ID, EOS_ID, normalize_text

DEFAULT_LANGUAGES = [
    "por_Latn",
    "spa_Latn",
    "fra_Latn",
    "pol_Latn",
    "arb_Arab",
    "tha_Thai",
    "jpn_Jpan",
    "kor_Hang",
]


def flush_buffer(buffer, handle):
    if buffer:
        buffer.tofile(handle)
        buffer = array.array("I")
    return buffer


def append_document(text, buffer, max_chars):
    text = normalize_text(text).strip()
    if len(text) < 40:
        return False
    if max_chars > 0:
        text = text[:max_chars]
    allowed = sum(1 for ch in text if ch in "\n\r\t" or unicodedata.category(ch)[0] != "C")
    if not text or allowed / max(1, len(text)) < 0.85:
        return False
    buffer.extend(ord(ch) for ch in text)
    buffer.append(EOS_ID)
    return True


def prepare(args):
    output_dir = Path(args.output_dir)
    output_dir.mkdir(parents=True, exist_ok=True)
    train_path = output_dir / "train.bin"
    val_path = output_dir / "val.bin"
    train_buffer = array.array("I", [BOS_ID])
    val_buffer = array.array("I", [BOS_ID])
    train_docs = 0
    val_docs = 0
    train_tokens = 1
    val_tokens = 1
    language_results = {}

    with train_path.open("wb") as train_file, val_path.open("wb") as val_file:
        for language in args.languages.split(","):
            language = language.strip()
            if not language:
                continue
            seen = 0
            accepted = 0
            try:
                dataset = load_dataset(
                    args.dataset,
                    name=language,
                    split="train",
                    streaming=True,
                )
                for row in dataset:
                    if seen >= args.docs_per_language:
                        break
                    seen += 1
                    text = row.get("text", "") if isinstance(row, dict) else ""
                    text = text if isinstance(text, str) else ""
                    use_validation = seen % 20 == 0
                    target_buffer = val_buffer if use_validation else train_buffer
                    before = len(target_buffer)
                    if not append_document(text, target_buffer, args.max_chars):
                        continue
                    accepted += 1
                    added = len(target_buffer) - before
                    if use_validation:
                        val_docs += 1
                        val_tokens += added
                    else:
                        train_docs += 1
                        train_tokens += added

                    if len(train_buffer) >= 1_000_000:
                        train_buffer = flush_buffer(train_buffer, train_file)
                    if len(val_buffer) >= 1_000_000:
                        val_buffer = flush_buffer(val_buffer, val_file)

                language_results[language] = {"seen": seen, "accepted": accepted}
                print(f"{language}: {accepted}/{seen} documents accepted")
            except Exception as exc:
                language_results[language] = {
                    "seen": seen,
                    "accepted": accepted,
                    "error": str(exc)[:500],
                }
                print(f"WARNING: {language} failed: {exc}")

        for local_path in args.local_text:
            path = Path(local_path)
            if not path.is_file():
                print(f"WARNING: local file not found: {path}")
                continue
            accepted = 0
            with path.open("r", encoding="utf-8", errors="replace") as source:
                for line in source:
                    before = len(train_buffer)
                    if append_document(line, train_buffer, args.max_chars):
                        accepted += 1
                        train_docs += 1
                        train_tokens += len(train_buffer) - before
                    if len(train_buffer) >= 1_000_000:
                        train_buffer = flush_buffer(train_buffer, train_file)
            language_results[str(path)] = {"accepted": accepted}

        if args.teacher_jsonl:
            teacher_path = Path(args.teacher_jsonl)
            if teacher_path.is_file():
                accepted = 0
                with teacher_path.open("r", encoding="utf-8") as source:
                    for line in source:
                        try:
                            item = json.loads(line)
                        except json.JSONDecodeError:
                            continue
                        prompt = str(item.get("prompt", "")).strip()
                        completion = str(item.get("completion", "")).strip()
                        if not prompt or not completion:
                            continue
                        text = f"Usuário: {prompt}\nAssistente: {completion}"
                        before = len(train_buffer)
                        if append_document(text, train_buffer, args.max_chars):
                            accepted += 1
                            train_docs += 1
                            train_tokens += len(train_buffer) - before
                        if len(train_buffer) >= 1_000_000:
                            train_buffer = flush_buffer(train_buffer, train_file)
                language_results["teacher_jsonl"] = {"accepted": accepted}

        train_buffer.tofile(train_file)
        val_buffer.tofile(val_file)

    if train_docs == 0:
        raise RuntimeError("No training documents were accepted. Check dataset names and internet access.")

    metadata = {
        "dataset": args.dataset,
        "languages": language_results,
        "train_documents": train_docs,
        "validation_documents": val_docs,
        "train_codepoints": train_tokens,
        "validation_codepoints": val_tokens,
        "encoding": "little-endian uint32 Unicode codepoint IDs",
        "normalization": "NFC",
    }
    (output_dir / "metadata.json").write_text(
        json.dumps(metadata, ensure_ascii=False, indent=2),
        encoding="utf-8",
    )
    print(json.dumps(metadata, ensure_ascii=False, indent=2))


def main():
    parser = argparse.ArgumentParser(description="Stream multilingual text into Unicode codepoint shards.")
    parser.add_argument("--dataset", default="HuggingFaceFW/fineweb-2")
    parser.add_argument("--languages", default=",".join(DEFAULT_LANGUAGES))
    parser.add_argument("--docs-per-language", type=int, default=500)
    parser.add_argument("--max-chars", type=int, default=20000)
    parser.add_argument("--output-dir", default="data")
    parser.add_argument("--teacher-jsonl", default="")
    parser.add_argument("--local-text", action="append", default=[])
    args = parser.parse_args()
    if args.docs_per_language <= 0:
        parser.error("--docs-per-language must be positive.")
    prepare(args)


if __name__ == "__main__":
    main()
