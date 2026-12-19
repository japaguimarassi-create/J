package com.japaguimarassi.arsenalanomaly.config;

import net.minecraftforge.common.ForgeConfigSpec;

public final class ArsenalConfig {
    public static final ForgeConfigSpec SPEC;
    public static final ForgeConfigSpec.DoubleValue BLEEDING_MULTIPLIER;
    public static final ForgeConfigSpec.IntValue CRITICAL_BLEED_OUT_SECONDS;
    public static final ForgeConfigSpec.DoubleValue INCAPACITATION_BLOOD_THRESHOLD;
    public static final ForgeConfigSpec.DoubleValue SHOCK_THRESHOLD;
    public static final ForgeConfigSpec.BooleanValue BED_RECOVERY_ENABLED;
    public static final ForgeConfigSpec.BooleanValue BLEED_OUT_CAUSES_DEATH;
    public static final ForgeConfigSpec.BooleanValue INJURY_ACTIONBAR_ENABLED;
    public static final ForgeConfigSpec.BooleanValue VENGEANCE_ENABLED;
    public static final ForgeConfigSpec.DoubleValue BED_RECOVERY_BLOOD;
    public static final ForgeConfigSpec.BooleanValue SAFE_EXTRACTION_ENABLED;
    public static final ForgeConfigSpec.IntValue SAFE_EXTRACTION_DELAY_SECONDS;
    public static final ForgeConfigSpec.DoubleValue SAFE_EXTRACTION_BLOOD;
    public static final ForgeConfigSpec.BooleanValue JJK_IMBUEMENT_ENABLED;
    public static final ForgeConfigSpec.IntValue CURSED_ENERGY_CAPACITY;
    public static final ForgeConfigSpec.IntValue CURSED_ENERGY_COST;
    public static final ForgeConfigSpec.DoubleValue CURSED_DAMAGE_MULTIPLIER;

    static {
        ForgeConfigSpec.Builder builder = new ForgeConfigSpec.Builder();
        builder.push("injury");

        BLEEDING_MULTIPLIER = builder
                .comment("Global bleeding intensity multiplier. Set to 0 to disable blood loss.")
                .defineInRange("bleedingMultiplier", 1.0, 0.0, 5.0);

        CRITICAL_BLEED_OUT_SECONDS = builder
                .comment("Seconds for a critical body-region wound to drain a full blood reserve.")
                .defineInRange("criticalBleedOutSeconds", 60, 1, 60);

        INCAPACITATION_BLOOD_THRESHOLD = builder
                .comment("Blood reserve percentage at or below which an entity becomes incapacitated.")
                .defineInRange("incapacitationBloodThreshold", 30.0, 0.0, 100.0);

        SHOCK_THRESHOLD = builder
                .comment("Shock threshold from 0 to 1 that causes incapacitation.")
                .defineInRange("shockThreshold", 0.75, 0.0, 1.0);

        VENGEANCE_ENABLED = builder
                .comment("Allow datapack-defined living-entity replacement outcomes after confirmed deaths.")
                .define("vengeanceEnabled", true);

        INJURY_ACTIONBAR_ENABLED = builder
                .comment("Show blood, bleeding, shock and consciousness in the action bar while injured.")
                .define("injuryActionbarEnabled", true);

        BLEED_OUT_CAUSES_DEATH = builder
                .comment("Entities with supported blood profiles die when their blood reserve reaches zero.")
                .define("bleedOutCausesDeath", true);

        BED_RECOVERY_ENABLED = builder
                .comment("Allow incapacitated players to recover by interacting with a bed.")
                .define("bedRecoveryEnabled", true);

        SAFE_EXTRACTION_ENABLED = builder
                .comment("Automatically extract incapacitated players to a safe bed spawn or world spawn.")
                .define("safeExtractionEnabled", true);

        SAFE_EXTRACTION_DELAY_SECONDS = builder
                .comment("Seconds an eligible player must remain incapacitated before safe extraction.")
                .defineInRange("safeExtractionDelaySeconds", 90, 10, 600);

        SAFE_EXTRACTION_BLOOD = builder
                .comment("Blood reserve restored after safe extraction, from 1 to 100.")
                .defineInRange("safeExtractionBlood", 55.0, 1.0, 100.0);

        BED_RECOVERY_BLOOD = builder
                .comment("Blood reserve restored by bed recovery, from 1 to 100.")
                .defineInRange("bedRecoveryBlood", 65.0, 1.0, 100.0);

        builder.pop();

        builder.push("jujutsuCraftCompatibility");
        JJK_IMBUEMENT_ENABLED = builder.comment("Enable optional cursed-energy imbuement when Jujutsu Craft is detected.")
                .define("imbuementEnabled", true);
        CURSED_ENERGY_CAPACITY = builder.comment("Arsenal-owned fallback cursed-energy capacity; not a read of Jujutsu Craft private data.")
                .defineInRange("fallbackEnergyCapacity", 100, 1, 10000);
        CURSED_ENERGY_COST = builder.comment("Fallback energy spent by each imbued punch or firearm shot.")
                .defineInRange("energyCostPerHit", 5, 1, 1000);
        CURSED_DAMAGE_MULTIPLIER = builder.comment("Damage multiplier for a successful cursed-energy imbued hit.")
                .defineInRange("imbuedDamageMultiplier", 1.75, 1.0, 10.0);
        builder.pop();
        SPEC = builder.build();
    }

    private ArsenalConfig() {
    }
}
