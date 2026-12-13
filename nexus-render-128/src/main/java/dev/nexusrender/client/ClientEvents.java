package dev.nexusrender.client;

import dev.nexusrender.NexusRenderMod;
import dev.nexusrender.client.gui.NexusScreen;
import dev.nexusrender.config.ClientConfig;
import dev.nexusrender.render.GpuCapabilities;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderGuiOverlayEvent;
import net.minecraftforge.client.event.RenderLivingEvent;
import net.minecraftforge.client.gui.overlay.VanillaGuiOverlay;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = NexusRenderMod.MOD_ID, value = Dist.CLIENT)
public final class ClientEvents {
    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null) return;
        while (ClientBootstrap.TOGGLE_HUD.consumeClick()) ClientState.hudVisible = !ClientState.hudVisible;
        while (ClientBootstrap.OPEN_MENU.consumeClick()) minecraft.setScreen(new NexusScreen());
        while (ClientBootstrap.NEXT_PROFILE.consumeClick()) {
            ClientState.nextProfile();
            minecraft.player.displayClientMessage(Component.literal("NEXUS profile: " + ClientState.profileName()), true);
        }
    }

    @SubscribeEvent
    public static void onLivingRender(RenderLivingEvent.Pre<?, ?> event) {
        if (!ClientConfig.ENTITY_CULLING.get()) return;
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null || event.getEntity() == minecraft.player) return;
        double maxDistance = ClientConfig.ENTITY_CULLING_DISTANCE.get();
        if (event.getEntity().distanceToSqr(minecraft.player) > maxDistance * maxDistance) event.setCanceled(true);
    }

    @SubscribeEvent
    public static void onHud(RenderGuiOverlayEvent.Post event) {
        if (!event.getOverlay().id().equals(VanillaGuiOverlay.HOTBAR.id())) return;
        if (!ClientState.hudVisible || !ClientConfig.HUD_ENABLED.get()) return;
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null) return;
        var gui = event.getGuiGraphics();
        int x = 8;
        int y = 8;
        gui.fill(x - 4, y - 4, x + 205, y + 64, 0x99081220);
        gui.drawString(minecraft.font, Component.literal("NEXUS RENDER 128"), x, y, 0xFF65D7FF);
        gui.drawString(minecraft.font, Component.literal("FPS: " + minecraft.getFps()), x, y + 12, 0xFFE8F4FF);
        gui.drawString(minecraft.font, Component.literal("PROFILE: " + ClientState.profileName()), x, y + 24, 0xFFE8F4FF);
        gui.drawString(minecraft.font, Component.literal("ENTITY CULLING: " + (ClientConfig.ENTITY_CULLING.get() ? "ON" : "OFF")), x, y + 36, 0xFFE8F4FF);
        if (ClientConfig.SHOW_GPU_CAPABILITIES.get()) {
            gui.drawString(minecraft.font, Component.literal("GPU: " + GpuCapabilities.summary()), x, y + 48, 0xFFB8C7D9);
        }
    }

    private ClientEvents() {}
}
