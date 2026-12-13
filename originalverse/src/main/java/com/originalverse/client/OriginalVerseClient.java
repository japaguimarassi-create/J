package com.originalverse.client;

import com.originalverse.OriginalVerse;
import com.originalverse.client.screen.CharacterCreationScreen;
import net.minecraft.client.Minecraft;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.network.chat.Component;
import net.minecraftforge.client.event.RegisterGuiOverlaysEvent;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.client.settings.KeyConflictContext;
import net.minecraftforge.client.gui.overlay.VanillaGuiOverlay;
import net.minecraftforge.client.event.InputEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import com.mojang.blaze3d.platform.InputConstants;
import org.lwjgl.glfw.GLFW;

@Mod.EventBusSubscriber(modid = OriginalVerse.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class OriginalVerseClient {
    public static final KeyMapping OPEN_CHARACTER = new KeyMapping(
            "key.originalverse.open_character", KeyConflictContext.IN_GAME,
            InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_K, "key.categories.originalverse");
    public static final KeyMapping TOGGLE_HUD = new KeyMapping(
            "key.originalverse.toggle_hud", KeyConflictContext.IN_GAME,
            InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_J, "key.categories.originalverse");

    private static boolean hudVisible = true;

    private OriginalVerseClient() { }

    @SubscribeEvent
    public static void registerKeys(RegisterKeyMappingsEvent event) {
        event.register(OPEN_CHARACTER);
        event.register(TOGGLE_HUD);
    }

    @SubscribeEvent
    public static void registerOverlays(RegisterGuiOverlaysEvent event) {
        event.registerAbove(VanillaGuiOverlay.HOTBAR.id(), "originalverse_hud",
                (gui, graphics, partialTick, screenWidth, screenHeight) -> renderHud(graphics));
    }

    private static void renderHud(GuiGraphics graphics) {
        Minecraft minecraft = Minecraft.getInstance();
        if (!hudVisible || minecraft.options.hideGui || minecraft.player == null) return;

        int x = 8;
        int y = 8;
        graphics.fill(x, y, x + 154, y + 24, 0xB9101725);
        graphics.fill(x, y, x + 2, y + 24, 0xFF55D6C2);
        graphics.drawString(minecraft.font, Component.literal("ORIGINALVERSE"), x + 8, y + 4,
                0xFFEAF5FF, false);
        graphics.drawString(minecraft.font, Component.literal("K  " + I18n.get("hud.originalverse.open")),
                x + 8, y + 14, 0xFF9DB7D2, false);
    }

    @Mod.EventBusSubscriber(modid = OriginalVerse.MOD_ID, value = Dist.CLIENT)
    public static final class ForgeEvents {
        private ForgeEvents() { }

        @SubscribeEvent
        public static void onKeyInput(InputEvent.Key event) {
            Minecraft minecraft = Minecraft.getInstance();
            while (OPEN_CHARACTER.consumeClick()) {
                if (minecraft.player != null && minecraft.screen == null) {
                    minecraft.setScreen(new CharacterCreationScreen());
                }
            }
            while (TOGGLE_HUD.consumeClick()) {
                hudVisible = !hudVisible;
            }
        }
    }
}
