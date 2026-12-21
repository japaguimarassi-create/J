package br.com.japa.calamity.client;

import net.minecraft.nbt.CompoundTag;

public final class ClientHudState {
    private static CompoundTag profile = new CompoundTag();
    private static String status = "Press V to open the vow interface";

    private ClientHudState() {
    }

    public static void apply(CompoundTag data) {
        profile = data.copy();
    }

    public static CompoundTag profile() {
        return profile.copy();
    }

    public static void setStatus(String value) {
        status = value == null ? "" : value;
    }

    public static String status() {
        return status;
    }
}
