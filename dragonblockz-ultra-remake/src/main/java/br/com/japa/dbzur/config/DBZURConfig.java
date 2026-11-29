package br.com.japa.dbzur.config;

import net.minecraftforge.common.ForgeConfigSpec;

public final class DBZURConfig {
    public static final ForgeConfigSpec SPEC;
    public static final ForgeConfigSpec.BooleanValue NATURAL_DEATH;
    public static final ForgeConfigSpec.IntValue REGENERATION_INTERVAL;

    static {
        ForgeConfigSpec.Builder builder = new ForgeConfigSpec.Builder();
        builder.push("life");
        NATURAL_DEATH = builder.define("naturalDeath", false);
        builder.pop();
        builder.push("combat");
        REGENERATION_INTERVAL = builder.defineInRange("regenerationIntervalTicks", 20, 1, 1200);
        builder.pop();
        SPEC = builder.build();
    }

    private DBZURConfig() {
    }
}
