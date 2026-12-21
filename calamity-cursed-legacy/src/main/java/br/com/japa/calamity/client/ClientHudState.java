package br.com.japa.calamity.client;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;

import java.util.ArrayList;
import java.util.List;

public final class ClientHudState {
    private static CompoundTag profile = new CompoundTag();
    private static String status = "Conecte-se a um mundo para carregar seu perfil.";
    private static boolean loaded;

    private ClientHudState() {
    }

    public static void apply(CompoundTag data) {
        profile = data.copy();
        loaded = true;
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

    public static String getStatus() {
        return status;
    }

    public static void setStatus(String value) {
        status = value == null ? "" : value;
        if (status.length() > 120) {
            status = status.substring(0, 120);
        }
    }

    public static List<CompoundTag> getCustomVows() {
        ListTag list = profile.getList("custom_vows", Tag.TAG_COMPOUND);
        List<CompoundTag> result = new ArrayList<>(list.size());
        for (int i = 0; i < list.size(); i++) {
            result.add(list.getCompound(i).copy());
        }
        return result;
    }

    public static void reset() {
        profile = new CompoundTag();
        loaded = false;
        status = "Perfil ainda não sincronizado.";
    }
}
