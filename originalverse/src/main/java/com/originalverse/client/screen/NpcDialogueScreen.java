package com.originalverse.client.screen;

import com.originalverse.network.NetworkHandler;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.List;
import java.util.Map;

public final class NpcDialogueScreen extends Screen {
    private static final Map<String, String> LABELS = Map.of(
            "talk", "Conversar",
            "train", "Treinar",
            "contract", "Pegar contrato",
            "trade", "Comerciar",
            "heal", "Receber cura",
            "guide", "Orientações",
            "trial", "Iniciar desafio"
    );
    private final int entityId;
    private final String npcId;
    private final List<String> options;

    public NpcDialogueScreen(int entityId, String npcId, List<String> options) {
        super(Component.translatable("screen.originalverse.npc.title"));
        this.entityId = entityId;
        this.npcId = npcId;
        this.options = List.copyOf(options);
    }

    @Override
    protected void init() {
        int width = 220;
        int buttonHeight = 22;
        int left = (this.width - width) / 2;
        int top = (this.height - (options.size() * 27 + 54)) / 2;
        for (int i = 0; i < options.size(); i++) {
            String action = options.get(i);
            String label = LABELS.getOrDefault(action, action);
            addRenderableWidget(Button.builder(Component.literal(label), button -> {
                NetworkHandler.sendNpcAction(entityId, action);
                onClose();
            }).bounds(left, top + 32 + i * 27, width, buttonHeight).build());
        }
        addRenderableWidget(Button.builder(Component.translatable("screen.originalverse.cancel"), button -> onClose())
                .bounds(left, top + 35 + options.size() * 27, width, buttonHeight).build());
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        renderBackground(graphics);
        int width = 250;
        int height = options.size() * 27 + 83;
        int left = (this.width - width) / 2;
        int top = (this.height - height) / 2;
        graphics.fill(left, top, left + width, top + height, 0xE9141D2B);
        graphics.fill(left, top, left + width, top + 2, 0xFF55D6C2);
        graphics.drawCenteredString(font, Component.literal("OriginalVerse • " + npcId.replace('_', ' ')),
                this.width / 2, top + 10, 0xFFEAF5FF);
        graphics.drawCenteredString(font, Component.translatable("screen.originalverse.npc.prompt"),
                this.width / 2, top + 23, 0xFF9DB7D2);
        super.render(graphics, mouseX, mouseY, partialTick);
    }

    @Override
    public boolean isPauseScreen() { return false; }
}
