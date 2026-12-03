import argparse
import json
import os
import sys
import time
from pathlib import Path

import requests

BASE_URL = "https://openapi.tripo3d.com/v3"
DEFAULT_MODEL = "P1-20260311"
MODEL_FACE_LIMITS = {
    "P1-20260311": (50, 20000),
    "P2-20260801": (50, 50000),
    "v3.1-20260211": (10000, 50000),
}
POLL_SECONDS = 8
MAX_WAIT_SECONDS = 3600


def fail(message: str) -> None:
    raise SystemExit(message)


def request_json(method: str, url: str, api_key: str, **kwargs) -> dict:
    headers = kwargs.pop("headers", {})
    headers["Authorization"] = f"Bearer {api_key}"
    headers["Content-Type"] = "application/json"
    try:
        response = requests.request(method, url, headers=headers, timeout=(20, 90), **kwargs)
        response.raise_for_status()
        payload = response.json()
    except requests.RequestException as exc:
        fail(f"Tripo request failed: {exc}")
    except ValueError:
        fail("Tripo returned an invalid JSON response.")

    if payload.get("code", 0) != 0:
        fail(
            "Tripo API error: "
            + str(payload.get("message", "Unknown error"))
            + " | request_id="
            + str(payload.get("request_id", "unavailable"))
        )
    return payload.get("data", {})


def main() -> int:
    parser = argparse.ArgumentParser(description="Generate and download a Tripo v3 mobile asset.")
    parser.add_argument("--prompt", required=True, help="Asset description, maximum 1024 characters.")
    parser.add_argument("--output", required=True, help="Destination model path.")
    parser.add_argument("--model", choices=MODEL_FACE_LIMITS, default=DEFAULT_MODEL)
    parser.add_argument("--face-limit", type=int, default=20000)
    parser.add_argument("--negative-prompt", default="broken topology, unreadable silhouette, blurry textures")
    parser.add_argument("--texture-quality", choices=["fast", "standard", "detailed"], default="standard")
    args = parser.parse_args()

    if len(args.prompt) > 1024:
        fail("Prompt exceeds Tripo's 1024-character limit.")
    if len(args.negative_prompt) > 255:
        fail("Negative prompt exceeds Tripo's 255-character limit.")

    minimum_faces, maximum_faces = MODEL_FACE_LIMITS[args.model]
    if not minimum_faces <= args.face_limit <= maximum_faces:
        fail(
            f"Model {args.model} accepts a face_limit from "
            f"{minimum_faces} to {maximum_faces} in this project profile."
        )

    api_key = os.environ.get("TRIPO_API_KEY")
    if not api_key:
        fail("Set TRIPO_API_KEY in the environment. Never commit the key.")

    payload = request_json(
        "POST",
        f"{BASE_URL}/generation/text-to-model",
        api_key,
        json={
            "prompt": args.prompt,
            "negative_prompt": args.negative_prompt,
            "model": args.model,
            "face_limit": args.face_limit,
            "texture": True,
            "pbr": True,
            "texture_quality": args.texture_quality,
            "auto_size": True,
            "compress": "geometry",
        },
    )

    task_id = payload.get("task_id")
    if not task_id:
        fail("Tripo did not return a task_id.")

    print(f"Task created: {task_id}")
    deadline = time.monotonic() + MAX_WAIT_SECONDS
    task_data = {}

    while time.monotonic() < deadline:
        task_data = request_json("GET", f"{BASE_URL}/tasks/{task_id}", api_key)
        status = task_data.get("status")
        print(f"Status: {status} | progress: {task_data.get('progress', 0)}%")

        if status == "success":
            break
        if status in {"failed", "cancelled"}:
            fail(f"Tripo task ended with status {status}: {task_data.get('message', 'no details')}")
        time.sleep(POLL_SECONDS)
    else:
        fail(f"Timed out waiting for Tripo task {task_id}. Query it again in the Tripo console.")

    model_url = (task_data.get("output") or {}).get("model_url")
    if not model_url:
        fail("Task succeeded but no output.model_url was returned.")

    destination = Path(args.output).expanduser()
    destination.parent.mkdir(parents=True, exist_ok=True)
    temporary_path = destination.with_suffix(destination.suffix + ".part")

    try:
        with requests.get(model_url, stream=True, timeout=(20, 180)) as response:
            response.raise_for_status()
            with temporary_path.open("wb") as file_handle:
                for chunk in response.iter_content(chunk_size=1024 * 1024):
                    if chunk:
                        file_handle.write(chunk)
        if temporary_path.stat().st_size == 0:
            fail("Downloaded model is empty.")
        temporary_path.replace(destination)
    except requests.RequestException as exc:
        if temporary_path.exists():
            temporary_path.unlink()
        fail(f"Model download failed: {exc}")

    metadata = {
        "provider": "Tripo API",
        "api_version": "v3",
        "model": args.model,
        "task_id": task_id,
        "prompt": args.prompt,
        "face_limit": args.face_limit,
        "texture_quality": args.texture_quality,
        "downloaded_file": destination.name,
        "downloaded_bytes": destination.stat().st_size,
        "status": "downloaded_needs_review",
    }
    metadata_path = destination.with_suffix(destination.suffix + ".json")
    metadata_path.write_text(json.dumps(metadata, indent=2, ensure_ascii=False), encoding="utf-8")

    print(f"Downloaded: {destination}")
    print(f"Metadata: {metadata_path}")
    print("Next: inspect mesh, rig compatibility, materials, scale and mobile LODs.")
    return 0


if __name__ == "__main__":
    sys.exit(main())
