package br.com.japa.calamity.client;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;

import java.util.Map;

public final class BossPortraitAtlas {
    public static final int CELL_SIZE = 64;
    public static final int ATLAS_WIDTH = 256;
    public static final int ATLAS_HEIGHT = 192;
    public static final ResourceLocation TEXTURE =
            new ResourceLocation("calamity", "textures/gui/boss_portraits.png");

    private static final Map<String, Integer> INDEX = Map.ofEntries(
            Map.entry("hanami", 0), Map.entry("jogo", 1),
            Map.entry("naoya_zenin", 2), Map.entry("ogi_zenin", 3),
            Map.entry("choso", 4), Map.entry("toji_fushiguro", 5),
            Map.entry("mammoth_curse", 6), Map.entry("reaper_mantis", 7),
            Map.entry("spider_mother", 8), Map.entry("frost_sovereign", 9),
            Map.entry("giant_centipede", 10), Map.entry("ditch_crawler", 11)
    );

    private BossPortraitAtlas() {
    }

    public static boolean hasPortrait(String bossId) {
        return INDEX.containsKey(bossId);
    }

    public static void blitPortrait(GuiGraphics graphics, String bossId,
                                    int x, int y, int size) {
        Integer index = INDEX.get(bossId);
        if (index == null) return;
        int u = (index % 4) * CELL_SIZE;
        int v = (index / 4) * CELL_SIZE;
        graphics.blit(TEXTURE, x, y, u, v, size, size, ATLAS_WIDTH, ATLAS_HEIGHT);
    }
}
