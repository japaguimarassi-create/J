package br.com.japa.dbzur.core.progression;

import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ICapabilitySerializable;
import net.minecraftforge.common.util.LazyOptional;

public final class ProgressionProvider implements ICapabilitySerializable<CompoundTag> {
    private final CharacterProgression backend = new CharacterProgression();
    private final LazyOptional<ICharacterProgression> holder = LazyOptional.of(() -> backend);

    @Override
    public <T> LazyOptional<T> getCapability(Capability<T> capability, Direction side) {
        return capability == ProgressionCapability.PLAYER
            ? holder.cast()
            : LazyOptional.empty();
    }

    @Override
    public CompoundTag serializeNBT() {
        return backend.serializeNBT();
    }

    @Override
    public void deserializeNBT(CompoundTag nbt) {
        backend.deserializeNBT(nbt);
    }

    public void invalidate() {
        holder.invalidate();
    }
}
