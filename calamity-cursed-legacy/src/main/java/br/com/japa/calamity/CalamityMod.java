package br.com.japa.calamity;

import br.com.japa.calamity.network.VowNetwork;
import net.minecraftforge.fml.common.Mod;

@Mod(CalamityMod.MOD_ID)
public final class CalamityMod {
    public static final String MOD_ID = "calamity";

    public CalamityMod() {
        VowNetwork.register();
    }
}
