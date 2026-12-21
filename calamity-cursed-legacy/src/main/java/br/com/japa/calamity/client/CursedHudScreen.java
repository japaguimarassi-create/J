package br.com.japa.calamity.client;

import br.com.japa.calamity.network.VowNetwork;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

import java.util.Locale;
import java.util.Set;

public final class CursedHudScreen extends Screen {
    private static final ResourceLocation PANEL = texture("gui/panels/central_hud.png");
    private static final Set<String> TECHNIQUES = Set.of(
            "inverse", "cursed_energy_discharge", "boogie_woogie", "disaster_flames",
            "blood_manipulation", "projection_sorcery", "technique_extinguishment",
            "cursed_spirit_manipulation", "copy_rika", "ten_shadows", "limitless", "shrine"
    );
    private int panelLeft;
    private int panelTop;

    public CursedHudScreen() {
        super(Component.literal("Cursed Legacy"));
    }

    private static ResourceLocation texture(String path) {
        return new ResourceLocation("calamity", "textures/" + path);
    }

    @Override
    protected void init() {
        panelLeft = (this.width - 420) / 2;
        panelTop = (this.height - 250) / 2;
        VowNetwork.requestProfile();

        addRenderableWidget(Button.builder(Component.translatable("screen.calamity.open_vows"), button ->
                Minecraft.getInstance().setScreen(new BindingVowScreen(this)))
                .bounds(panelLeft + 60, panelTop + 166, 145, 28).build());

        addRenderableWidget(Button.builder(Component.translatable("screen.calamity.open_bosses"), button ->
                Minecraft.getInstance().setScreen(new BossRosterScreen()))
                .bounds(panelLeft + 215, panelTop + 166, 145, 28).build());

        addRenderableWidget(Button.builder(Component.translatable("screen.calamity.refresh_profile"), button ->
                VowNetwork.requestProfile())
                .bounds(panelLeft + 60, panelTop + 198, 145, 20).build());

        addRenderableWidget(Button.builder(Component.translatable("gui.close"), button ->
                Minecraft.getInstance().setScreen(null))
                .bounds(panelLeft + 215, panelTop + 198, 145, 20).build());
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        renderBackground(graphics);
        graphics.blit(PANEL, panelLeft, panelTop, 0, 0, 420, 250, 420, 250);
        graphics.drawString(font, "CURSED LEGACY", panelLeft + 22, panelTop + 16, 0xFFECF7FF, false);
        graphics.drawString(font, "CENTRAL COMBAT INTERFACE", panelLeft + 22, panelTop + 31, 0xFF7F9AB4, false);

        if (ClientHudState.isLoaded()) {
            drawStat(graphics, "YEN", "¥ " + ClientHudState.getLong("yen"),
                    panelLeft + 24, panelTop + 68, 0xFFFFD46A, "yen");
            drawStat(graphics, "ENERGIA AMALDIÇOADA",
                    ClientHudState.getLong("ce") + " / " + ClientHudState.getLong("max_ce"),
                    panelLeft + 222, panelTop + 68, 0xFF65D8F1, "cursed_energy");
            drawStat(graphics, "OUTPUT", ClientHudState.getLong("output") + "%",
                    panelLeft + 24, panelTop + 112, 0xFFB7C7FF, "output");
            drawStat(graphics, "VOW LINKS", ClientHudState.getLong("links") + " / 12",
                    panelLeft + 222, panelTop + 112, 0xFFFFC46B, "vow_links");
            graphics.drawString(font, "TÉCNICA: " + safe(ClientHudState.getString("technique")),
                    panelLeft + 24, panelTop + 148, 0xFFB7C7D8, false);
            drawTechniqueIcon(graphics);
        } else {
            graphics.drawString(font, "Sincronizando perfil com o servidor...", panelLeft + 24,
                    panelTop + 82, 0xFFB7C7D8, false);
        }

        graphics.drawString(font, ClientHudState.getStatus(), panelLeft + 22, panelTop + 232,
                0xFF8EA5BE, false);
        super.render(graphics, mouseX, mouseY, partialTick);
    }

    private void drawStat(GuiGraphics graphics, String title, String value, int x, int y,
                          int color, String icon) {
        graphics.blit(texture("gui/status/" + icon + ".png"), x, y - 3,
                0, 0, 16, 16, 32, 32);
        graphics.drawString(font, title, x + 21, y, 0xFF8098B4, false);
        graphics.drawString(font, value, x + 21, y + 15, color, false);
    }

    private void drawTechniqueIcon(GuiGraphics graphics) {
        String id = safe(ClientHudState.getString("technique")).toLowerCase(Locale.ROOT)
                .trim().replace(' ', '_').replace('-', '_');
        if (id.equals("cursed_technique_extinguishment")) id = "technique_extinguishment";
        if (id.equals("curse_manipulation")) id = "cursed_spirit_manipulation";
        if (id.equals("copy")) id = "copy_rika";
        if (id.equals("cursed_energy_beam")) id = "cursed_energy_discharge";
        if (TECHNIQUES.contains(id)) {
            graphics.blit(texture("gui/techniques/" + id + ".png"),
                    panelLeft + 365, panelTop + 13, 0, 0, 32, 32, 64, 64);
        }
    }

    private String safe(String value) {
        return value == null || value.isBlank() ? "Não definida" : value;
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
