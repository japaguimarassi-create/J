package br.com.japa.calamity.client;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;

import java.util.Map;

public final class VisualAssetAtlas {
    public static final ResourceLocation ICONS =
            new ResourceLocation("calamity", "textures/gui/reference_icons.png");

    private static final Map<String, Integer> ICON_INDEX = Map.ofEntries(
            Map.entry("clans/no_lineage", 0), Map.entry("clans/fujiwara", 1),
            Map.entry("clans/sugawara", 2), Map.entry("clans/okkotsu", 3),
            Map.entry("clans/itadori", 4), Map.entry("clans/kugisaki", 5),
            Map.entry("clans/fushiguro", 6), Map.entry("clans/gojo", 7),
            Map.entry("clans/zenin", 8), Map.entry("clans/kamo", 9),
            Map.entry("paths/sorcerer", 10), Map.entry("paths/barely_any_cursed_energy", 11),
            Map.entry("paths/overwhelming_cursed_energy", 12), Map.entry("paths/no_cursed_energy", 13),
            Map.entry("flaws/ravenous", 14), Map.entry("flaws/slow_learner", 15),
            Map.entry("flaws/short_winded", 16), Map.entry("flaws/frail", 17),
            Map.entry("flaws/sluggish", 18), Map.entry("flaws/shallow_well", 19),
            Map.entry("flaws/glass_jaw", 20), Map.entry("flaws/sparkless", 21),
            Map.entry("traits/six_eyes", 22), Map.entry("traits/sukuna_vessel", 23),
            Map.entry("traits/chosen_by_the_sparks", 24), Map.entry("traits/unmatched_prodigy", 25),
            Map.entry("traits/soul_perception", 26),
            Map.entry("perks/iron_body", 27), Map.entry("perks/tireless", 28),
            Map.entry("perks/last_stand", 29),
            Map.entry("keystones/black_flash_adept", 30), Map.entry("keystones/haemorrhage", 31),
            Map.entry("keystones/sky_juggler", 32), Map.entry("keystones/glass_cannon", 33),
            Map.entry("keystones/riposte", 34), Map.entry("keystones/afterimage", 35),
            Map.entry("keystones/pack_leader", 36), Map.entry("keystones/gravity_well", 37),
            Map.entry("skills/start", 38), Map.entry("skills/predators_stride", 36),
            Map.entry("skills/tool_master", 34), Map.entry("skills/nothing_to_read", 22),
            Map.entry("skills/thick_hide", 27), Map.entry("skills/flesh_mends", 26),
            Map.entry("skills/barrier_breaker", 33), Map.entry("skills/sorcerer_killer", 34),
            Map.entry("skills/walk_out", 39), Map.entry("skills/barrier_crash", 30),
            Map.entry("skills/null_body", 23), Map.entry("skills/rush", 32),
            Map.entry("skills/hook_shot", 34), Map.entry("skills/upkick", 4),
            Map.entry("skills/triple_kick", 5), Map.entry("skills/axe_kick", 5),
            Map.entry("skills/bullet_barrage", 11), Map.entry("skills/divergent_fist", 4),
            Map.entry("skills/flurry", 1), Map.entry("skills/drop_kick", 30),
            Map.entry("skills/clean_read", 22), Map.entry("skills/iron_guard", 27),
            Map.entry("skills/counter_kick", 34), Map.entry("skills/perfect_read", 22),
            Map.entry("skills/kip_up", 32), Map.entry("skills/ghost_step", 35),
            Map.entry("skills/unbroken", 27),
            Map.entry("life/infinite_lives", 7), Map.entry("life/permadeath", 23),
            Map.entry("sides/jujutsu_sorcerer", 10), Map.entry("sides/curse_user", 8),
            Map.entry("inventory/weapons", 34), Map.entry("inventory/clothes", 27),
            Map.entry("inventory/accessories", 0), Map.entry("inventory/consumables", 9),
            Map.entry("inventory/materials", 33), Map.entry("inventory/valuables", 3),
            Map.entry("inventory/rika_storage", 35), Map.entry("inventory/crafting", 5),
            Map.entry("inventory/storage", 15), Map.entry("inventory/spirit_core", 12),
            Map.entry("inventory/special_grade_fragment", 33),
            Map.entry("world/shrine", 39), Map.entry("world/weapon_shop", 5),
            Map.entry("world/tailor", 15), Map.entry("world/bathhouse", 19),
            Map.entry("world/black_market", 3), Map.entry("world/jujutsu_tech", 15),
            Map.entry("world/cursed_ground", 30), Map.entry("world/veil", 22),
            Map.entry("world/boss", 23), Map.entry("world/raid", 1),
            Map.entry("world/cold_camp", 29), Map.entry("world/shrine_travel", 39),
            Map.entry("bosses/hanami", 40), Map.entry("bosses/jogo", 41),
            Map.entry("bosses/naoya_zenin", 42), Map.entry("bosses/ogi_zenin", 43),
            Map.entry("bosses/choso", 44), Map.entry("bosses/toji_fushiguro", 45),
            Map.entry("bosses/mammoth_curse", 46), Map.entry("bosses/reaper_mantis", 47),
            Map.entry("bosses/spider_mother", 48), Map.entry("bosses/frost_sovereign", 49),
            Map.entry("bosses/giant_centipede", 50), Map.entry("bosses/ditch_crawler", 51),
            Map.entry("domains/malevolent_shrine", 52), Map.entry("domains/unlimited_void", 53),
            Map.entry("domains/mutual_authentic_love", 54), Map.entry("domains/time_cell_palace", 55),
            Map.entry("domains/disaster_flames_domain", 56), Map.entry("domains/ten_shadows_domain", 57)
    );

    private VisualAssetAtlas() {
    }

    public static boolean hasIcon(String group, String id) {
        return ICON_INDEX.containsKey(group + "/" + id);
    }

    public static void blitIcon(GuiGraphics graphics, String group, String id,
                                int x, int y, int size) {
        Integer index = ICON_INDEX.get(group + "/" + id);
        if (index == null) {
            return;
        }
        int u = (index % 8) * 16;
        int v = (index / 8) * 16;
        graphics.blit(ICONS, x, y, u, v, size, size, 128, 128);
    }

    public static ResourceLocation panel(String panelId) {
        return new ResourceLocation("calamity", "textures/gui/panels/" + panelId + ".png");
    }

    public static void blitPanel(GuiGraphics graphics, String panelId,
                                 int x, int y, int width, int height,
                                 int textureWidth, int textureHeight) {
        graphics.blit(panel(panelId), x, y, 0, 0, width, height, textureWidth, textureHeight);
    }
}
