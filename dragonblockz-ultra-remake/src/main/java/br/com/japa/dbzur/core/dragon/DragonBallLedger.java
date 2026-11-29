package br.com.japa.dbzur.core.dragon;

import net.minecraft.core.HolderLookup;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.saveddata.SavedData;

import java.util.Collections;
import java.util.Map;
import java.util.TreeMap;
import java.util.UUID;

public final class DragonBallLedger extends SavedData {
    private static final String DATA_NAME = "dbzur_dragon_ball_ledger";
    private static final int BALL_COUNT = 7;
    private static final Factory<DragonBallLedger> FACTORY =
        new Factory<>(DragonBallLedger::new, DragonBallLedger::load);

    private final Map<Integer, BallRecord> balls = new TreeMap<>();
    private long cycle;

    public static DragonBallLedger get(MinecraftServer server) {
        return server.overworld().getDataStorage().computeIfAbsent(FACTORY, DATA_NAME);
    }

    public long cycle() {
        return cycle;
    }

    public Map<Integer, BallRecord> snapshot() {
        return Collections.unmodifiableMap(new TreeMap<>(balls));
    }

    public BallRecord getBall(int id) {
        return balls.get(id);
    }

    public boolean register(int id, ResourceLocation dimension, BlockPos position) {
        if (!validId(id) || dimension == null || position == null || balls.containsKey(id)) {
            return false;
        }
        balls.put(id, new BallRecord(id, dimension, position.immutable(), false, null, cycle));
        setDirty();
        return true;
    }

    public boolean collect(int id, UUID collector) {
        BallRecord current = balls.get(id);
        if (current == null || current.collected() || collector == null || current.cycle() != cycle) {
            return false;
        }
        balls.put(id, new BallRecord(id, current.dimension(), current.position(), true, collector, cycle));
        setDirty();
        return true;
    }

    public boolean isComplete() {
        return balls.size() == BALL_COUNT && balls.values().stream()
            .allMatch(record -> record.collected() && record.cycle() == cycle);
    }

    public boolean beginNextCycle() {
        if (cycle == Long.MAX_VALUE) {
            return false;
        }
        cycle++;
        balls.clear();
        setDirty();
        return true;
    }

    @Override
    public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
        tag.putLong("cycle", cycle);
        ListTag entries = new ListTag();
        for (BallRecord record : balls.values()) {
            CompoundTag entry = new CompoundTag();
            entry.putInt("id", record.id());
            entry.putString("dimension", record.dimension().toString());
            entry.putLong("position", record.position().asLong());
            entry.putBoolean("collected", record.collected());
            entry.putLong("cycle", record.cycle());
            if (record.collector() != null) {
                entry.putUUID("collector", record.collector());
            }
            entries.add(entry);
        }
        tag.put("balls", entries);
        return tag;
    }

    public static DragonBallLedger load(CompoundTag tag, HolderLookup.Provider registries) {
        DragonBallLedger ledger = new DragonBallLedger();
        ledger.cycle = Math.max(0L, tag.getLong("cycle"));
        ListTag entries = tag.getList("balls", Tag.TAG_COMPOUND);
        for (int index = 0; index < entries.size(); index++) {
            CompoundTag entry = entries.getCompound(index);
            int id = entry.getInt("id");
            ResourceLocation dimension = ResourceLocation.tryParse(entry.getString("dimension"));
            if (!validId(id) || dimension == null || ledger.balls.containsKey(id)) {
                continue;
            }
            UUID collector = entry.hasUUID("collector") ? entry.getUUID("collector") : null;
            long recordCycle = entry.getLong("cycle");
            if (recordCycle != ledger.cycle) {
                continue;
            }
            ledger.balls.put(id, new BallRecord(
                id,
                dimension,
                BlockPos.of(entry.getLong("position")),
                entry.getBoolean("collected"),
                collector,
                recordCycle
            ));
        }
        return ledger;
    }

    private static boolean validId(int id) {
        return id >= 1 && id <= BALL_COUNT;
    }

    public record BallRecord(
        int id,
        ResourceLocation dimension,
        BlockPos position,
        boolean collected,
        UUID collector,
        long cycle
    ) {
    }
}
