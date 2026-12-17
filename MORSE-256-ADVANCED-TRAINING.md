# MORSE-256 — Advanced 5000 × 25 variants × 250 rounds Curriculum

This second curriculum is chained to the first MORSE-256 training workflow. It starts only when the workflow named MORSE-256 Training completes successfully on morse-256-training.

## Workload definition

- 5,000 question slots are generated for each curriculum pass.
- Each question slot has 25 independently seeded problem variants.
- One variant is selected for every question in each round; all 25 variants are used exactly 10 times over the 250 rounds, in a shuffled order per question.
- The order of the 5,000 selected questions is randomized on every pass.
- 250 distinct training rounds cover 1,250,000 question presentations: 5,000 × 250. The number of rounds is independent of the 25 variants per question.
- A fixed seed makes a run reproducible; the seed is retained across continuation sessions.
- The generated manifest records question ID, domain, and variant for every presentation.

The variants alter problem data and sometimes the concrete task, not only superficial wording. The curriculum uses domain-specific generators and answer keys.

## Subject coverage

The bank spans mathematics, number theory, algebra, calculus, linear algebra, probability, statistics, geometry, optimization, physics, mechanics, energy, thermodynamics, electrical engineering, fluid mechanics, materials science, signal processing, control systems, quantum mechanics, chemistry, molecular biology, genetics, epidemiology, graph theory, dynamic programming, string algorithms, databases, Python, C++17, Java 21, debugging, computer networks, operating systems, compiler construction, information theory, formal logic, economics, finance, project management, computer architecture, geophysics, astronomy, music, digital art, distributed systems, classical cryptography, machine-learning metrics, robotics, historical source analysis, formal legal reasoning, linguistics, literary constraints, ecology, agriculture, psychology, education research, defensive cybersecurity, communication systems, manufacturing, geography, ethics, and data structures.

The current bank covers 64 named subject areas through 61 domain-specific generators; closely related subjects may share a generator while receiving separately labeled questions. This is a broad multidisciplinary curriculum, not a literal enumeration of every possible field of human knowledge.

## Training and recovery

The advanced trainer initializes from the successful stage-one checkpoint. It fine-tunes the same six-layer, 256-hidden-unit MORSE-256 network using the 5,000-question randomized curriculum.

GitHub-hosted runners are temporary and have a finite job duration. Each session is capped below the Actions job limit. If all 250 rounds are not complete, the workflow uploads the checkpoint, metrics, status, and manifest, then dispatches another session that restores the preceding artifact. Training continues from the saved epoch and question cursor rather than restarting.

## Validation

The workflow runs the existing core tests and advanced generator tests before training. It checks that:
- Every topic maps to a generator.
- Every generator produces a non-empty prompt and answer.
- Each pass has exactly 5,000 distinct question IDs.
- Topic distribution is balanced.
- Fixed seeds reproduce the same randomized pass.
- Every question cycles through all 25 distinct variant indices, each selected exactly 10 times across the 250 rounds.

Training metrics include teacher-forced validation loss and token accuracy on a separately seeded validation set. These are useful diagnostics, not proof of independent reasoning or mastery. A future proficiency claim would still require held-out questions, executable test harnesses for code tasks, and evaluation without access to answer keys.

## Run links

- First-stage workflow: https://github.com/japaguimarassi-create/J/actions/workflows/morse256-training.yml
- Second-stage workflow: https://github.com/japaguimarassi-create/J/actions/workflows/morse256-stage2.yml
- Training branch: https://github.com/japaguimarassi-create/J/tree/morse-256-training
