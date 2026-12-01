# NPE Backup Vault

This branch is the versioned backup catalog for the NPE project.

Branch: `npe/backup-vault`

Repository: `japaguimarassi-create/J`

## What is backed up here

GitHub stores small, reviewable project assets:
- source code and scripts;
- provider and training configuration;
- schemas;
- experiment definitions;
- checkpoint manifests;
- hashes, provenance and restore instructions.

The initial snapshot is the NPE cloud infrastructure plan and its operational scripts, copied from `npe/cloud-platform-research-2026`.

## What must not be stored as ordinary Git files

Do not commit:
- full model weights;
- large LoRA/adapter checkpoints;
- datasets or downloaded corpora;
- training caches;
- optimizer state dumps;
- private keys, tokens, credentials or personal data.

GitHub blocks ordinary Git objects above 100 MiB and recommends keeping repositories small (ideally below 1 GB). Git LFS on GitHub Free includes 10 GiB storage and 10 GiB monthly bandwidth; exceeding the included quota can prevent new LFS uploads or downloads. Check current limits before using LFS. References:
- https://docs.github.com/en/repositories/creating-and-managing-repositories/repository-limits
- https://docs.github.com/en/billing/concepts/product-billing/git-lfs

Large artifacts should be stored in persistent object storage (for this project, Oracle Object Storage is the first free-tier candidate, within its current quota). GitHub keeps the manifest, hash, size, source commit and object URI. A manifest is an index, not a copy of the artifact.

## Backup layout

```
npe-backups/
  README.md
  registry/
    index.json
    manifest.schema.json
  snapshots/
    infra-2026-12-01/
      manifest.json
      files/
        README.md
        .gitignore
        config/providers.yaml
        scripts/preflight.sh
        scripts/package-checkpoint.sh
  tools/
    npe_backup.py
  policy/
    storage-and-retention.md
```

## Snapshot verification

Each GitHub text snapshot records the source Git blob SHA-1. GitHub's blob SHA-1 is computed over the Git object header plus file bytes. The verification tool recalculates it locally and compares it with the manifest.

For portable archive backups, the tool creates a TAR.GZ bundle and SHA-256 manifest. It refuses symlinks, path traversal, suspicious credential files, and files larger than the configured safe limits. Restore is performed only after verification.

## Recovery procedure

1. Clone this repository and check out `npe/backup-vault`.
2. Read `registry/index.json`.
3. Verify a GitHub snapshot using the manifest and `npe_backup.py verify-git`.
4. For an archive, run `npe_backup.py verify` before `npe_backup.py restore`.
5. For model weights or datasets, retrieve the external object using its manifest URI and verify SHA-256 before loading it.
6. Keep the original checkpoint until the restored copy has passed load and inference tests.

## Current status

The initial source snapshot has been copied into this branch. No model weights, datasets or trained checkpoints currently exist in this backup vault. No cloud object store has been provisioned or uploaded to. The backup scripts are a local utility; they do not create cloud resources or spend money.

## Commands

Verify the initial GitHub snapshot after cloning the branch:

```bash
python3 npe-backups/tools/npe_backup.py verify-git \
  --manifest npe-backups/snapshots/infra-2026-12-01/manifest.json \
  --repo-root .
```

Create a small source-only archive from a project directory:

```bash
python3 npe-backups/tools/npe_backup.py pack \
  --source ./project \
  --output ./backup-output \
  --backup-id project-source-001
```

Verify it before restoring:

```bash
python3 npe-backups/tools/npe_backup.py verify \
  --manifest ./backup-output/project-source-001.manifest.json

python3 npe-backups/tools/npe_backup.py restore \
  --manifest ./backup-output/project-source-001.manifest.json \
  --destination ./restored-project
```

The pack command only includes approved text/source files, omits sensitive paths and non-text or large artifacts, limits each file to 5 MiB and each bundle to 25 MiB, and reports omissions. It is not a model-weight backup tool.


## Automated snapshots

The workflow `.github/workflows/npe-backup-vault.yml` is installed on the repository default branch.

- Runs automatically once per day at 05:17 UTC.
- Can also be started manually from GitHub Actions using **NPE Backup Vault**.
- Manual runs accept a source branch, tag or commit; the default is `npe/cloud-platform-research-2026`.
- Copies only the allowlisted NPE source/configuration paths.
- Excludes credentials, private keys, datasets, caches, database files, model weights and archives.
- Generates a per-file SHA-256 checksum and Git blob SHA-1.
- Verifies the checksum manifest before committing to `npe/backup-vault`.

The workflow uses the repository-provided `GITHUB_TOKEN` with contents-write permission. It does not need Oracle credentials and does not start GPU workers.

The workflow has been committed, but its first scheduled or manually triggered run has not yet been observed. Do not treat automation as verified until the first run reports success and a new timestamped snapshot appears in this branch.

Publish a verified bundle smaller than 1 MiB to this GitHub backup branch. The first command only checks the bundle and remote branch; it does not push:

```bash
python3 npe-backups/tools/publish_small_backup.py \
  --repo-root . \
  --bundle-dir ./backup-output \
  --backup-id project-source-001
```

Only publish after reviewing the dry-run output:

```bash
python3 npe-backups/tools/publish_small_backup.py \
  --repo-root . \
  --bundle-dir ./backup-output \
  --backup-id project-source-001 \
  --publish
```

The publisher uses the local Git credential helper or SSH agent, clones the dedicated backup branch into a temporary directory, checks the archive and sidecar, adds the manifest/archive to the registry, verifies the copied bundle, commits, and pushes. It refuses duplicate IDs, embedded credentials in the remote URL, archives above 5 MiB, and non-verified manifests. It does not modify the current working tree.


## External checkpoint backup utility

Large NPE checkpoints are now recorded with a separate manifest generator:

- Tool: npe-backups/tools/checkpoint_manifest.py
- Publisher: npe-backups/tools/publish_checkpoint_manifest.py
- Schema: npe-backups/registry/checkpoint-manifest.schema.json
- Guide: npe-backups/policy/external-checkpoints.md

Create and verify checkpoint metadata with streaming SHA-256. The manifest records variant, generation, base model, tokenizer, artifact sizes and non-secret object URIs. It intentionally does not upload weights or claim a remote backup exists.

The publisher defaults to dry-run. A real publish stores only the manifest and registry entry in npe/backup-vault, using the local Git credential helper or SSH agent. Upload the actual checkpoint to object storage and verify remote read-back separately before relying on the backup.


## Repository visibility

The parent GitHub repository is public, so every file committed to this branch is publicly readable. Store only non-sensitive source snapshots and metadata approved for public release. Never publish private datasets, personal information, private source code, signed URLs, credentials, or checkpoint metadata that reveals confidential project details. Keep actual model weights in a private object-storage bucket; use a private GitHub repository for manifests that should not be public.


## OCI Object Storage: real checkpoint transfer

Install the optional Oracle SDK:

~~~bash
python3 -m pip install -r npe-backups/requirements-oci.txt
~~~

The object prefix format is \`oci://NAMESPACE/BUCKET/PREFIX\`. The bucket must be private and the OCI identity must have least-privilege object read/write access. Authentication can use \`~/.oci/config\` or an OCI instance principal.

Create a manifest and record the evolutionary lineage:

~~~bash
python3 npe-backups/tools/checkpoint_manifest.py create \
  --checkpoint-dir ./checkpoint \
  --output ./backup-output/P-G003-X07.manifest.json \
  --backup-id npe-programming-g003-x07 \
  --storage-uri oci://NAMESPACE/BUCKET/npe/checkpoints \
  --variant programming \
  --generation 3 \
  --agent-id P-G003-X07 \
  --parent-ids P-G002-X02,P-G002-X05 \
  --mutation-id mutate-001 \
  --base-model MODEL_ID_OR_PATH \
  --tokenizer TOKENIZER_ID_OR_PATH \
  --run-id npe-run-once
~~~

Verify local files before transfer:

~~~bash
python3 npe-backups/tools/checkpoint_manifest.py verify \
  --manifest ./backup-output/P-G003-X07.manifest.json \
  --checkpoint-dir ./checkpoint
~~~

Upload with remote read-back verification:

~~~bash
python3 npe-backups/tools/oci_checkpoint_storage.py upload \
  --manifest ./backup-output/P-G003-X07.manifest.json \
  --checkpoint-dir ./checkpoint
~~~

The uploader uses multipart transfer for large objects, refuses to overwrite existing object keys, streams every object back and checks the SHA-256 and byte size. The local manifest is marked verified only after all objects pass read-back. Instance principals are supported with \`--auth-mode instance-principal\`.

Verify later:

~~~bash
python3 npe-backups/tools/oci_checkpoint_storage.py verify-remote \
  --manifest ./backup-output/P-G003-X07.manifest.json
~~~

Restore to a new directory:

~~~bash
python3 npe-backups/tools/oci_checkpoint_storage.py download \
  --manifest ./backup-output/P-G003-X07.manifest.json \
  --destination ./restored-checkpoint
~~~

A restored object is written to a temporary file and replaces its destination only after the hash passes. Existing files are not overwritten unless \`--overwrite\` is explicitly supplied.

Publish the small manifest and registry entry only after remote verification:

~~~bash
python3 npe-backups/tools/publish_checkpoint_manifest.py \
  --repo-root . \
  --manifest ./backup-output/P-G003-X07.manifest.json \
  --checkpoint-dir ./checkpoint \
  --publish
~~~

The publisher stores no model weights in GitHub. The registry marks the object as remote-verified only when the manifest itself records a successful remote read-back.

## Tournament scoring and evolutionary lineage

The six-hour NPE protocol is recorded in \`npe-backups/registry/evolution-config.json\`. It defines three isolated variants, 64 agents each, one final fusion and a single six-hour deadline.

The scoreboard accepts one JSON object per response in JSONL format. Each record contains \`variant\`, \`generation\`, \`agent_id\`, \`question_id\`, and either \`rating\` or at least three independent \`ratings\`. Optional \`objective_pass\` and \`difficulty\` fields preserve executable evidence and exam level.

Score an exam stage:

~~~bash
python3 npe-backups/tools/evolution_scoreboard.py score \
  --input ./results/exam-stage.jsonl \
  --output ./results/ranking.json \
  --expected-candidates 64
~~~

Select the survivors for the next successive-halving stage:

~~~bash
python3 npe-backups/tools/evolution_scoreboard.py select \
  --ranking ./results/ranking.json \
  --survivors 32 \
  --output ./results/selected.json
~~~

After exactly eight finalists per variant have completed all 1,000 questions, create a deterministic lineage plan for the next generation:

~~~bash
python3 npe-backups/tools/evolution_scoreboard.py plan-next \
  --ranking ./results/final-eight-ranking.json \
  --seed 20261201 \
  --output ./results/generation-next.json
~~~

The plan contains 8 elite carryovers, 32 crossover descendants, 16 mutation descendants and 8 fresh adapters per variant. It records parent IDs and mutation strengths; it does not itself alter tensors or run training. Actual weight crossover, mutation, SFT/DPO/RLVR training and model evaluation remain the responsibility of the training runner.

The scoreboard enforces balanced question sets, rejects duplicate candidate/question entries, uses the median when three or more judge scores are supplied, and applies the official \`+0.001/-0.001\` rule at the threshold of 7. Breeding is refused until each selected variant has exactly eight finalists with 1,000 answers each.
