# MORSE-256 Training Branch

This branch adds a reproducible benchmark and training harness.

## Architecture
- Six recurrent layers, 256 hidden units each.
- Four output classes: dot, dash, separator, special.
- UTF-8 escape encoding through the special symbol.
- No persistent conversation state inside the model.
- Checkpoints are separate from the append-only learning archive.

## Benchmark
Eight task families with exactly 25 variants each (200 examples): arithmetic, digit reasoning, string transformations, Morse encoding, Python completion, C++ completion, Java completion, and debugging.

This is a smoke-test benchmark, not a measure of general intelligence. It must be expanded with independently authored held-out tasks, executable code tests, hidden cases, and contamination checks before making proficiency claims.

## Local run
```bash
python -m pip install -r requirements.txt
python -m unittest discover -s tests -v
python -m morse256.benchmark
python -m morse256.train --hours 0.25 --cpu
```

## GitHub Actions
- Manual run: Actions -> MORSE-256 Training -> Run workflow.
- Scheduled run: every Monday at 03:17 UTC.
- Each job is capped at 350 minutes and uploads checkpoint/metrics as an artifact.

GitHub-hosted runners are temporary. Training does not run continuously between jobs. Artifacts must be downloaded or selected for later continuation. No workflow can guarantee perfect performance.

## Evaluation requirements
1. Keep a held-out test set separate from training.
2. Run Python, C++17, and Java 21 completions in isolated test containers.
3. Score functional correctness, not textual similarity alone.
4. Add adversarial tests for ambiguous requirements, edge cases, malformed input, and misleading context.
5. Preserve checkpoints and benchmark versions with hashes.
6. Append signed learning records; never overwrite the permanent archive.
