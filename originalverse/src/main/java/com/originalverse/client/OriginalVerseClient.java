package com.originalverse.client;

import com.originalverse.OriginalVerse;
import com.originalverse.client.screen.CharacterCreationScreen;
import com.originalverse.combat.CombatAction;
import com.originalverse.network.NetworkHandler;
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
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import com.mojang.blaze3d.platform.InputConstants;
import org.lwjgl.glfw.GLFW;

@Mod.EventBusSubscriber(modid = OriginalVerse.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class OriginalVerseClient {
    public static final KeyMapping OPEN_CHARACTER = key("key.originalverse.open_character", GLFW.GLFW_KEY_K);
    public static final KeyMapping TOGGLE_HUD = key("key.originalverse.toggle_hud", GLFW.GLFW_KEY_J);
    public static final KeyMapping TECHNIQUE_ONE = key("key.originalverse.technique_one", GLFW.GLFW_KEY_R);
    public static final KeyMapping TECHNIQUE_TWO = key("key.originalverse.technique_two", GLFW.GLFW_KEY_F);
    public static final KeyMapping TECHNIQUE_THREE = key("key.originalverse.technique_three", GLFW.GLFW_KEY_V);
    public static final KeyMapping AWAKENING = key("key.originalverse.awakening", GLFW.GLFW_KEY_G);
    public static final KeyMapping GUARD = key("key.originalverse.guard", GLFW.GLFW_KEY_C);
    public static final KeyMapping DASH = key("key.originalverse.dash", GLFW.GLFW_KEY_X);

    private static boolean hudVisible = true;
    private static final int BUTTON_SIZE = 36;
    private static final int BUTTON_GAP = 4;

    private OriginalVerseClient() { }

    private static KeyMapping key(String translation, int keyCode) {
        return new KeyMapping(translation, KeyConflictContext.IN_GAME,
                InputConstants.Type.KEYSYM, keyCode, "key.categories.originalverse");
    }

    @SubscribeEvent
    public static void registerKeys(RegisterKeyMappingsEvent event) {
        event.register(OPEN_CHARACTER);
        event.register(TOGGLE_HUD);
        event.register(TECHNIQUE_ONE);
        event.register(TECHNIQUE_TWO);
        event.register(TECHNIQUE_THREE);
        event.register(AWAKENING);
        event.register(GUARD);
        event.register(DASH);
    }

    @SubscribeEvent
    public static void registerOverlays(RegisterGuiOverlaysEvent event) {
        event.registerAbove(VanillaGuiOverlay.HOTBAR.id(), "originalverse_hud",
                (gui, graphics, partialTick, screenWidth, screenHeight) -> renderHud(graphics, screenWidth, screenHeight));
    }

    private static void renderHud(GuiGraphics graphics, int screenWidth, int screenHeight) {
        Minecraft minecraft = Minecraft.getInstance();
        if (!hudVisible || minecraft.options.hideGui || minecraft.player == null) return;

        int x = 8;
        int y = 8;
        graphics.fill(x, y, x + 184, y + 52, 0xC9101725);
        graphics.fill(x, y, x + 2, y + 52, 0xFF55D6C2);
        graphics.drawString(minecraft.font, Component.literal("ORIGINALVERSE"), x + 8, y + 4, 0xFFEAF5FF, false);
        graphics.drawString(minecraft.font, Component.literal("K  " + I18n.get("hud.originalverse.open")),
                x + 8, y + 15, 0xFF9DB7D2, false);
        String disciplineLabel = ClientCombatData.disciplineId.toUpperCase(java.util.Locale.ROOT).replace("_", " ");
        String status = ClientCombatData.awakened ? "AWAKENED " + ((ClientCombatData.awakeningTicks + 19) / 20) + "s" : disciplineLabel + " M" + ClientCombatData.masteryLevel;
        graphics.drawString(minecraft.font, Component.literal(status),
                x + 8, y + 25, ClientCombatData.awakened ? 0xFFFFD18A : 0xFFB5C9DF, false);
        drawBar(graphics, x + 8, y + 35, 112, 5, ClientCombatData.energy, ClientCombatData.maxEnergy, 0xFF42C9C4);
        drawBar(graphics, x + 8, y + 44, 112, 4, ClientCombatData.stamina, ClientCombatData.maxStamina, 0xFFE1B85B);
        graphics.drawString(minecraft.font, Component.literal(ClientCombatData.energy + "/" + ClientCombatData.maxEnergy),
                x + 124, y + 33, 0xFFBDEFEA, false);
        graphics.drawString(minecraft.font, Component.literal(ClientCombatData.combo > 1 ? "COMBO x" + ClientCombatData.combo : ""),
                x + 124, y + 42, 0xFFFFD48A, false);

        int columns = 3;
        int bx = screenWidth - (BUTTON_SIZE * columns + BUTTON_GAP * (columns - 1)) - 10;
        int by = screenHeight - (BUTTON_SIZE * 2 + BUTTON_GAP) - 38;
        drawActionButton(graphics, bx, by, "R", "I", false);
        drawActionButton(graphics, bx + BUTTON_SIZE + BUTTON_GAP, by, "F", "II", false);
        drawActionButton(graphics, bx + (BUTTON_SIZE + BUTTON_GAP) * 2, by, "V", "III", false);
        drawActionButton(graphics, bx, by + BUTTON_SIZE + BUTTON_GAP, "G", "AWK", ClientCombatData.awakened);
        drawActionButton(graphics, bx + BUTTON_SIZE + BUTTON_GAP, by + BUTTON_SIZE + BUTTON_GAP,
                "C", "DEF", ClientCombatData.guarding);
        drawActionButton(graphics, bx + (BUTTON_SIZE + BUTTON_GAP) * 2, by + BUTTON_SIZE + BUTTON_GAP,
                "X", "DASH", false);
    }

    private static void drawBar(GuiGraphics graphics, int x, int y, int width, int height, int value, int max, int color) {
        graphics.fill(x, y, x + width, y + height, 0xFF303C4A);
        int filled = (int) (width * Math.max(0, Math.min(1.0, (double) value / Math.max(1, max))));
        graphics.fill(x, y, x + filled, y + height, color);
    }

    private static void drawActionButton(GuiGraphics graphics, int x, int y, String key, String label, boolean active) {
        graphics.fill(x, y, x + BUTTON_SIZE, y + BUTTON_SIZE, active ? 0xE04B827C : 0xD9142232);
        graphics.fill(x, y, x + BUTTON_SIZE, y + 2, active ? 0xFF9BF0D9 : 0xFF52718C);
        graphics.drawCenteredString(Minecraft.getInstance().font, Component.literal(key), x + BUTTON_SIZE / 2, y + 5, 0xFFFFFFFF);
        graphics.drawCenteredString(Minecraft.getInstance().font, Component.literal(label), x + BUTTON_SIZE / 2, y + 20, 0xFFBBD0E1);
    }

    @Mod.EventBusSubscriber(modid = OriginalVerse.MOD_ID, value = Dist.CLIENT)
    public static final class ForgeEvents {
        private ForgeEvents() { }

        @SubscribeEvent
        public static void onClientTick(TickEvent.ClientTickEvent event) {
            if (event.phase != TickEvent.Phase.END) return;
            Minecraft minecraft = Minecraft.getInstance();
            if (minecraft.player == null || minecraft.screen != null) return;
            while (OPEN_CHARACTER.consumeClick()) minecraft.setScreen(new CharacterCreationScreen());
            while (TOGGLE_HUD.consumeClick()) hudVisible = !hudVisible;
            while (TECHNIQUE_ONE.consumeClick()) NetworkHandler.sendAction(CombatAction.TECHNIQUE_ONE);
            while (TECHNIQUE_TWO.consumeClick()) NetworkHandler.sendAction(CombatAction.TECHNIQUE_TWO);
            while (TECHNIQUE_THREE.consumeClick()) NetworkHandler.sendAction(CombatAction.TECHNIQUE_THREE);
            while (AWAKENING.consumeClick()) NetworkHandler.sendAction(CombatAction.AWAKENING);
            while (GUARD.consumeClick()) NetworkHandler.sendAction(CombatAction.GUARD_TOGGLE);
            while (DASH.consumeClick()) NetworkHandler.sendAction(CombatAction.DASH);
        }

        @SubscribeEvent
        public static void onHudTouch(InputEvent.MouseButton.Pre event) {
            if (event.getAction() != GLFW.GLFW_PRESS || event.getButton() != GLFW.GLFW_MOUSE_BUTTON_LEFT) return;
            Minecraft minecraft = Minecraft.getInstance();
            if (minecraft.player == null || minecraft.screen != null || minecraft.options.hideGui || !hudVisible) return;
            int guiWidth = minecraft.getWindow().getGuiScaledWidth();
            int guiHeight = minecraft.getWindow().getGuiScaledHeight();
            int mouseX = (int) (minecraft.mouseHandler.xpos() * guiWidth / minecraft.getWindow().getScreenWidth());
            int mouseY = (int) (minecraft.mouseHandler.ypos() * guiHeight / minecraft.getWindow().getScreenHeight());
            int bx = guiWidth - (BUTTON_SIZE * 3 + BUTTON_GAP * 2) - 10;
            int by = guiHeight - (BUTTON_SIZE * 2 + BUTTON_GAP) - 38;
            if (inside(mouseX, mouseY, bx, by)) {
                NetworkHandler.sendAction(CombatAction.TECHNIQUE_ONE);
                event.setCanceled(true);
            } else if (inside(mouseX, mouseY, bx + BUTTON_SIZE + BUTTON_GAP, by)) {
                NetworkHandler.sendAction(CombatAction.TECHNIQUE_TWO);
                event.setCanceled(true);
            } else if (inside(mouseX, mouseY, bx + (BUTTON_SIZE + BUTTON_GAP) * 2, by)) {
                NetworkHandler.sendAction(CombatAction.TECHNIQUE_THREE);
                event.setCanceled(true);
            } else if (inside(mouseX, mouseY, bx, by + BUTTON_SIZE + BUTTON_GAP)) {
                NetworkHandler.sendAction(CombatAction.AWAKENING);
                event.setCanceled(true);
            } else if (inside(mouseX, mouseY, bx + BUTTON_SIZE + BUTTON_GAP, by + BUTTON_SIZE + BUTTON_GAP)) {
                NetworkHandler.sendAction(CombatAction.GUARD_TOGGLE);
                event.setCanceled(true);
            } else if (inside(mouseX, mouseY, bx + (BUTTON_SIZE + BUTTON_GAP) * 2, by + BUTTON_SIZE + BUTTON_GAP)) {
                NetworkHandler.sendAction(CombatAction.DASH);
                event.setCanceled(true);
            }
        }

        private static boolean inside(int x, int y, int left, int top) {
            return x >= left && x <= left + BUTTON_SIZE && y >= top && y <= top + BUTTON_SIZE;
        }
    }
}
