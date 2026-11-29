package br.com.japa.dbzur.core.appearance;

import net.minecraft.resources.ResourceLocation;
import java.util.List;
import java.util.Map;

public final class RaceAppearanceCatalog {
    public static final List<String> RACE_IDS = List.of(
        "adaptive_alien", "ancient_oni", "angel", "arcosian", "bio_android", "cerealian",
        "demon", "dragonkin", "elite_saiyan", "frost_demon", "glind", "half_saiyan",
        "hera", "human", "kai", "low_class_saiyan", "majin", "martial_human",
        "namekian_clan", "namekian_warrior", "saiyan", "spiritual_human", "tuffle", "yardratian"
    );
    public static final List<String> ERAS = List.of("classic", "z", "gt", "super");
    public static final int EYE_STYLES = 6;
    public static final int NOSE_STYLES = 2;
    public static final int MOUTH_STYLES = 3;
    public static final int HAIR_STYLES = 8;
    private static final Map<String, String> NAMES = Map.ofEntries(
        Map.entry("adaptive_alien","Adaptive Alien"), Map.entry("ancient_oni","Ancient Oni"),
        Map.entry("angel","Angel"), Map.entry("arcosian","Arcosian"), Map.entry("bio_android","Bio-Android"),
        Map.entry("cerealian","Cerealian"), Map.entry("demon","Demon"), Map.entry("dragonkin","Dragonkin"),
        Map.entry("elite_saiyan","Elite Saiyan"), Map.entry("frost_demon","Frost Demon"),
        Map.entry("glind","Glind"), Map.entry("half_saiyan","Half-Saiyan"), Map.entry("hera","Hera"),
        Map.entry("human","Human"), Map.entry("kai","Kai"), Map.entry("low_class_saiyan","Low-Class Saiyan"),
        Map.entry("majin","Majin"), Map.entry("martial_human","Martial Human"),
        Map.entry("namekian_clan","Namekian Clan"), Map.entry("namekian_warrior","Namekian Warrior"),
        Map.entry("saiyan","Saiyan"), Map.entry("spiritual_human","Spiritual Human"),
        Map.entry("tuffle","Tuffle"), Map.entry("yardratian","Yardratian")
    );

    private RaceAppearanceCatalog() {
    }

    public static ResourceLocation texture(String raceId) {
        return texture(raceId, "z");
    }

    public static ResourceLocation texture(String raceId, String era) {
        String key = RACE_IDS.contains(raceId) ? raceId : "human";
        String style = supportsEra(era) ? era : "z";
        return new ResourceLocation("dbzur", "textures/entity/races/" + key + "_" + style + ".png");
    }

    public static ResourceLocation skinTexture(String raceId) {
        return texture(raceId, "z");
    }

    public static ResourceLocation skinTexture(String raceId, String era) {
        return texture(raceId, era);
    }

    public static ResourceLocation portraitTexture(String raceId, String era) {
        String key = RACE_IDS.contains(raceId) ? raceId : "human";
        String style = supportsEra(era) ? era : "z";
        return new ResourceLocation("dbzur", "textures/gui/races/" + key + "_" + style + ".png");
    }

    public static String displayName(String raceId) {
        return NAMES.getOrDefault(raceId, "Unknown Race");
    }

    public static String translationKey(String raceId) {
        String key = RACE_IDS.contains(raceId) ? raceId : "human";
        return "race.dbzur." + key;
    }

    public static boolean supportsRace(String raceId) {
        return RACE_IDS.contains(raceId);
    }

    public static boolean supportsEra(String era) {
        return ERAS.contains(era);
    }

    public static int clampEye(int value) {
        return Math.max(0, Math.min(EYE_STYLES - 1, value));
    }

    public static int clampNose(int value) {
        return Math.max(0, Math.min(NOSE_STYLES - 1, value));
    }

    public static int clampMouth(int value) {
        return Math.max(0, Math.min(MOUTH_STYLES - 1, value));
    }

    public static int clampHair(int value) {
        return Math.max(-1, Math.min(HAIR_STYLES - 1, value));
    }
}
