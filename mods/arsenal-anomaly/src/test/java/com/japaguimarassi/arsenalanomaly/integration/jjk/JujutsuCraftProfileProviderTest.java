package com.japaguimarassi.arsenalanomaly.integration.jjk;

import com.japaguimarassi.arsenalanomaly.profile.EntityProfile;

import java.util.Optional;

public final class JujutsuCraftProfileProviderTest {
    private JujutsuCraftProfileProviderTest() {
    }

    public static void run() {
        Optional<EntityProfile> gojo = JujutsuCraftProfileProvider.profileForPath("gojo_satoru");
        require(gojo.isPresent() && gojo.get().sorcerer(),
                "An exact known sorcerer ID must resolve as a sorcerer");

        Optional<EntityProfile> mahito = JujutsuCraftProfileProvider.profileForPath("mahito");
        require(mahito.isPresent() && !mahito.get().supportsBleeding() && !mahito.get().sorcerer(),
                "Known cursed spirits must not be classified as bleeding humanoid sorcerers");

        require(JujutsuCraftProfileProvider.profileForPath("custom_gojo_variant").isEmpty(),
                "Unknown IDs containing a character name must not be guessed as canonical sorcerers");
        require(JujutsuCraftProfileProvider.profileForPath("unknown_cursed_spirit").isEmpty(),
                "Unknown entity IDs must remain unclassified until explicitly profiled");
    }

    private static void require(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
    }
}
