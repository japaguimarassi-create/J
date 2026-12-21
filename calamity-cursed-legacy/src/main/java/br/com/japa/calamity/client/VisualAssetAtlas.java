package br.com.japa.calamity.client;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;

import java.util.Map;

public final class VisualAssetAtlas {
    public static final int ICON_SIZE = 32;
    public static final int ICON_ATLAS_SIZE = 256;
    public static final int ICON_COUNT = 59;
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
            Map.entry("traits/soul_perception", 26), Map.entry("perks/iron_body", 27),
            Map.entry("perks/tireless", 28), Map.entry("perks/last_stand", 29),
            Map.entry("keystones/black_flash_adept", 30), Map.entry("keystones/haemorrhage", 31),
            Map.entry("keystones/sky_juggler", 32), Map.entry("keystones/glass_cannon", 33),
            Map.entry("keystones/riposte", 34), Map.entry("keystones/afterimage", 35),
            Map.entry("keystones/pack_leader", 36), Map.entry("keystones/gravity_well", 37),
            Map.entry("skills/start", 38), Map.entry("skills/predators_stride", 39),
            Map.entry("skills/tool_master", 40), Map.entry("skills/nothing_to_read", 41),
            Map.entry("skills/thick_hide", 42), Map.entry("skills/flesh_mends", 43),
            Map.entry("skills/barrier_breaker", 44), Map.entry("skills/sorcerer_killer", 45),
            Map.entry("skills/walk_out", 46), Map.entry("skills/barrier_crash", 47),
            Map.entry("skills/null_body", 48), Map.entry("skills/rush", 49),
            Map.entry("skills/hook_shot", 50), Map.entry("skills/upkick", 51),
            Map.entry("skills/triple_kick", 52), Map.entry("skills/axe_kick", 53),
            Map.entry("skills/bullet_barrage", 54), Map.entry("skills/divergent_fist", 55),
            Map.entry("skills/flurry", 56), Map.entry("skills/drop_kick", 57),
            Map.entry("skills/clean_read", 58),
            Map.entry("skills/iron_guard", 42), Map.entry("skills/counter_kick", 34),
            Map.entry("skills/perfect_read", 41), Map.entry("skills/kip_up", 51),
            Map.entry("skills/ghost_step", 35), Map.entry("skills/unbroken", 27),
            Map.entry("life/infinite_lives", 0), Map.entry("life/permadeath", 20),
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
            Map.entry("world/cold_camp", 29), Map.entry("world/shrine_travel", 39)
    );

    private static final Map<String, String> DOMAIN_SIGILS = Map.of(
            "malevolent_shrine", "shrine",
            "unlimited_void", "limitless",
            "mutual_authentic_love", "copy_rika",
            "time_cell_palace", "projection_sorcery",
            "disaster_flames_domain", "disaster_flames",
            "ten_shadows_domain", "ten_shadows"
    );

    private VisualAssetAtlas() {
    }

    public static boolean hasIcon(String group, String id) {
        return ICON_INDEX.containsKey(group + "/" + id);
    }

    public static void blitIcon(GuiGraphics graphics, String group, String id,
                                int x, int y, int size) {
        Integer index = ICON_INDEX.get(group + "/" + id);
        if (index == null) return;
        int u = (index % 8) * ICON_SIZE;
        int v = (index / 8) * ICON_SIZE;
        graphics.blit(ICONS, x, y, u, v, size, size, ICON_ATLAS_SIZE, ICON_ATLAS_SIZE);
    }

    public static boolean hasDomainSigil(String domainId) {
        return DOMAIN_SIGILS.containsKey(domainId);
    }

    public static ResourceLocation domainSigil(String domainId) {
        String techniqueId = DOMAIN_SIGILS.get(domainId);
        return techniqueId == null ? null :
                new ResourceLocation("calamity", "textures/gui/techniques/" + techniqueId + ".png");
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
