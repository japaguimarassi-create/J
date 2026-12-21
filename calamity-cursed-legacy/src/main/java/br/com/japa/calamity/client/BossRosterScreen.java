package br.com.japa.calamity.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.List;

public final class BossRosterScreen extends Screen {
    private record Boss(String id, String translationKey) {
    }

    private static final List<Boss> BOSSES = List.of(
            new Boss("hanami", "boss.calamity.hanami"),
            new Boss("jogo", "boss.calamity.jogo"),
            new Boss("naoya_zenin", "boss.calamity.naoya_zenin"),
            new Boss("ogi_zenin", "boss.calamity.ogi_zenin"),
            new Boss("choso", "boss.calamity.choso"),
            new Boss("toji_fushiguro", "boss.calamity.toji_fushiguro"),
            new Boss("mammoth_curse", "boss.calamity.mammoth_curse"),
            new Boss("reaper_mantis", "boss.calamity.reaper_mantis"),
            new Boss("spider_mother", "boss.calamity.spider_mother"),
            new Boss("frost_sovereign", "boss.calamity.frost_sovereign"),
            new Boss("giant_centipede", "boss.calamity.giant_centipede"),
            new Boss("ditch_crawler", "boss.calamity.ditch_crawler")
    );

    private static final int DESIGN_WIDTH = 640;
    private static final int DESIGN_HEIGHT = 380;
    private float scale;
    private int left;
    private int top;

    public BossRosterScreen() {
        super(Component.translatable("screen.calamity.boss_roster"));
    }

    @Override
    protected void init() {
        scale = Math.min(1.0F, Math.min((this.width - 16F) / DESIGN_WIDTH,
                (this.height - 16F) / DESIGN_HEIGHT));
        scale = Math.max(0.42F, scale);
        int renderedWidth = Math.round(DESIGN_WIDTH * scale);
        int renderedHeight = Math.round(DESIGN_HEIGHT * scale);
        left = (this.width - renderedWidth) / 2;
        top = (this.height - renderedHeight) / 2;

        int buttonWidth = Math.max(48, Math.round(72 * scale));
        int buttonHeight = Math.max(14, Math.round(20 * scale));
        addRenderableWidget(Button.builder(Component.translatable("gui.back"),
                        button -> Minecraft.getInstance().setScreen(new CursedHudScreen()))
                .bounds(left + renderedWidth - buttonWidth - 8, top + 4,
                        buttonWidth, buttonHeight).build());
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        renderBackground(graphics);
        graphics.pose().pushPose();
        graphics.pose().translate(left, top, 0);
        graphics.pose().scale(scale, scale, 1.0F);

        graphics.blit(VisualAssetAtlas.panel("boss_roster"), 0, 0,
                0, 0, DESIGN_WIDTH, DESIGN_HEIGHT, 960, 540);
        graphics.drawString(font, Component.translatable("screen.calamity.boss_roster"),
                18, 18, 0xFFF0F4FF, false);
        graphics.drawString(font, Component.translatable("screen.calamity.boss_roster.subtitle"),
                18, 31, 0xFF9DB2D1, false);

        int cardWidth = 148;
        int cardHeight = 96;
        int gapX = 7;
        int gapY = 7;
        int startX = 12;
        int startY = 48;

        for (int i = 0; i < BOSSES.size(); i++) {
            Boss boss = BOSSES.get(i);
            int column = i % 4;
            int row = i / 4;
            int x = startX + column * (cardWidth + gapX);
            int y = startY + row * (cardHeight + gapY);

            boolean hovered = mouseX >= left + x * scale && mouseX < left + (x + cardWidth) * scale
                    && mouseY >= top + y * scale && mouseY < top + (y + cardHeight) * scale;
            int fill = hovered ? 0xE02A3450 : 0xD8111A2C;
            graphics.fill(x, y, x + cardWidth, y + cardHeight, fill);
            graphics.fill(x, y, x + cardWidth, y + 2, hovered ? 0xFFB68BFF : 0xFF456A9B);
            graphics.fill(x, y + cardHeight - 1, x + cardWidth, y + cardHeight, 0xFF34435F);
            BossPortraitAtlas.blitPortrait(graphics, boss.id(), x + 6, y + 17, 62);
            graphics.drawString(font, Component.translatable(boss.translationKey()),
                    x + 74, y + 29, 0xFFE8EEFA, false);
            graphics.drawString(font, Component.translatable("screen.calamity.boss_roster.portrait"),
                    x + 74, y + 43, 0xFF829AB8, false);
        }

        graphics.pose().popPose();
        super.render(graphics, mouseX, mouseY, partialTick);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
