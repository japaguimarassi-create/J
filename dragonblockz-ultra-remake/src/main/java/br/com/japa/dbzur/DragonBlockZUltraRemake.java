package br.com.japa.dbzur;

import br.com.japa.dbzur.core.progression.ProgressionCapability;
import br.com.japa.dbzur.core.progression.ProgressionEvents;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

@Mod(DragonBlockZUltraRemake.MOD_ID)
public final class DragonBlockZUltraRemake {
    public static final String MOD_ID = "dbzur";

    public DragonBlockZUltraRemake() {
        IEventBus modEventBus = FMLJavaModLoadingContext.get().getModEventBus();
        modEventBus.addListener(ProgressionCapability::register);
        MinecraftForge.EVENT_BUS.register(ProgressionEvents.class);
    }
}
