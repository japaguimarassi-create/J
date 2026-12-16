package com.japaguimarassi.chronicle;

import com.japaguimarassi.chronicle.registry.ChronicleBlocks;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

@Mod(ChronicleMod.MOD_ID)
public final class ChronicleMod {
    public static final String MOD_ID = "chronicle";

    public ChronicleMod() {
        ChronicleBlocks.register(FMLJavaModLoadingContext.get().getModEventBus());
    }
}
