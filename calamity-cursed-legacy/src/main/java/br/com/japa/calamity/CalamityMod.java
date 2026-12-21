package br.com.japa.calamity;

import br.com.japa.calamity.network.VowNetwork;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

@Mod(CalamityMod.MOD_ID)
public final class CalamityMod {
    public static final String MOD_ID = "calamity";

    public CalamityMod() {
        CalamityItems.register(FMLJavaModLoadingContext.get().getModEventBus());
        VowNetwork.register();
    }
}
