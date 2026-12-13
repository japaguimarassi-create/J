package com.originalverse;

import com.originalverse.command.OriginalVerseCommands;
import com.originalverse.events.GameplayEvents;
import com.originalverse.network.NetworkHandler;
import com.originalverse.registry.ModBlocks;
import com.originalverse.registry.ModCreativeTabs;
import com.originalverse.registry.ModEntities;
import com.originalverse.registry.ModItems;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

@Mod(OriginalVerse.MOD_ID)
public final class OriginalVerse {
    public static final String MOD_ID = "originalverse";

    public OriginalVerse() {
        var modBus = FMLJavaModLoadingContext.get().getModEventBus();
        ModBlocks.register(modBus);
        ModItems.register(modBus);
        ModCreativeTabs.register(modBus);
        ModEntities.register(modBus);
        modBus.addListener(this::commonSetup);
        MinecraftForge.EVENT_BUS.register(this);
        MinecraftForge.EVENT_BUS.register(new PlayerProfileEvents());
        MinecraftForge.EVENT_BUS.register(new GameplayEvents());
    }

    private void commonSetup(FMLCommonSetupEvent event) {
        event.enqueueWork(NetworkHandler::registerPackets);
    }

    @SubscribeEvent
    public void onRegisterCommands(RegisterCommandsEvent event) {
        OriginalVerseCommands.register(event.getDispatcher());
    }
}
