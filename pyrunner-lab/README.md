# PyRunner Lab

GitHub Actions execution backend for the PyRunner Lab project.

## Execution model

- Interactive, short Python snippets run in the browser through Pyodide.
- Longer Python jobs can be launched manually with the **PyRunner Lab - Python Job** workflow.
- Jobs run on temporary GitHub-hosted Ubuntu runners and end after completion.
- Execution output is uploaded as a short-lived artifact (3 days).

## Launch a job

1. Open **Actions**.
2. Select **PyRunner Lab - Python Job**.
3. Choose **Run workflow**.
4. Paste Python source code, optionally add pip packages (one per line), and select Python.
5. Open the completed run and download its output artifact.

## Limits and security

- This workflow is manually dispatched; it is not yet wired to the website.
- The job timeout is 15 minutes.
- The workflow grants only `contents: read` and does not expose repository secrets.
- The runner is temporary, not a persistent server.
- Do not submit credentials, personal data, or code that requires privileged access.
- Public repository visibility does not make workflow dispatch available to anonymous visitors; dispatch requires repository write access.
- GitHub Actions usage and included minutes depend on repository and account billing settings. No paid resources are provisioned by this workflow.
