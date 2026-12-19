package com.japaguimarassi.arsenalanomaly.profile;

public final class EntityProfileTest {
    private EntityProfileTest() {
    }

    public static void run() {
        EntityProfile sorcerer = new EntityProfile(
                "arsenalanomaly:test_sorcerer",
                true,
                true,
                0.15,
                true
        );
        require(sorcerer.sorcerer(), "Sorcerer metadata must be retained");
        require(sorcerer.humanoidAnatomy(), "Humanoid anatomy metadata must be retained");

        EntityProfile ordinaryNpc = new EntityProfile(
                "arsenalanomaly:test_guard",
                true,
                true,
                0.0,
                false
        );
        require(!ordinaryNpc.sorcerer(), "Ordinary NPCs must not be eligible for vengeance");

        EntityProfile clamped = new EntityProfile(
                "arsenalanomaly:test_clamped",
                true,
                true,
                4.0,
                false
        );
        require(clamped.bleedingResistance() == 1.0, "Bleeding resistance must be clamped");
    }

    private static void require(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
    }
}
