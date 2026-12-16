package com.japaguimarassi.chronicle.client;

import com.japaguimarassi.chronicle.ChronicleMod;
import com.japaguimarassi.chronicle.registry.ChronicleBlocks;
import com.japaguimarassi.chronicle.registry.ChronicleEntities;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = ChronicleMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD)
public final class ChronicleCreativeTabs {
    private ChronicleCreativeTabs() {
    }

    @SubscribeEvent
    public static void addBuildingBlocks(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.BUILDING_BLOCKS) {
            event.accept(ChronicleBlocks.KAME_CORAL_PLASTER.get());
            event.accept(ChronicleBlocks.CAPSULE_COMPOSITE.get());
            event.accept(ChronicleBlocks.CAPSULE_BLUE_PANEL.get());
            event.accept(ChronicleBlocks.NAMEKIAN_CARVED_STONE.get());
            event.accept(ChronicleBlocks.RED_RIBBON_ALLOY.get());
            event.accept(ChronicleBlocks.DIVINE_SANDSTONE.get());
            event.accept(ChronicleBlocks.KI_CRYSTAL_ORE.get());
            event.accept(ChronicleBlocks.RED_TERRACE_TILE.get());
        }
        if (event.getTabKey() == CreativeModeTabs.SPAWN_EGGS) {
            event.accept(ChronicleEntities.RED_RIBBON_SPAWN_EGG.get());
            event.accept(ChronicleEntities.FRIEZA_FORCE_SPAWN_EGG.get());
            event.accept(ChronicleEntities.SAIBAMAN_SPAWN_EGG.get());
        }
    }
}
