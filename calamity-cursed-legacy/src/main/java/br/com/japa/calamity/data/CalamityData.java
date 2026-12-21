package br.com.japa.calamity.data;

import br.com.japa.calamity.CalamityMod;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.entity.Entity;

import java.util.ArrayList;
import java.util.List;

public final class CalamityData {
    public static final long MAX_YEN = 9_000_000_000_000_000L;
    public static final long MAX_CE = 1_000_000_000L;
    public static final int MAX_VOW_LINKS = 12;

    private static final String PROFILE_KEY = CalamityMod.MOD_ID;
    private static final String VOWS_KEY = "active_vows";

    private CalamityData() {
    }

    private static CompoundTag profile(Entity entity) {
        CompoundTag persistent = entity.getPersistentData();
        if (!persistent.contains(PROFILE_KEY, Tag.TAG_COMPOUND)) {
            persistent.put(PROFILE_KEY, new CompoundTag());
        }
        return persistent.getCompound(PROFILE_KEY);
    }

    public static long getYen(Entity entity) {
        return profile(entity).getLong("yen");
    }

    public static long setYen(Entity entity, long value) {
        long safe = clamp(value, 0L, MAX_YEN);
        profile(entity).putLong("yen", safe);
        return safe;
    }

    public static long getStat(Entity entity, String field) {
        CompoundTag data = profile(entity);
        return switch (field) {
            case "ce" -> data.contains("ce") ? data.getLong("ce") : 100L;
            case "maxce" -> data.contains("max_ce") ? data.getLong("max_ce") : 100L;
            case "output" -> data.contains("output") ? data.getLong("output") : 100L;
            case "curselevel" -> data.getLong("curse_level");
            case "links" -> data.getLong("links");
            default -> 0L;
        };
    }

    public static long setStat(Entity entity, String field, long value) {
        CompoundTag data = profile(entity);
        long safe;
        switch (field) {
            case "ce" -> {
                safe = clamp(value, 0L, getStat(entity, "maxce"));
                data.putLong("ce", safe);
            }
            case "maxce" -> {
                safe = clamp(value, 1L, MAX_CE);
                data.putLong("max_ce", safe);
                if (getStat(entity, "ce") > safe) {
                    data.putLong("ce", safe);
                }
            }
            case "output" -> {
                safe = clamp(value, 0L, 200L);
                data.putLong("output", safe);
            }
            case "curselevel" -> {
                safe = clamp(value, 0L, 10L);
                data.putLong("curse_level", safe);
            }
            case "links" -> {
                safe = clamp(value, 0L, MAX_VOW_LINKS);
                data.putLong("links", safe);
            }
            default -> throw new IllegalArgumentException("Unknown Calamity stat: " + field);
        }
        return getStat(entity, field);
    }

    public static void setIdentity(Entity entity, String key, String value) {
        if (!key.equals("technique") && !key.equals("clan") && !key.equals("path")) {
            throw new IllegalArgumentException("Unsupported identity key");
        }
        profile(entity).putString(key, value);
    }

    public static String getIdentity(Entity entity, String key) {
        return profile(entity).getString(key);
    }

    public static List<String> getActiveVows(Entity entity) {
        ListTag values = profile(entity).getList(VOWS_KEY, Tag.TAG_STRING);
        List<String> result = new ArrayList<>(values.size());
        for (int i = 0; i < values.size(); i++) {
            result.add(values.getString(i));
        }
        return result;
    }

    public static boolean addVow(Entity entity, String vowId) {
        CompoundTag data = profile(entity);
        ListTag values = data.getList(VOWS_KEY, Tag.TAG_STRING);
        for (int i = 0; i < values.size(); i++) {
            if (values.getString(i).equals(vowId)) {
                return false;
            }
        }
        values.add(StringTag.valueOf(vowId));
        data.put(VOWS_KEY, values);
        return true;
    }

    public static boolean removeVow(Entity entity, String vowId) {
        CompoundTag data = profile(entity);
        ListTag values = data.getList(VOWS_KEY, Tag.TAG_STRING);
        for (int i = values.size() - 1; i >= 0; i--) {
            if (values.getString(i).equals(vowId)) {
                values.remove(i);
                data.put(VOWS_KEY, values);
                return true;
            }
        }
        return false;
    }

    public static void clearVows(Entity entity) {
        profile(entity).put(VOWS_KEY, new ListTag());
    }

    public static void reset(Entity entity) {
        entity.getPersistentData().remove(PROFILE_KEY);
    }

    private static long clamp(long value, long min, long max) {
        return Math.max(min, Math.min(max, value));
    }
}
