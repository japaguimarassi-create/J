package br.com.japa.calamity;

import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class CalamityItems {
    public static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(ForgeRegistries.ITEMS, CalamityMod.MOD_ID);
    public static final DeferredRegister<CreativeModeTab> TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, CalamityMod.MOD_ID);

    public static final RegistryObject<Item> KATANA = weapon("katana");
    public static final RegistryObject<Item> TANTO = weapon("tanto");
    public static final RegistryObject<Item> SCEPTER = weapon("scepter");
    public static final RegistryObject<Item> GLAIVE_STAFF = weapon("glaive_staff");
    public static final RegistryObject<Item> GLOCK = weapon("glock");
    public static final RegistryObject<Item> BOW = weapon("bow");
    public static final RegistryObject<Item> INVERTED_SPEAR_OF_HEAVEN = weapon("inverted_spear_of_heaven");
    public static final RegistryObject<Item> DUAL_PISTOLS = weapon("dual_pistols");
    public static final RegistryObject<Item> MEI_MEIS_AXE = weapon("mei_meis_axe");

    public static final RegistryObject<CreativeModeTab> CURSED_LEGACY_TAB = TABS.register(
            "cursed_legacy",
            () -> CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup.calamity"))
                    .icon(() -> KATANA.get().getDefaultInstance())
                    .displayItems((parameters, output) -> {
                        output.accept(KATANA.get());
                        output.accept(TANTO.get());
                        output.accept(SCEPTER.get());
                        output.accept(GLAIVE_STAFF.get());
                        output.accept(GLOCK.get());
                        output.accept(BOW.get());
                        output.accept(INVERTED_SPEAR_OF_HEAVEN.get());
                        output.accept(DUAL_PISTOLS.get());
                        output.accept(MEI_MEIS_AXE.get());
                    })
                    .build()
    );

    private CalamityItems() {
    }

    private static RegistryObject<Item> weapon(String id) {
        return ITEMS.register(id, () -> new Item(new Item.Properties().stacksTo(1)));
    }

    public static void register(IEventBus modEventBus) {
        ITEMS.register(modEventBus);
        TABS.register(modEventBus);
    }
}
