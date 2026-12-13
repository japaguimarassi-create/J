package com.originalverse.registry;

import com.originalverse.OriginalVerse;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

public final class ModCreativeTabs {
    private static final DeferredRegister<CreativeModeTab> TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, OriginalVerse.MOD_ID);
    public static final RegistryObject<CreativeModeTab> MAIN = TABS.register("main", () ->
            CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup.originalverse.main"))
                    .icon(() -> ModItems.CINARY_CORE.get().getDefaultInstance())
                    .displayItems((parameters, output) -> {
                        ModBlocks.entries().values().forEach(block -> output.accept(block.get()));
                        ModItems.entries().values().forEach(item -> output.accept(item.get()));
                    }).build());
    private ModCreativeTabs() { }
    public static void register(IEventBus bus) { TABS.register(bus); }
}
