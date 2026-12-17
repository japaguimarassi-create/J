import argparse
import json
import os
from pathlib import Path
import time

import httpx


ENDPOINT = "https://openrouter.ai/api/v1/chat/completions"
SYSTEM_PROMPT = (
    "You are a careful multilingual tutor generating high-quality training examples. "
    "Answer the user in the same language as the request. Be accurate, explain reasoning "
    "clearly when useful, and do not invent facts. Return only the answer, not metadata."
)


def read_prompts(path):
    prompts = []
    with Path(path).open("r", encoding="utf-8") as source:
        for line in source:
            line = line.strip()
            if not line:
                continue
            try:
                item = json.loads(line)
                prompt = item.get("prompt", "") if isinstance(item, dict) else str(item)
            except json.JSONDecodeError:
                prompt = line
            if prompt:
                prompts.append(str(prompt))
    return prompts


def main():
    parser = argparse.ArgumentParser(description="Generate optional teacher examples through OpenRouter.")
    parser.add_argument("--prompts", default="prompts.seed.jsonl")
    parser.add_argument("--output", default="data/teacher_pairs.jsonl")
    parser.add_argument("--model", default="openrouter/free")
    parser.add_argument("--limit", type=int, default=50)
    parser.add_argument("--max-tokens", type=int, default=1200)
    parser.add_argument("--delay", type=float, default=1.3)
    args = parser.parse_args()

    api_key = os.environ.get("OPENROUTER_API_KEY")
    if not api_key:
        raise SystemExit("Set OPENROUTER_API_KEY as an environment variable or platform secret. Do not commit it.")

    prompts = read_prompts(args.prompts)[: args.limit]
    if not prompts:
        raise SystemExit("No prompts found.")

    output_path = Path(args.output)
    output_path.parent.mkdir(parents=True, exist_ok=True)
    headers = {
        "Authorization": f"Bearer {api_key}",
        "Content-Type": "application/json",
        "HTTP-Referer": "https://github.com/japaguimarassi-create/J",
        "X-Title": "Character Language Model Teacher Data",
    }

    with httpx.Client(timeout=90.0, headers=headers) as client:
        with output_path.open("a", encoding="utf-8") as output:
            for index, prompt in enumerate(prompts, start=1):
                payload = {
                    "model": args.model,
                    "messages": [
                        {"role": "system", "content": SYSTEM_PROMPT},
                        {"role": "user", "content": prompt},
                    ],
                    "temperature": 0.5,
                    "max_tokens": args.max_tokens,
                }
                for attempt in range(5):
                    try:
                        response = client.post(ENDPOINT, json=payload)
                        if response.status_code == 429 or response.status_code >= 500:
                            if attempt == 4:
                                response.raise_for_status()
                            time.sleep(min(30, 2 ** (attempt + 1)))
                            continue
                        response.raise_for_status()
                        data = response.json()
                        message = data["choices"][0]["message"]["content"]
                        if isinstance(message, list):
                            message = "".join(
                                part.get("text", "") for part in message if isinstance(part, dict)
                            )
                        completion = str(message).strip()
                        if not completion:
                            raise ValueError("Teacher returned an empty completion.")
                        record = {
                            "prompt": prompt,
                            "completion": completion,
                            "requested_model": args.model,
                            "teacher_model": data.get("model"),
                        }
                        output.write(json.dumps(record, ensure_ascii=False) + "\n")
                        output.flush()
                        print(f"{index}/{len(prompts)} saved; teacher={data.get('model')}")
                        break
                    except (httpx.HTTPError, KeyError, ValueError) as exc:
                        if attempt == 4:
                            print(f"Skipped prompt {index}: {exc}")
                        else:
                            time.sleep(min(30, 2 ** (attempt + 1)))
                time.sleep(max(0.0, args.delay))


if __name__ == "__main__":
    main()
