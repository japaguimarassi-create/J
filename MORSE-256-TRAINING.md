# MORSE-256 Training Branch

This branch contains a reproducible benchmark and a resumable training harness for the experimental MORSE-256 model.

## Architecture
- Six recurrent layers, 256 hidden units each.
- Four output classes: dot, dash, separator, special.
- UTF-8 escape encoding through the special symbol.
- No persistent conversation state inside the model.
- Model checkpoints and the append-only learning archive are separate.

## Benchmark
The benchmark generates 20 task families with exactly 25 deterministic variants each (500 tasks total):
- Arithmetic and digit reasoning.
- String transformations and Morse encoding.
- Python, C++17, and Java 21 code completion.
- Debugging and complexity analysis.
- Algebra and number theory.
- Sorting and binary search.
- Graph traversal and data structures.
- SQL generation.
- Probability, matrices, combinatorics, and edge cases.

The benchmark includes easy, medium, hard, and extreme difficulty labels. This is a first training curriculum, not a measure of general intelligence. It must be expanded with independently authored held-out tasks, executable code tests, hidden cases, and contamination checks before claiming proficiency.

## Local run
```bash
python -m pip install -r requirements.txt
python -m unittest discover -s tests -v
python -m morse256.benchmark
python -m morse256.train --hours 0.25 --cpu
```

## GitHub Actions
- Manual run: Actions -> MORSE-256 Training -> Run workflow.
- Scheduled training is configured for daily 5.5-hour sessions.
- Each job is capped at 350 minutes.
- Checkpoints and optimizer state are cached for continuation and uploaded as run artifacts.
- The job evaluates a held-out 20% split and alternates clean/adversarial prompt variants.

GitHub-hosted runners are temporary. A workflow file on a non-default branch may need to be enabled from the repository's default branch before scheduled or manual dispatch is available. A running job cannot continue after its runner is shut down; repeated sessions resume from the most recent cached checkpoint. The current training workflow has not been verified as running yet.

## Evaluation requirements
1. Keep a held-out test set separate from training.
2. Run Python, C++17, and Java 21 completions in isolated test containers.
3. Score functional correctness, not textual similarity alone.
4. Add adversarial tests for ambiguous requirements, edge cases, malformed input, and misleading context.
5. Preserve checkpoints and benchmark versions with hashes.
6. Append signed learning records; never overwrite the permanent archive.
7. Track validation loss and per-family accuracy; stop or roll back when held-out performance degrades.
