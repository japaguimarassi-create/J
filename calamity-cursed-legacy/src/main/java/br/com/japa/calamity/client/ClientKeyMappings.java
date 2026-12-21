package br.com.japa.calamity.client;

import br.com.japa.calamity.CalamityMod;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.player.LocalPlayer;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.lwjgl.glfw.GLFW;

@Mod.EventBusSubscriber(modid = CalamityMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class ClientKeyMappings {
    public static final KeyMapping OPEN_HUD = new KeyMapping(
            "key.calamity.open_hud",
            GLFW.GLFW_KEY_G,
            "key.categories.calamity"
    );

    private ClientKeyMappings() {
    }

    @SubscribeEvent
    public static void registerKeys(RegisterKeyMappingsEvent event) {
        event.register(OPEN_HUD);
    }

    public static void openIfPossible() {
        Minecraft minecraft = Minecraft.getInstance();
        LocalPlayer player = minecraft.player;
        Screen current = minecraft.screen;
        if (player != null && current == null) {
            minecraft.setScreen(new CursedHudScreen());
        }
    }
}
