package dev.nexusrender.config;

import net.minecraftforge.common.ForgeConfigSpec;

public final class ClientConfig {
    public static final ForgeConfigSpec SPEC;
    public static final ForgeConfigSpec.BooleanValue HUD_ENABLED;
    public static final ForgeConfigSpec.BooleanValue ENTITY_CULLING;
    public static final ForgeConfigSpec.IntValue ENTITY_CULLING_DISTANCE;
    public static final ForgeConfigSpec.BooleanValue SHOW_GPU_CAPABILITIES;

    static {
        ForgeConfigSpec.Builder builder = new ForgeConfigSpec.Builder();
        builder.push("general");
        HUD_ENABLED = builder.comment("Show the NEXUS diagnostic overlay by default.").define("hudEnabled", true);
        SHOW_GPU_CAPABILITIES = builder.comment("Show OpenGL capability information in the HUD.").define("showGpuCapabilities", true);
        builder.pop();
        builder.push("optimization");
        ENTITY_CULLING = builder.comment("Skip rendering distant living entities. This can hide distant mobs.").define("entityDistanceCulling", false);
        ENTITY_CULLING_DISTANCE = builder.comment("Maximum living-entity render distance in blocks.").defineInRange("entityCullingDistance", 96, 16, 512);
        builder.pop();
        SPEC = builder.build();
    }

    private ClientConfig() {}
}
