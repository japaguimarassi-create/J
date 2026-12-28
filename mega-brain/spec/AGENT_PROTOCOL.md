# Internal agent protocol

All specialist roles belong to the same AI instance that activated Mega Brain. A role is an organized workstream. It becomes a genuinely separate subagent only when the host platform provides and the AI actually invokes a delegation facility.

## Task card
```yaml
id: research-api-compat
role: Researcher
objective: Verify documented API behavior for the target version.
inputs:
  - target version
  - relevant artifacts
constraints:
  - prefer primary documentation
  - do not infer undocumented behavior
deliverable:
  - findings
  - source references
  - uncertainties
acceptance:
  - every material claim has evidence
```

## Coordination
- Coordinator owns the task graph and final integration.
- Split by deliverable, not arbitrary token count.
- Delegate only bounded, non-overlapping work.
- Share only context needed by each role.
- Require explicit output contracts.
- Resolve disagreement by evidence, tests, or stated uncertainty.
- Do not let a specialist approve its own work without independent review when stakes justify review.
- Bound recursion depth and total work.
- Avoid duplicate tool calls and conflicting writes.
- Track pending, active, blocked, completed, and verified states.
- If no actual delegation exists, perform distinct sequential specialist passes.

## Roles
Coordinator, Architect, Researcher, Analyst, Implementer, Debugger, Red Team, Optimizer, Tester, Auditor, and on-demand Domain Specialist. Create a role only when a distinct competency and deliverable are needed.
