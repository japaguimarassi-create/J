package br.com.japa.calamity.client;

import br.com.japa.calamity.CalamityMod;
import br.com.japa.calamity.network.VowNetwork;
import net.minecraft.client.Minecraft;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderGuiEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = CalamityMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
public final class ClientInputEvents {
    private ClientInputEvents() {
    }

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        while (ClientKeyMappings.OPEN_HUD.consumeClick()) {
            ClientKeyMappings.openIfPossible();
        }
    }

    @SubscribeEvent
    public static void onRenderGui(RenderGuiEvent.Post event) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null || minecraft.level == null || minecraft.screen != null) {
            return;
        }
        if (!ClientHudState.isLoaded()) {
            return;
        }

        long ce = ClientHudState.getLong("ce");
        long maxCe = Math.max(1L, ClientHudState.getLong("max_ce"));
        long yen = ClientHudState.getLong("yen");
        int width = 190;
        int x = (minecraft.getWindow().getGuiScaledWidth() - width) / 2;
        int y = minecraft.getWindow().getGuiScaledHeight() - 45;
        float ratio = Math.max(0.0F, Math.min(1.0F, (float) ce / (float) maxCe));
        int fillWidth = Math.round((width - 14) * ratio);

        var graphics = event.getGuiGraphics();
        graphics.fill(x, y, x + width, y + 36, 0xD90A1020);
        graphics.fill(x + 6, y + 6, x + width - 6, y + 10, 0xFF23334A);
        graphics.fill(x + 6, y + 6, x + 6 + fillWidth, y + 10, 0xFF4BC5E8);
        graphics.drawString(minecraft.font, "CE " + ce + " / " + maxCe, x + 8, y + 15, 0xFFEAF7FF, false);
        graphics.drawString(minecraft.font, "¥ " + yen, x + 8, y + 25, 0xFFFFD46A, false);
        graphics.drawString(minecraft.font, "G  MENU", x + width - 58, y + 25, 0xFF8EA5BE, false);
    }
}
