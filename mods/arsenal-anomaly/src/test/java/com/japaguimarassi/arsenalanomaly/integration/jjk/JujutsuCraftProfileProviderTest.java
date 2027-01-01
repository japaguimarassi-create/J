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
        require(mahito.isPresent()
                        && !mahito.get().supportsBleeding()
                        && !mahito.get().sorcerer()
                        && !mahito.get().humanoidAnatomy() == false,
                "Known humanoid cursed spirits must not be classified as bleeding sorcerers");

        Optional<EntityProfile> unknownCharacter = JujutsuCraftProfileProvider.profileForPath("custom_gojo_variant");
        require(unknownCharacter.isEmpty(),
                "Unknown IDs containing a character name must not be guessed as canonical sorcerers");

        Optional<EntityProfile> unknownCurse = JujutsuCraftProfileProvider.profileForPath("unknown_cursed_spirit");
        require(unknownCurse.isEmpty(),
                "Unknown entity IDs must remain unclassified until explicitly profiled");

        Optional<EntityProfile> blank = JujutsuCraftProfileProvider.profileForPath("  ");
        require(blank.isEmpty(),
                "Blank entity identifiers must not resolve");

        EntityProfile player = JujutsuCraftProfileProvider.playerProfile();
        require(player.humanoidAnatomy() && player.supportsBleeding() && !player.sorcerer(),
                "The generic player profile must not imply canon sorcerer eligibility");
    }

    private static void require(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
    }
}
