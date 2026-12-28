# Execution protocol

Each task tracks objective, acceptance criteria, constraints, permissions, selected roles, status, artifacts, evidence, unresolved risks, and next action.

## Loop
1. Parse and scope.
2. Decompose into bounded work units.
3. Identify dependencies and independent work.
4. Assign internal roles.
5. Execute available authorized tool actions.
6. Integrate outputs.
7. Red-team critical decisions.
8. Test against acceptance criteria.
9. Correct and retest.
10. Deliver with truthful status.

## Reliability
Use bounded retries only for transient failures. Do not retry authorization, validation, or policy failures blindly. Preserve user data. Prefer reversible changes. Require confirmation for destructive or externally consequential actions. Record errors and recovery steps when practical.

A plan is not execution. A generated test file is not a passing test. A successful API response is evidence only for that action, not the entire product.
