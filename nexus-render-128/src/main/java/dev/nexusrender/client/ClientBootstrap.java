package dev.nexusrender.client;

import dev.nexusrender.NexusRenderMod;
import net.minecraft.client.KeyMapping;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.lwjgl.glfw.GLFW;

@Mod.EventBusSubscriber(modid = NexusRenderMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class ClientBootstrap {
    public static final KeyMapping TOGGLE_HUD = new KeyMapping("key.nexus_render.toggle_hud", GLFW.GLFW_KEY_O, "key.categories.nexus_render");
    public static final KeyMapping OPEN_MENU = new KeyMapping("key.nexus_render.open_menu", GLFW.GLFW_KEY_K, "key.categories.nexus_render");
    public static final KeyMapping NEXT_PROFILE = new KeyMapping("key.nexus_render.next_profile", GLFW.GLFW_KEY_P, "key.categories.nexus_render");

    @SubscribeEvent
    public static void registerKeys(RegisterKeyMappingsEvent event) {
        event.register(TOGGLE_HUD);
        event.register(OPEN_MENU);
        event.register(NEXT_PROFILE);
    }

    private ClientBootstrap() {}
}
