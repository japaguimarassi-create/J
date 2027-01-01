#!/usr/bin/env python3
import argparse
import signal
import sys
import time
from datetime import datetime, timezone
from pathlib import Path

ROOT = Path(__file__).resolve().parent
LOG = ROOT / "run.log"
STOP = ROOT / "STOP"
running = True

def stop_handler(signum, frame):
    global running
    running = False

def write_log(message):
    stamp = datetime.now(timezone.utc).isoformat(timespec="seconds")
    with LOG.open("a", encoding="utf-8") as stream:
        stream.write(f"{stamp} {message}\n")
        stream.flush()

def main():
    parser = argparse.ArgumentParser(description="No-op heartbeat timer; never accesses user files.")
    parser.add_argument("--seconds", type=int, default=43200)
    parser.add_argument("--interval", type=int, default=60)
    args = parser.parse_args()

    if args.seconds < 1 or args.interval < 1:
        parser.error("--seconds and --interval must be positive integers")

    signal.signal(signal.SIGINT, stop_handler)
    signal.signal(signal.SIGTERM, stop_handler)

    deadline = time.monotonic() + args.seconds
    write_log(f"START duration_seconds={args.seconds} interval_seconds={args.interval}")

    try:
        while running:
            remaining = deadline - time.monotonic()
            if remaining <= 0:
                break
            if STOP.exists():
                write_log("STOP requested by sandbox/STOP")
                break
            write_log(f"HEARTBEAT remaining_seconds={int(remaining)}")
            time.sleep(min(args.interval, remaining))
        write_log("END")
    except Exception as exc:
        write_log(f"ERROR type={type(exc).__name__}")
        raise

if __name__ == "__main__":
    main()
