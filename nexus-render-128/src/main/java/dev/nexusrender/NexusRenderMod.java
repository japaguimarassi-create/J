package dev.nexusrender;

import dev.nexusrender.config.ClientConfig;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;

@Mod(NexusRenderMod.MOD_ID)
public final class NexusRenderMod {
    public static final String MOD_ID = "nexus_render";

    public NexusRenderMod() {
        ModLoadingContext.get().registerConfig(ModConfig.Type.CLIENT, ClientConfig.SPEC);
    }
}
