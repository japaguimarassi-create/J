package com.japaguimarassi.arsenalanomaly.weapon;

import com.japaguimarassi.arsenalanomaly.ArsenalAnomaly;
import com.japaguimarassi.arsenalanomaly.entity.ModEntities;
import com.japaguimarassi.arsenalanomaly.injury.MedicalSupplyItem;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ModItems {
    public static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(ForgeRegistries.ITEMS, ArsenalAnomaly.MOD_ID);

    public static final RegistryObject<Item> PISTOL_AMMO = ITEMS.register("pistol_ammo",
            () -> new Item(new Item.Properties()));
    public static final RegistryObject<Item> HEAVY_AMMO = ITEMS.register("heavy_ammo",
            () -> new Item(new Item.Properties()));
    public static final RegistryObject<Item> SHOTGUN_AMMO = ITEMS.register("shotgun_shells",
            () -> new Item(new Item.Properties()));
    public static final RegistryObject<Item> RIFLE_AMMO = ITEMS.register("rifle_ammo",
            () -> new Item(new Item.Properties()));
    public static final RegistryObject<Item> BANDAGE = ITEMS.register("bandage",
            () -> new MedicalSupplyItem(MedicalSupplyItem.Treatment.BANDAGE, new Item.Properties().stacksTo(16)));
    public static final RegistryObject<Item> FIRST_AID_KIT = ITEMS.register("first_aid_kit",
            () -> new MedicalSupplyItem(MedicalSupplyItem.Treatment.FIRST_AID_KIT, new Item.Properties().stacksTo(4)));
    public static final RegistryObject<Item> BANDIT_SPAWN_EGG = ITEMS.register("bandit_spawn_egg",
            () -> new SpawnEggItem(ModEntities.BANDIT.get(), 0x33251F, 0xB85C38, new Item.Properties()));
    public static final RegistryObject<Item> POLICE_SPAWN_EGG = ITEMS.register("police_spawn_egg",
            () -> new SpawnEggItem(ModEntities.POLICE.get(), 0x1D3557, 0xE8E8E8, new Item.Properties()));

    public static final RegistryObject<Item> GLOCK = register(WeaponId.GLOCK);
    public static final RegistryObject<Item> HEAVY_REVOLVER = register(WeaponId.HEAVY_REVOLVER);
    public static final RegistryObject<Item> MACHINE_PISTOL = register(WeaponId.MACHINE_PISTOL);
    public static final RegistryObject<Item> PUMP_SHOTGUN = register(WeaponId.PUMP_SHOTGUN);
    public static final RegistryObject<Item> DOUBLE_BARREL = register(WeaponId.DOUBLE_BARREL);
    public static final RegistryObject<Item> COMPACT_SMG = register(WeaponId.COMPACT_SMG);
    public static final RegistryObject<Item> TACTICAL_SMG = register(WeaponId.TACTICAL_SMG);
    public static final RegistryObject<Item> AK_PATTERN_RIFLE = register(WeaponId.AK_PATTERN_RIFLE);
    public static final RegistryObject<Item> MODULAR_RIFLE = register(WeaponId.MODULAR_RIFLE);
    public static final RegistryObject<Item> BATTLE_RIFLE = register(WeaponId.BATTLE_RIFLE);
    public static final RegistryObject<Item> BOLT_SNIPER = register(WeaponId.BOLT_SNIPER);
    public static final RegistryObject<Item> LIGHT_MACHINE_GUN = register(WeaponId.LIGHT_MACHINE_GUN);

    private ModItems() {
    }

    public static void addToCreativeTab(BuildCreativeModeTabContentsEvent event) {
        if (!event.getTabKey().equals(CreativeModeTabs.COMBAT)) {
            return;
        }

        event.accept(GLOCK.get());
        event.accept(HEAVY_REVOLVER.get());
        event.accept(MACHINE_PISTOL.get());
        event.accept(PUMP_SHOTGUN.get());
        event.accept(DOUBLE_BARREL.get());
        event.accept(COMPACT_SMG.get());
        event.accept(TACTICAL_SMG.get());
        event.accept(AK_PATTERN_RIFLE.get());
        event.accept(MODULAR_RIFLE.get());
        event.accept(BATTLE_RIFLE.get());
        event.accept(BOLT_SNIPER.get());
        event.accept(LIGHT_MACHINE_GUN.get());
        event.accept(PISTOL_AMMO.get());
        event.accept(HEAVY_AMMO.get());
        event.accept(SHOTGUN_AMMO.get());
        event.accept(RIFLE_AMMO.get());
        event.accept(BANDAGE.get());
        event.accept(FIRST_AID_KIT.get());
        event.accept(BANDIT_SPAWN_EGG.get());
        event.accept(POLICE_SPAWN_EGG.get());
    }

    private static RegistryObject<Item> register(WeaponId id) {
        WeaponSpec spec = WeaponCatalog.byId(id);
        return ITEMS.register(spec.registryName(),
                () -> new WeaponItem(spec, new Item.Properties().stacksTo(1)));
    }
}
