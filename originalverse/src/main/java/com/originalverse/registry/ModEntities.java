package com.originalverse.registry;

import com.originalverse.OriginalVerse;
import com.originalverse.entity.OriginalVerseCreature;
import com.originalverse.entity.OriginalVerseNpc;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ModEntities {
    public static final DeferredRegister<EntityType<?>> ENTITIES =
            DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, OriginalVerse.MOD_ID);

    public static final RegistryObject<EntityType<OriginalVerseNpc>> NPC = ENTITIES.register("npc",
            () -> EntityType.Builder.<OriginalVerseNpc>of(OriginalVerseNpc::new, MobCategory.CREATURE)
                    .sized(0.65F, 1.95F).clientTrackingRange(10).build("originalverse:npc"));

    public static final RegistryObject<EntityType<OriginalVerseCreature>> CREATURE = ENTITIES.register("creature",
            () -> EntityType.Builder.<OriginalVerseCreature>of(OriginalVerseCreature::new, MobCategory.MONSTER)
                    .sized(0.8F, 1.8F).clientTrackingRange(10).build("originalverse:creature"));

    private ModEntities() { }
    public static void register(IEventBus bus) { ENTITIES.register(bus); }
}
