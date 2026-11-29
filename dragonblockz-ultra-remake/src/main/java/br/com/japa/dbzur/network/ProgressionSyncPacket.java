package br.com.japa.dbzur.network;

import br.com.japa.dbzur.core.progression.ICharacterProgression;
import br.com.japa.dbzur.core.progression.LongStat;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

import java.util.UUID;
import java.util.function.Supplier;

public final class ProgressionSyncPacket {
    private final UUID playerId;
    private final long[] values;
    private final String raceId;
    private final String classId;
    private final String activeFormId;

    public ProgressionSyncPacket(UUID playerId, ICharacterProgression progression) {
        this.playerId = playerId;
        this.values = new long[LongStat.values().length];
        for (LongStat stat : LongStat.values()) {
            values[stat.ordinal()] = progression.getValue(stat);
        }
        this.raceId = progression.getRaceId();
        this.classId = progression.getClassId();
        this.activeFormId = progression.getActiveFormId();
    }

    private ProgressionSyncPacket(UUID playerId, long[] values, String raceId, String classId, String activeFormId) {
        this.playerId = playerId;
        this.values = values;
        this.raceId = raceId;
        this.classId = classId;
        this.activeFormId = activeFormId;
    }

    public void encode(FriendlyByteBuf buffer) {
        buffer.writeUUID(playerId);
        buffer.writeVarInt(values.length);
        for (long value : values) {
            buffer.writeLong(value);
        }
        buffer.writeUtf(raceId, 128);
        buffer.writeUtf(classId, 128);
        buffer.writeUtf(activeFormId, 128);
    }

    public static ProgressionSyncPacket decode(FriendlyByteBuf buffer) {
        UUID playerId = buffer.readUUID();
        int count = buffer.readVarInt();
        if (count != LongStat.values().length) {
            throw new IllegalArgumentException("progression packet stat count mismatch");
        }
        long[] values = new long[count];
        for (int index = 0; index < count; index++) {
            values[index] = buffer.readLong();
        }
        return new ProgressionSyncPacket(
            playerId,
            values,
            buffer.readUtf(128),
            buffer.readUtf(128),
            buffer.readUtf(128)
        );
    }

    public UUID playerId() {
        return playerId;
    }

    public long value(LongStat stat) {
        return values[stat.ordinal()];
    }

    public String raceId() {
        return raceId;
    }

    public String classId() {
        return classId;
    }

    public String activeFormId() {
        return activeFormId;
    }

    public static void handle(ProgressionSyncPacket message, Supplier<NetworkEvent.Context> contextSupplier) {
        NetworkEvent.Context context = contextSupplier.get();
        context.enqueueWork(() -> DistExecutor.unsafeRunWhenOn(
            Dist.CLIENT,
            () -> () -> ClientPacketHandler.apply(message)
        ));
        context.setPacketHandled(true);
    }
}
