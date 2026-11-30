package br.com.japa.dbzur;

import br.com.japa.dbzur.config.DBZURConfig;
import br.com.japa.dbzur.core.actors.ActorModule;
import br.com.japa.dbzur.core.commands.DBZURCommands;
import br.com.japa.dbzur.core.content.ContentReloadEvents;
import br.com.japa.dbzur.core.progression.ProgressionCapability;
import br.com.japa.dbzur.core.universe.PlanetaryBodyEntity;
import br.com.japa.dbzur.core.progression.ProgressionEvents;
import br.com.japa.dbzur.network.DBZURNetwork;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

@Mod(DragonBlockZUltraRemake.MOD_ID)
public final class DragonBlockZUltraRemake {
    public static final String MOD_ID = "dbzur";

    public DragonBlockZUltraRemake() {
        IEventBus modEventBus = FMLJavaModLoadingContext.get().getModEventBus();
        modEventBus.addListener(ProgressionCapability::register);
        modEventBus.addListener(ActorModule::registerAttributes);
        ActorModule.register(modEventBus);
        PlanetaryBodyEntity.register(modEventBus);
        MinecraftForge.EVENT_BUS.register(ProgressionEvents.class);
        MinecraftForge.EVENT_BUS.register(ContentReloadEvents.class);
        MinecraftForge.EVENT_BUS.register(DBZURCommands.class);
        ModLoadingContext.get().registerConfig(ModConfig.Type.SERVER, DBZURConfig.SPEC);
        DBZURNetwork.register();
    }
}
