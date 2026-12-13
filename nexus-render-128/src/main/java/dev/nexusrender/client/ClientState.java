package dev.nexusrender.client;

import dev.nexusrender.config.ClientConfig;

public final class ClientState {
    public static boolean hudVisible = true;
    public static int profile = 1;
    private static final String[] PROFILE_NAMES = {"QUALITY", "BALANCED", "PERFORMANCE", "MOBILE"};

    public static String profileName() {
        return PROFILE_NAMES[Math.floorMod(profile, PROFILE_NAMES.length)];
    }

    public static void nextProfile() {
        profile = (profile + 1) % PROFILE_NAMES.length;
        switch (profile) {
            case 0 -> {
                ClientConfig.ENTITY_CULLING.set(false);
                ClientConfig.ENTITY_CULLING_DISTANCE.set(160);
            }
            case 1 -> {
                ClientConfig.ENTITY_CULLING.set(false);
                ClientConfig.ENTITY_CULLING_DISTANCE.set(96);
            }
            case 2 -> {
                ClientConfig.ENTITY_CULLING.set(true);
                ClientConfig.ENTITY_CULLING_DISTANCE.set(64);
            }
            case 3 -> {
                ClientConfig.ENTITY_CULLING.set(true);
                ClientConfig.ENTITY_CULLING_DISTANCE.set(40);
            }
            default -> throw new IllegalStateException("Unknown profile");
        }
    }

    private ClientState() {}
}
