package com.japaguimarassi.arsenalanomaly.entity;

import com.japaguimarassi.arsenalanomaly.ArsenalAnomaly;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ModEntities {
    public static final DeferredRegister<EntityType<?>> ENTITY_TYPES =
            DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, ArsenalAnomaly.MOD_ID);

    public static final RegistryObject<EntityType<ArsenalNpc>> BANDIT = ENTITY_TYPES.register(
            "bandit",
            () -> EntityType.Builder.<ArsenalNpc>of(
                    (type, level) -> new ArsenalNpc(type, level, Faction.BANDIT),
                    MobCategory.MONSTER
            ).sized(0.6F, 1.8F).build("bandit")
    );

    public static final RegistryObject<EntityType<ArsenalNpc>> POLICE = ENTITY_TYPES.register(
            "police",
            () -> EntityType.Builder.<ArsenalNpc>of(
                    (type, level) -> new ArsenalNpc(type, level, Faction.POLICE),
                    MobCategory.MONSTER
            ).sized(0.6F, 1.8F).build("police")
    );

    private ModEntities() {
    }

    public static void registerAttributes(EntityAttributeCreationEvent event) {
        event.put(BANDIT.get(), ArsenalNpc.createAttributes().build());
        event.put(POLICE.get(), ArsenalNpc.createAttributes().build());
    }
}
