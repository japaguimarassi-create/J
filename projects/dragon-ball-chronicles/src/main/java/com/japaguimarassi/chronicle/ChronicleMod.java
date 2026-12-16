package com.japaguimarassi.chronicle;

import com.japaguimarassi.chronicle.registry.ChronicleBlocks;
import com.japaguimarassi.chronicle.registry.ChronicleEntities;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

@Mod(ChronicleMod.MOD_ID)
public final class ChronicleMod {
    public static final String MOD_ID = "chronicle";

    public ChronicleMod() {
        var bus = FMLJavaModLoadingContext.get().getModEventBus();
        ChronicleBlocks.register(bus);
        ChronicleEntities.register(bus);
    }
}
