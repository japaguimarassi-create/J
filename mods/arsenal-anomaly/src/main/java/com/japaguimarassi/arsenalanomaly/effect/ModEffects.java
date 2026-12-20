package com.japaguimarassi.arsenalanomaly.effect;

import com.japaguimarassi.arsenalanomaly.ArsenalAnomaly;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

import java.util.UUID;

public final class ModEffects {
    public static final DeferredRegister<MobEffect> EFFECTS =
            DeferredRegister.create(ForgeRegistries.MOB_EFFECTS, ArsenalAnomaly.MOD_ID);

    public static final RegistryObject<MobEffect> INCAPACITATED = EFFECTS.register(
            "incapacitated",
            () -> new MobEffect(MobEffectCategory.HARMFUL, 0x6B2525)
                    .addAttributeModifier(
                            Attributes.MOVEMENT_SPEED,
                            UUID.fromString("8c24d35f-30dd-4e6e-a42c-54d81f873c2a"),
                            -0.98,
                            AttributeModifier.Operation.MULTIPLY_TOTAL
                    )
                    .addAttributeModifier(
                            Attributes.ATTACK_DAMAGE,
                            UUID.fromString("d60c80dd-9d5a-4b2f-83d5-0a5e5a7bc1fb"),
                            -1.0,
                            AttributeModifier.Operation.MULTIPLY_TOTAL
                    )
    );

    public static final RegistryObject<MobEffect> LEG_INJURY = EFFECTS.register(
            "leg_injury",
            () -> new MobEffect(MobEffectCategory.HARMFUL, 0x8A6B45)
                    .addAttributeModifier(
                            Attributes.MOVEMENT_SPEED,
                            UUID.fromString("b8f9d560-1a4b-43d7-93fd-b8f344a7d8ad"),
                            -0.18,
                            AttributeModifier.Operation.MULTIPLY_TOTAL
                    )
    );

    private ModEffects() {
    }
}
