package br.com.japa.calamity.client;

import br.com.japa.calamity.network.VowNetwork;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public final class CursedHudScreen extends Screen {
    private int panelLeft;
    private int panelTop;

    public CursedHudScreen() {
        super(Component.literal("Cursed Legacy"));
    }

    @Override
    protected void init() {
        panelLeft = (this.width - 420) / 2;
        panelTop = (this.height - 250) / 2;
        VowNetwork.requestProfile();

        addRenderableWidget(Button.builder(Component.literal("VOTOS VINCULANTES"), button ->
                Minecraft.getInstance().setScreen(new BindingVowScreen(this)))
                .bounds(panelLeft + 60, panelTop + 166, 300, 28).build());

        addRenderableWidget(Button.builder(Component.literal("ATUALIZAR PERFIL"), button ->
                VowNetwork.requestProfile())
                .bounds(panelLeft + 60, panelTop + 198, 145, 20).build());

        addRenderableWidget(Button.builder(Component.literal("FECHAR"), button ->
                Minecraft.getInstance().setScreen(null))
                .bounds(panelLeft + 215, panelTop + 198, 145, 20).build());
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        renderBackground(graphics);
        graphics.fill(panelLeft, panelTop, panelLeft + 420, panelTop + 250, 0xF20B1222);
        graphics.fill(panelLeft, panelTop, panelLeft + 420, panelTop + 3, 0xFF42C5E8);
        graphics.drawString(font, "CURSED LEGACY", panelLeft + 22, panelTop + 16, 0xFFECF7FF, false);
        graphics.drawString(font, "CENTRAL COMBAT INTERFACE", panelLeft + 22, panelTop + 31, 0xFF7F9AB4, false);
        graphics.fill(panelLeft + 22, panelTop + 48, panelLeft + 398, panelTop + 49, 0xFF31445D);

        if (ClientHudState.isLoaded()) {
            drawStat(graphics, "YEN", "¥ " + ClientHudState.getLong("yen"), panelLeft + 24, panelTop + 68, 0xFFFFD46A);
            drawStat(graphics, "ENERGIA AMALDIÇOADA",
                    ClientHudState.getLong("ce") + " / " + ClientHudState.getLong("max_ce"),
                    panelLeft + 222, panelTop + 68, 0xFF65D8F1);
            drawStat(graphics, "OUTPUT", ClientHudState.getLong("output") + "%",
                    panelLeft + 24, panelTop + 112, 0xFFB7C7FF);
            drawStat(graphics, "VOW LINKS", ClientHudState.getLong("links") + " / 12",
                    panelLeft + 222, panelTop + 112, 0xFFFFC46B);
            graphics.drawString(font, "TÉCNICA: " + safe(ClientHudState.getString("technique")),
                    panelLeft + 24, panelTop + 148, 0xFFB7C7D8, false);
        } else {
            graphics.drawString(font, "Sincronizando perfil com o servidor...", panelLeft + 24,
                    panelTop + 82, 0xFFB7C7D8, false);
        }

        graphics.drawString(font, ClientHudState.getStatus(), panelLeft + 22, panelTop + 232,
                0xFF8EA5BE, false);
        super.render(graphics, mouseX, mouseY, partialTick);
    }

    private void drawStat(GuiGraphics graphics, String title, String value, int x, int y, int color) {
        graphics.drawString(font, title, x, y, 0xFF8098B4, false);
        graphics.drawString(font, value, x, y + 15, color, false);
    }

    private String safe(String value) {
        return value == null || value.isBlank() ? "Não definida" : value;
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
