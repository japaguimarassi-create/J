# NPE Backup Storage and Retention Policy

## Tier 1 — GitHub branch

Use `npe/backup-vault` for:
- source snapshots;
- configuration files;
- small scripts;
- manifests and hashes;
- evaluation summaries;
- run metadata and provenance.

Do not use ordinary Git for model weights, datasets, caches or large generated archives.

GitHub documents a 100 MiB hard limit for an ordinary Git file, a 2 GiB push limit, and recommends repositories remain below 1 GB (below 5 GB strongly recommended). GitHub Free includes 10 GiB Git LFS storage and 10 GiB monthly LFS bandwidth, so LFS capacity must be monitored and is not unlimited.

References:
- https://docs.github.com/en/repositories/creating-and-managing-repositories/repository-limits
- https://docs.github.com/en/billing/concepts/product-billing/git-lfs
- https://docs.github.com/en/repositories/working-with-files/managing-large-files/about-large-files-on-github

## Tier 2 — Object storage

Use Oracle Object Storage for larger artifacts while remaining within the account's actual Always Free quota. The GitHub manifest stores:
- provider and bucket namespace (never credentials);
- object key or non-secret URI;
- byte size;
- SHA-256;
- model/base revision;
- tokenizer revision;
- variant and generation;
- training configuration hash;
- evaluation report reference.

Before accepting a backup, upload the artifact, read it back, calculate SHA-256 again, and compare the result. A successful upload response alone is not a verified backup.

Do not store a secret pre-authenticated URL in Git. Store the non-secret object key and retrieve short-lived authorization from the cloud secret manager at restore time.

## Tier 3 — Optional mirror

Cloudflare R2 can hold a second copy of selected manifests or small artifacts. It is optional and must not become a dependency for recovery.

## Backup cadence

- Before training: snapshot code, configuration, seed model identifiers, tokenizer revision and dataset manifests.
- During training: checkpoint at least every 10 minutes, and at every generation boundary.
- Before crossover: preserve every elite parent checkpoint.
- After each accepted mutation: preserve the accepted candidate and its parent reference.
- Before fusion: preserve all three champion checkpoints.
- After fusion: preserve the final model, router, tokenizer, fusion configuration and evaluation report.
- After restore: load the model and execute smoke tests before considering recovery complete.

## Retention

Keep:
- the original base model reference;
- all best-so-far checkpoints;
- the three final champion checkpoints;
- the final unified model;
- manifests and evaluation reports.

Temporary losing candidates may be removed only after their metrics and lineage are recorded and the best-so-far checkpoints have been independently verified.

## Security

Never back up credentials, private keys, access tokens, payment information, personal information or unlicensed datasets. Use least-privilege IAM credentials and short-lived authorization. Keep secrets outside Git and out of manifests.

## Restore acceptance

A backup is accepted only when:
1. the manifest parses;
2. byte size matches;
3. SHA-256 matches;
4. archive entries are safe regular files;
5. restoration completes without path traversal;
6. restored model/tokenizer can load;
7. a short inference and evaluation smoke test passes.

## Current limitations

The initial GitHub snapshot contains five text files from the NPE cloud infrastructure branch. It does not contain trained weights or datasets because those artifacts have not yet been created. No OCI bucket or GPU worker has been provisioned.


## Public repository warning

The current parent repository is public. Every branch and committed manifest is publicly readable. Only publish metadata that is safe for public release. Sensitive dataset descriptors, private model identifiers, non-public object keys, internal evaluation data and proprietary source code must use a private repository or access-controlled storage.
