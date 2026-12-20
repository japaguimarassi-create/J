# Long² integration guide

Integrations are opt-in. A scanner finding means a candidate was detected; it does not prove that the field or arithmetic can be widened safely.

## Adapt an existing instance field

```java
@Long2Compatible
public final class EnergyState {
    @Long2Field
    private long energy;

    public Long128 energy128() {
        return Long2Runtime.bindAnnotated(this, "energy").get();
    }

    public void setEnergy128(Long128 value) {
        Long2Runtime.bindAnnotated(this, "energy").set(value);
    }
}
```

The full value is stored in a weak identity sidecar. The legacy field mirrors the low 64-bit word. Existing code that continues to perform primitive-long arithmetic still has 64-bit semantics; it must route relevant calculations through `Long2Runtime.add/subtract/multiply/divide/remainder`.

## Register a typed adapter

Implement `Long2Adapter<T>` for a class whose lifecycle and field semantics are known. Register it from the integration mod's setup callback with `CompatibilityRegistry.register(adapter)`. Runtime access is by the adapter's stable identifier.

## Save/load

Use `Long2Nbt.write(tag, "energy", value)` and `Long2Nbt.read(tag, "energy", fallback)` in the owning mod's normal persistence hooks. Both words are stored separately.

## Numeric mode

- SIGNED uses the range `-2^127` through `2^127-1`.
- UNSIGNED uses the range `0` through `2^128-1`.

Checked arithmetic rejects overflow instead of silently wrapping.
