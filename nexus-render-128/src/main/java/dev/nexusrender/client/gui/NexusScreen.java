package dev.nexusrender.client.gui;

import dev.nexusrender.client.ClientState;
import dev.nexusrender.config.ClientConfig;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public final class NexusScreen extends Screen {
    public NexusScreen() {
        super(Component.translatable("screen.nexus_render.title"));
    }

    @Override
    protected void init() {
        int center = width / 2;
        int top = height / 4;
        addRenderableWidget(Button.builder(hudLabel(), button -> {
            ClientState.hudVisible = !ClientState.hudVisible;
            button.setMessage(hudLabel());
        }).bounds(center - 105, top, 210, 20).build());
        addRenderableWidget(Button.builder(cullingLabel(), button -> {
            ClientConfig.ENTITY_CULLING.set(!ClientConfig.ENTITY_CULLING.get());
            button.setMessage(cullingLabel());
        }).bounds(center - 105, top + 26, 210, 20).build());
        addRenderableWidget(Button.builder(profileLabel(), button -> {
            ClientState.nextProfile();
            button.setMessage(profileLabel());
        }).bounds(center - 105, top + 52, 210, 20).build());
        addRenderableWidget(Button.builder(Component.translatable("screen.nexus_render.done"), button -> onClose())
                .bounds(center - 105, top + 88, 210, 20).build());
    }

    private Component hudLabel() {
        return Component.literal("HUD: " + (ClientState.hudVisible ? "ON" : "OFF"));
    }

    private Component cullingLabel() {
        return Component.literal("Entity culling: " + (ClientConfig.ENTITY_CULLING.get() ? "ON" : "OFF"));
    }

    private Component profileLabel() {
        return Component.literal("Profile: " + ClientState.profileName());
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        renderBackground(graphics);
        graphics.drawCenteredString(font, title, width / 2, height / 4 - 28, 0xFF65D7FF);
        graphics.drawCenteredString(font, Component.literal("Adaptive diagnostics and client-side controls"),
                width / 2, height / 4 - 12, 0xFFE8F4FF);
        super.render(graphics, mouseX, mouseY, partialTick);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
