package com.japaguimarassi.arsenalanomaly.integration.dragonminez;

public record DragonMineZSnapshot(
        String race,
        String activeForm,
        float currentKi,
        float maximumKi,
        float currentStamina,
        float maximumStamina
) {
}
