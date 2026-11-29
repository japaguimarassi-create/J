package br.com.japa.dbzur.core.progression;

import net.minecraft.nbt.CompoundTag;
import net.minecraftforge.common.util.INBTSerializable;

public interface ICharacterProgression extends INBTSerializable<CompoundTag> {
    long getValue(LongStat stat);

    long setValue(LongStat stat, long value);

    long addValue(LongStat stat, long delta);

    void copyFrom(ICharacterProgression source);
}
