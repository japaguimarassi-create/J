package com.japaguimarassi.chronicle.campaign;

import java.util.Map;
import java.util.Set;

public final class ContinuityPolicy {
    public enum Track {
        CLASSIC_Z, Z_ANIME, Z_FILMS, SUPER_ANIME, SUPER_MANGA, DAIMA, GT
    }

    private static final Map<String, Track> CHAPTER_TRACKS = Map.ofEntries(
            Map.entry("classic_pilaf", Track.CLASSIC_Z),
            Map.entry("z_garlic_jr", Track.Z_ANIME),
            Map.entry("movie_cooler", Track.Z_FILMS),
            Map.entry("super_broly", Track.SUPER_ANIME),
            Map.entry("manga_moro", Track.SUPER_MANGA),
            Map.entry("manga_chapter_104", Track.SUPER_MANGA),
            Map.entry("daima", Track.DAIMA),
            Map.entry("gt_baby", Track.GT)
    );

    private static final Set<Track> MAIN_MANGA_TRACKS = Set.of(Track.CLASSIC_Z, Track.SUPER_MANGA);

    private ContinuityPolicy() {
    }

    public static Track trackOf(String chapterId) {
        return CHAPTER_TRACKS.getOrDefault(chapterId, Track.CLASSIC_Z);
    }

    public static boolean isMainMangaTrack(Track track) {
        return MAIN_MANGA_TRACKS.contains(track);
    }

    public static boolean canMergeEvents(Track first, Track second) {
        return first == second;
    }
}