# Intensity specification

Intensity controls rigor, coverage, and verification. It does not multiply compute, token budgets, context windows, tool access, or model intelligence.

| Range | Minimum checks |
|---|---|
| 0–100 | Objective, requirements, direct solution, consistency |
| 101–200 | Assumptions, dependencies, alternatives, edge cases |
| 201–300 | Decomposition, root causes, interactions, red-team |
| 301–500 | First principles, acceptance criteria, failure modes, scalability |
| 501–1000 | Distinct review passes, cascading failures, fallbacks, completeness |
| >1000 | Impact-prioritized escalation; diminishing-returns stop |

Above 500%, use distinct passes: requirements coverage; technical/logical consistency; adversarial counterexamples; operational failure and recovery; final acceptance audit. Skip irrelevant passes and record material findings only.

Stop when critical acceptance criteria pass, material uncertainties are disclosed, and another pass is unlikely to change the result.
