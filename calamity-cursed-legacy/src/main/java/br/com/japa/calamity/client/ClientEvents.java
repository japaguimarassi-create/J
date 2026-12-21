package br.com.japa.calamity.client;

import br.com.japa.calamity.CalamityMod;
import br.com.japa.calamity.network.VowNetwork;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import org.lwjgl.glfw.GLFW;

@Mod.EventBusSubscriber(modid = CalamityMod.MOD_ID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
public final class ClientEvents {
    public static final KeyMapping OPEN_VOW_HUD = new KeyMapping(
            "key.calamity.open_hud",
            InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_V,
            "key.categories.calamity"
    );

    private ClientEvents() {
    }

    @SubscribeEvent
    public static void registerKeys(RegisterKeyMappingsEvent event) {
        event.register(OPEN_VOW_HUD);
    }

    @Mod.EventBusSubscriber(modid = CalamityMod.MOD_ID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.FORGE)
    public static final class ForgeEvents {
        private ForgeEvents() {
        }

        @SubscribeEvent
        public static void onClientTick(TickEvent.ClientTickEvent event) {
            if (event.phase != TickEvent.Phase.END) {
                return;
            }
            Minecraft minecraft = Minecraft.getInstance();
            while (OPEN_VOW_HUD.consumeClick()) {
                if (minecraft.player != null && minecraft.level != null) {
                    if (minecraft.screen instanceof VowHudScreen) {
                        minecraft.setScreen(null);
                    } else {
                        VowNetwork.requestProfile();
                        minecraft.setScreen(new VowHudScreen());
                    }
                }
            }
        }
    }
}
