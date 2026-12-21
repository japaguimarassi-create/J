package br.com.japa.calamity.client;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;

import java.util.ArrayList;
import java.util.List;

public final class ClientHudState {
    private static CompoundTag profile = new CompoundTag();
    private static String status = "Perfil aguardando sincronização";
    private static boolean loaded;

    private ClientHudState() {
    }

    public static void apply(CompoundTag data) {
        profile = data == null ? new CompoundTag() : data.copy();
        loaded = true;
        status = "Perfil sincronizado";
    }

    public static CompoundTag profile() {
        return profile.copy();
    }

    public static long getLong(String key) {
        return profile.getLong(key);
    }

    public static String getString(String key) {
        return profile.getString(key);
    }

    public static boolean isLoaded() {
        return loaded;
    }

    public static List<CompoundTag> getCustomVows() {
        ListTag values = profile.getList("custom_vows", Tag.TAG_COMPOUND);
        List<CompoundTag> result = new ArrayList<>(values.size());
        for (int i = 0; i < values.size(); i++) {
            result.add(values.getCompound(i).copy());
        }
        return List.copyOf(result);
    }

    public static void setStatus(String value) {
        status = value == null ? "" : value;
    }

    public static String getStatus() {
        return status;
    }

    public static String status() {
        return status;
    }
}
