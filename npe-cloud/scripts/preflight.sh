#!/usr/bin/env bash
set -Eeuo pipefail

failures=0

print_value() {
  printf '%-24s %s\n' "$1" "$2"
}

check_command() {
  if command -v "$1" >/dev/null 2>&1; then
    print_value "$1" "available"
  else
    print_value "$1" "missing"
  fi
}

print_value "timestamp_utc" "$(date -u +%Y-%m-%dT%H:%M:%SZ)"
print_value "hostname" "$(hostname)"
print_value "operating_system" "$(uname -s)"
print_value "architecture" "$(uname -m)"
print_value "logical_cpus" "$(getconf _NPROCESSORS_ONLN 2>/dev/null || printf unknown)"

if [[ -r /proc/meminfo ]]; then
  memory_kb="$(awk '/^MemTotal:/ {print $2}' /proc/meminfo)"
  print_value "memory_gb" "$(awk -v kb="$memory_kb" 'BEGIN {printf "%.2f", kb/1048576}')"
else
  print_value "memory_gb" "unknown"
fi

print_value "root_disk" "$(df -h / | awk 'NR==2 {print $2 " total, " $4 " available"}')"

if command -v nvidia-smi >/dev/null 2>&1; then
  print_value "nvidia_driver" "available"
  nvidia-smi --query-gpu=name,memory.total,driver_version --format=csv,noheader || failures=$((failures + 1))
else
  print_value "nvidia_driver" "not detected"
fi

check_command python3
check_command git
check_command curl
check_command sha256sum
check_command tar

if command -v python3 >/dev/null 2>&1; then
  python3 - <<'PY'
import importlib.util
import platform
import sys

print(f"python_version            {sys.version.split()[0]}")
print(f"python_architecture       {platform.machine()}")

for module in ("torch", "transformers", "datasets", "peft", "trl", "safetensors"):
    available = importlib.util.find_spec(module) is not None
    print(f"{module:24} {'available' if available else 'missing'}")

if importlib.util.find_spec("torch") is not None:
    import torch
    print(f"torch_version             {torch.__version__}")
    print(f"cuda_available            {torch.cuda.is_available()}")
    print(f"cuda_device_count         {torch.cuda.device_count()}")
    if torch.cuda.is_available():
        for index in range(torch.cuda.device_count()):
            print(f"cuda_device_{index}            {torch.cuda.get_device_name(index)}")
PY
fi

if [[ -n "${NPE_REQUIRED_FREE_GB:-}" ]]; then
  available_kb="$(df -Pk . | awk 'NR==2 {print $4}')"
  required_kb="$((NPE_REQUIRED_FREE_GB * 1024 * 1024))"
  if (( available_kb < required_kb )); then
    print_value "storage_check" "failed: need ${NPE_REQUIRED_FREE_GB} GB free"
    failures=$((failures + 1))
  else
    print_value "storage_check" "passed"
  fi
fi

if [[ "$failures" -gt 0 ]]; then
  print_value "result" "FAILED"
  exit 1
fi

print_value "result" "PASSED"
