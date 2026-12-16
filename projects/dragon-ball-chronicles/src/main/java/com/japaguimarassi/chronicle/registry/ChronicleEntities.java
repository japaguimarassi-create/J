package com.japaguimarassi.chronicle.registry;

import com.japaguimarassi.chronicle.ChronicleMod;
import com.japaguimarassi.chronicle.entity.ChronicleCombatantEntity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ChronicleEntities {
    public static final DeferredRegister<EntityType<?>> ENTITY_TYPES =
        DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, ChronicleMod.MOD_ID);
    public static final DeferredRegister<Item> ITEMS =
        DeferredRegister.create(ForgeRegistries.ITEMS, ChronicleMod.MOD_ID);

    public static final RegistryObject<EntityType<ChronicleCombatantEntity>> RED_RIBBON_SOLDIER =
        ENTITY_TYPES.register("red_ribbon_soldier", () -> EntityType.Builder
            .of(ChronicleCombatantEntity::new, MobCategory.MONSTER)
            .sized(0.6F, 1.95F).clientTrackingRange(8).build("red_ribbon_soldier"));

    public static final RegistryObject<EntityType<ChronicleCombatantEntity>> FRIEZA_FORCE_SCOUT =
        ENTITY_TYPES.register("frieza_force_scout", () -> EntityType.Builder
            .of(ChronicleCombatantEntity::new, MobCategory.MONSTER)
            .sized(0.6F, 1.95F).clientTrackingRange(10).build("frieza_force_scout"));

    public static final RegistryObject<EntityType<ChronicleCombatantEntity>> SAIBAMAN =
        ENTITY_TYPES.register("saibaman", () -> EntityType.Builder
            .of(ChronicleCombatantEntity::new, MobCategory.MONSTER)
            .sized(0.75F, 1.15F).clientTrackingRange(8).build("saibaman"));

    public static final RegistryObject<Item> RED_RIBBON_SPAWN_EGG = ITEMS.register("red_ribbon_soldier_spawn_egg",
        () -> new SpawnEggItem(RED_RIBBON_SOLDIER.get(), 0x9D2B32, 0xD8C2A3, new Item.Properties()));
    public static final RegistryObject<Item> FRIEZA_FORCE_SPAWN_EGG = ITEMS.register("frieza_force_scout_spawn_egg",
        () -> new SpawnEggItem(FRIEZA_FORCE_SCOUT.get(), 0x6E4AA8, 0xD7D5E8, new Item.Properties()));
    public static final RegistryObject<Item> SAIBAMAN_SPAWN_EGG = ITEMS.register("saibaman_spawn_egg",
        () -> new SpawnEggItem(SAIBAMAN.get(), 0x4B8A32, 0xD7C44D, new Item.Properties()));

    private ChronicleEntities() {
    }

    public static void register(IEventBus bus) {
        ENTITY_TYPES.register(bus);
        ITEMS.register(bus);
    }

    @Mod.EventBusSubscriber(modid = ChronicleMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD)
    public static final class Attributes {
        private Attributes() {
        }

        @SubscribeEvent
        public static void createAttributes(EntityAttributeCreationEvent event) {
            event.put(RED_RIBBON_SOLDIER.get(), ChronicleCombatantEntity.createAttributes(20.0D, 0.24D, 3.0D).build());
            event.put(FRIEZA_FORCE_SCOUT.get(), ChronicleCombatantEntity.createAttributes(26.0D, 0.29D, 4.0D).build());
            event.put(SAIBAMAN.get(), ChronicleCombatantEntity.createAttributes(16.0D, 0.32D, 3.5D).build());
        }
    }
}
