# NPE External Checkpoint and OCI Storage Procedure

## Scope

This procedure protects NPE conversation, programming, reasoning and unified checkpoints. GitHub stores only source, non-sensitive metadata, schemas, reports and manifests. Model weights and large adapters belong in an access-controlled object-storage bucket.

## Local inventory and manifest

Run \`checkpoint_manifest.py create\` for each immutable candidate/generation checkpoint. The manifest includes:
- variant, generation and agent identifier;
- parent IDs and mutation identifier;
- base model and tokenizer revisions;
- training run and optional configuration/evaluation hashes;
- each file's relative path, byte size, SHA-256 and object URI.

The scanner streams large files, rejects symbolic links, suspicious credential paths and detected secret patterns. The verifier requires an exact file inventory: missing files, extra files, altered bytes and changed sizes all fail.

## OCI transfer

Install \`requirements-oci.txt\`. Use a private bucket and the least-privilege identity that can read/write objects in that bucket.

Supported authentication:
- local SDK config at \`~/.oci/config\`;
- OCI instance principal on a properly authorized OCI compute instance.

The \`oci_checkpoint_storage.py upload\` command:
1. validates the manifest and exact local file inventory;
2. uploads each object with OCI's UploadManager;
3. uses create-only conditional writes so an existing object is never overwritten;
4. streams every object back from OCI;
5. checks the downloaded byte count and SHA-256;
6. marks the local manifest remote-verified only when every object passes.

If a retry encounters an existing object, it verifies the existing bytes. A mismatching object is never silently replaced.

## Restore

Use \`oci_checkpoint_storage.py download\` to restore to a separate directory. The tool writes to a temporary file, checks byte size and SHA-256, then atomically installs the verified file. Existing files are not overwritten by default.

After object restoration, load the model and tokenizer and run inference/evaluation smoke tests before deleting the source copy.

## GitHub registration

Publish only the small manifest with \`publish_checkpoint_manifest.py\`. Registry status is derived from the manifest:
- \`manifest_only_upload_pending\`: remote read-back has not been proven;
- \`remote_verified\`: all manifest objects passed remote read-back.

Do not treat the former as a backup that is safe to restore.

## Security and retention

- Keep the object bucket private.
- Never place OCI config files, private keys, access tokens, pre-authenticated URLs or secret-bearing query strings in GitHub.
- Do not publish private dataset identities or confidential metadata in this public repository.
- Keep elite parents, accepted mutations, three champions and the final unified checkpoint.
- Preserve the base model/tokenizer references, training configuration, evaluator version, scores, lineage and final report.
- Do not delete a source checkpoint until remote read-back, restore and model-load checks succeed.

## Operational boundary

The code is implemented and unit-tested with a simulated object store. No real Oracle bucket, OCI identity, checkpoint upload or cloud resource has been created in this project yet. Live transfer requires the operator's OCI configuration and an existing private bucket.
