package com.originalverse;

import com.originalverse.command.OriginalVerseCommands;
import com.originalverse.registry.ModBlocks;
import com.originalverse.registry.ModCreativeTabs;
import com.originalverse.registry.ModItems;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

@Mod(OriginalVerse.MOD_ID)
public final class OriginalVerse {
    public static final String MOD_ID = "originalverse";

    public OriginalVerse() {
        var modBus = FMLJavaModLoadingContext.get().getModEventBus();
        ModBlocks.register(modBus);
        ModItems.register(modBus);
        ModCreativeTabs.register(modBus);
        MinecraftForge.EVENT_BUS.register(this);
        MinecraftForge.EVENT_BUS.register(new PlayerProfileEvents());
    }

    @SubscribeEvent
    public void onRegisterCommands(RegisterCommandsEvent event) {
        OriginalVerseCommands.register(event.getDispatcher());
    }
}
