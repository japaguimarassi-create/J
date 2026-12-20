# Validation status

## Automated source tests

The JUnit suite covers deterministic signed and unsigned 64-bit-by-64-bit products, low-word carry, signed and unsigned overflow, and integer division/remainder.

A separate local JDK 17-compatible harness compared 100,000 random signed and unsigned 64×64 products against BigInteger. Result: PASS.

## Must pass in CI before release

- Resolve ForgeGradle 6.x with Gradle 8.8 and JDK 17.
- Compile the full mod against Forge 1.20.1-47.2.0.
- Run the JUnit suite.
- Produce the mod JAR.
- Launch both client and dedicated server in a real Forge 1.20.1 environment.

## Not claimed as complete

No universal bytecode rewrite of all primitive-long values is implemented. The scanner is read-only. The runtime layer only widens explicitly bound fields for integrations that opt in. An arbitrary rewrite of every method named init would be unsafe because JVM descriptors, stack states, callers, serializers, and network data formats must also be transformed consistently.
