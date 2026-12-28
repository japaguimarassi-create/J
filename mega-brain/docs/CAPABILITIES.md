# Capabilities and limitations

## Provided
- Activation and intensity protocol.
- Specialist-role task cards and coordination rules.
- Evidence-aware research, adversarial review, and honest verification requirements.
- Platform instruction adapters.
- Deterministic package conformance checks and CI.

## Not provided by Markdown alone
- Increased model weights, compute, token budget, context length, or accuracy.
- Tools, permissions, network, browser, shell, or file access not exposed by the host.
- Independent model instances or guaranteed native subagents.
- Guaranteed instruction compliance or cross-chat state.
- Automatic installation into every AI platform.
- Objective measurement of hidden reasoning quality.

## Agent semantics
"Agent" means a specialist role performed by the activated AI. A genuine subagent exists only when a platform-specific delegation tool is available and actually invoked. Report which mode was used.

## Validation scope
Python tests validate deterministic package logic and structure. They do not prove that any model always obeys the Skill. Behavioral evaluation requires running test prompts on each target platform and reviewing actual outputs.
