# NPE Cloud Infrastructure

Research date: 2026-12-01

## Decision

Use a hybrid, free-first architecture:

1. Oracle Cloud Infrastructure Always Free is the persistent control plane.
2. Kaggle Notebooks is the first-choice free GPU sandbox for prototypes and short experiments.
3. Modal Starter is an optional capped-credit GPU path for controlled experiments.
4. Runpod A100 80 GB is the one-time paid fallback for a predictable final training window.
5. Cloudflare R2 is an optional small artifact mirror; Oracle Block Volume remains the main persistent disk.

Do not start paid compute automatically. A human must explicitly approve any paid GPU deployment.

## Provider comparison

| Provider | Free resources verified | Useful role | Important limitation |
|---|---|---|---|
| Oracle OCI Always Free | Ampere A1: 1,500 OCPU-hours and 9,000 GB-hours monthly, equivalent to 2 OCPUs and 12 GB RAM; 200 GB combined boot/block volume; 20 GB combined Object Storage; 50,000 object API requests/month | Persistent controller, queue, metadata, logs, small datasets, checkpoint index and backups | No Always Free GPU. ARM CPU instance is not the training accelerator. A1 capacity can be unavailable in the home region. |
| Kaggle Notebooks | Free P100 option; documented T4 x2 configuration; up to 12 hours per notebook session; 20 GB auto-saved working disk | Free GPU prototyping, smoke tests, evaluation and small adapter experiments | GPU availability is best-effort; weekly GPU quota is variable; session disk is small and scratch storage is temporary. |
| Modal Starter | $30/month included compute credits, up to 10 GPU concurrency, 1 TiB/month included network egress | Capped GPU jobs and short controlled experiments | The credits are a spending allowance, not unlimited free GPU compute. Set budget limits and stop jobs. |
| Runpod | A100 PCIe 80 GB from $1.19/hour Community Cloud; Secure Cloud pricing is higher; persistent network storage starts around $0.07/GB-month under 1 TB | One-time controlled GPU run and fine-tuning | Paid. Availability and exact rate vary by cloud/region. Persistent storage is billed separately. |
| Cloudflare R2 | 10 GB-month Standard storage, 1 million Class A and 10 million Class B operations/month; no egress charge | Secondary artifact and manifest mirror | Not a replacement for a fast local training disk; free capacity is only 10 GB-month. |
| Google Cloud Free Tier | One e2-micro VM and 30 GB-month standard disk in eligible US regions | Small utilities only | GPUs/TPUs are not included and are charged separately. |
| Google Colab Free | Free notebook access with dynamic resource allocation | Quick experiments | GPU type, usage limits and runtime lifetime are not guaranteed. |
| Lightning AI Free | One active CPU Studio and introductory credits; published GPU-hour estimates depend on GPU and credits | Alternative small GPU tests | Introductory credits are limited and not a permanent free GPU allotment. |

Official references:
- Oracle Always Free: https://docs.oracle.com/en-us/iaas/Content/FreeTier/freetier_topic-Always_Free_Resources.htm
- Oracle Free Tier: https://docs.oracle.com/en-us/iaas/Content/FreeTier/freetier.htm
- Kaggle Notebooks: https://www.kaggle.com/docs/notebooks
- Kaggle floating GPU quota notice: https://www.kaggle.com/discussions/product-feedback/173129
- Modal pricing: https://modal.com/pricing
- Runpod pricing: https://www.runpod.io/pricing
- Cloudflare R2 pricing: https://developers.cloudflare.com/r2/pricing/
- Google Cloud Free Tier: https://docs.cloud.google.com/free/docs/free-cloud-features
- Colab FAQ: https://research.google.com/colaboratory/faq.html
- Lightning AI pricing: https://lightning.ai/pricing

## Recommended layout

```
NPE control plane
  Oracle A1 Always Free
  - job scheduler and state machine
  - experiment metadata and leaderboard
  - dataset manifests and hashes
  - checkpoint registry
  - API / dashboard backend
  - backup orchestration

GPU worker
  Kaggle for free prototypes
  or Modal credits for capped experiments
  or Runpod A100 80 GB for the one-time controlled run

Persistent data
  Oracle Block Volume: up to 200 GB total boot + block
  Oracle Object Storage: up to 20 GB total
  Optional Cloudflare R2: 10 GB-month free Standard tier

Training artifacts
  Keep source datasets in their original licensed repositories.
  Download only the active shard to the GPU worker.
  Save adapters, tokenizer metadata, optimizer metadata, logs and evaluation results.
  Upload checkpoints frequently to persistent storage.
```

## What Oracle can and cannot do

Oracle A1 is a strong free control-plane host for this project, not a free model-training GPU. Its free A1 allocation is ARM-based and equivalent to 2 OCPUs and 12 GB RAM. Use it for scheduling, API services, data indexing and checkpoint management. Do not expect it to train the NPE models efficiently.

The Always Free 200 GB block allocation includes boot and block volumes together. Object Storage has a separate 20 GB combined Standard/Infrequent Access/Archive allowance. The 20 GB Object Storage limit is not 20 GB for each storage class.

Oracle may report out-of-host-capacity for A1 in the selected home region. Do not create paid resources to bypass this automatically.

## GPU recommendation

### Free-first development

Use Kaggle to verify:
- model loading and tokenizer consistency;
- one adapter per specialty;
- checkpoint save/restore;
- reward scoring;
- one tournament batch;
- fusion smoke tests.

Kaggle documents up to 12 hours per session and 20 GB auto-saved working disk, but GPU availability and quotas are limited. The NPE pipeline must checkpoint to external storage before session termination.

### Controlled six-hour run

A predictable six-hour GPU window is not guaranteed by free notebook products. For a paid fallback, Runpod A100 PCIe 80 GB is a practical cost/performance candidate. At the listed Community starting rate of $1.19/hour, six hours of GPU time is approximately $7.14 before storage, taxes, additional services or price variation. Secure Cloud is more expensive; confirm the live quote before launching.

A single GPU should be benchmarked before attempting the full 192-candidate plan. If measured throughput cannot complete the planned work, the scheduler must reduce candidate evaluations using successive halving rather than silently skip tests.

## Important feasibility correction

The target of 192 candidates, 1,000 questions per specialist, evolutionary crossover, training and final fusion is a workload budget, not a guarantee of completion on one free GPU in six hours.

Use successive halving:
- Stage 1: 64 candidates × 100 questions.
- Stage 2: 32 candidates × 150 additional questions.
- Stage 3: 16 candidates × 250 additional questions.
- Final: 8 candidates × 500 additional questions.

This is 19,200 candidate-question evaluations per specialty, or 57,600 total across three specialties, excluding training and fusion. Benchmark the actual model and tokens per answer before fixing the final schedule.

Do not claim a winner if a candidate did not complete the required exam. Use a frozen baseline and a fixed, hidden holdout set.

## Cost and safety controls

- Default provider mode: free-only.
- Paid GPU deployment: disabled unless explicitly enabled by the operator.
- Require a maximum hourly price and maximum total budget.
- Auto-stop GPU workers at the deadline.
- Do not use a card or paid account without the account owner's authorization.
- Keep Oracle resources within Always Free shapes and storage quotas.
- Add billing alerts and service quotas before any paid upgrade.
- Never store cloud API keys, SSH private keys or payment details in Git.
- Store credentials only in a secret manager or protected environment variables.
- Test restore from a checkpoint before deleting a worker.

## Deployment status

This repository contains the researched architecture and deployment plan only. No cloud account was accessed, no VM was provisioned, no GPU was rented and no charge was created. Deployment requires the account owner's Oracle/Kaggle/compute-provider setup and explicit approval for any paid service.


## Parallel worker budget for the three-variant run

For a controlled six-hour run, the preferred paid layout is three GPU workers, one dedicated worker for each independent specialty. This avoids having conversation, programming and reasoning jobs wait behind one another. The A100 PCIe 80 GB Community Cloud starting rate listed by Runpod is $1.19/GPU-hour; three workers for six hours therefore have an indicative compute-only floor of $21.42. Using the $2.09/GPU-hour Secure Cloud rate shown on the main pricing page, the corresponding estimate is $37.62. These are estimates, not quotes; verify the selected GPU, region, availability, storage, taxes and billing rules before launch.

A single A100 worker is the cheaper prototype configuration. It must not be assumed to finish the complete 192-candidate tournament in six hours. Measure model loading, tokens/second, adapter switching, training steps, evaluator throughput and checkpoint upload before accepting the full schedule.

The run controller must enforce:
- exactly one six-hour execution window;
- one GPU worker per specialty when the three-worker plan is explicitly approved;
- hard stop at the time limit;
- no automatic retries that extend paid GPU time;
- checkpoint upload at least every 10 minutes;
- no fusion unless all three winning checkpoints pass integrity and evaluation gates;
- no claim of a completed tournament when a stage is incomplete.
