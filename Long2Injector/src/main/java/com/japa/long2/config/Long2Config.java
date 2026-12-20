package com.japa.long2.config;

import net.minecraftforge.common.ForgeConfigSpec;

public final class Long2Config {
    private static final ForgeConfigSpec.Builder BUILDER = new ForgeConfigSpec.Builder();

    public static final ForgeConfigSpec.BooleanValue ENABLED;
    public static final ForgeConfigSpec.BooleanValue STARTUP_SCAN;
    public static final ForgeConfigSpec.BooleanValue RUNTIME_ADAPTERS;
    public static final ForgeConfigSpec.ConfigValue<String> INITIAL_HIGH;
    public static final ForgeConfigSpec.ConfigValue<String> INITIAL_LOW;
    public static final ForgeConfigSpec.EnumValue<NumericMode> MODE;
    public static final ForgeConfigSpec SPEC;

    static {
        BUILDER.push("long2");
        ENABLED = BUILDER.comment("Enable the Long128 compatibility layer.").define("enabled", true);
        STARTUP_SCAN = BUILDER.comment("Scan installed mod classes during startup.").define("startupDiscovery", true);
        RUNTIME_ADAPTERS = BUILDER.comment("Allow explicitly registered runtime adapters.").define("runtimeAdapters", true);
        INITIAL_HIGH = BUILDER.comment("Signed decimal representation of the upper 64-bit word.")
                .define("initialHigh", "0");
        INITIAL_LOW = BUILDER.comment("Signed decimal representation of the lower 64-bit word.")
                .define("initialLow", "9223372036854775807");
        MODE = BUILDER.comment("Interpret 128-bit values as SIGNED or UNSIGNED.")
                .defineEnum("mode", NumericMode.SIGNED);
        BUILDER.pop();
        SPEC = BUILDER.build();
    }

    public enum NumericMode { SIGNED, UNSIGNED }

    private Long2Config() {}
}
