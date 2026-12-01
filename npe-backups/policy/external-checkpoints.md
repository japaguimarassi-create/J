# NPE External Checkpoint Backups

Large model checkpoints must not be committed to ordinary Git. Use this directory to create a small manifest containing metadata and streaming SHA-256 hashes, while the actual weights remain in Oracle Object Storage or another approved object store.

## Create a manifest

```bash
python3 npe-backups/tools/checkpoint_manifest.py create \
  --checkpoint-dir ./checkpoint \
  --output ./backup-output/npe-conversation-g001.manifest.json \
  --backup-id npe-conversation-g001 \
  --storage-uri oci://NAMESPACE/BUCKET/npe/checkpoints \
  --variant conversation \
  --generation 1 \
  --base-model MODEL_ID_OR_PATH \
  --tokenizer TOKENIZER_ID_OR_PATH
```

Variants: conversation, programming, reasoning, unified.

The tool hashes every regular file in streaming blocks, rejects symlinks and suspicious credential files, and records file sizes, SHA-256 hashes and non-secret object keys. It does not upload weights. The manifest remains marked upload_status=pending.

## Verify before and after transfer

```bash
python3 npe-backups/tools/checkpoint_manifest.py verify \
  --manifest ./backup-output/npe-conversation-g001.manifest.json \
  --checkpoint-dir ./checkpoint
```

Upload the directory using an authenticated object-storage client configured outside Git. Then download/read back each object and compare its byte size and SHA-256 with the manifest. Do not delete the local checkpoint until remote read-back and model-load tests pass.

## Publish the manifest

Only the small JSON manifest and registry entry belong in the GitHub backup branch. Use a reviewed Git commit on npe/backup-vault. Never commit model weights, datasets, credentials, signed URLs or tokens.

The manifest generator is metadata-only; it does not create an Oracle bucket, upload objects, start a GPU or incur charges.
