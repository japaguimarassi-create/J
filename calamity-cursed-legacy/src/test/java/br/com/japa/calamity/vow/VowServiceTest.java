package br.com.japa.calamity.vow;

import org.junit.jupiter.api.Test;
import java.util.List;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class VowServiceTest {
    @Test
    void observedSacrificesProduceExpectedLinks() {
        assertEquals(12, VowService.calculateLinks(List.of("broken_arms")));
        assertEquals(10, VowService.calculateLinks(List.of("broken_legs")));
        assertEquals(12, VowService.calculateLinks(List.of("one_life")));
        assertEquals(4, VowService.calculateLinks(List.of("chant_windup")));
    }

    @Test
    void rewardCostIsSubtractedFromEarnedLinks() {
        assertEquals(4, VowService.resultingLinks(0, List.of("broken_arms"),
                List.of("technique_damage_25", "physical_damage_25")));
    }

    @Test
    void vowCannotExceedTheConfiguredLinkRange() {
        assertThrows(IllegalArgumentException.class, () -> VowService.resultingLinks(
                0, List.of("broken_arms", "broken_legs"), List.of()));
    }

    @Test
    void unknownOptionsAreRejected() {
        assertThrows(IllegalArgumentException.class,
                () -> VowService.calculateLinks(List.of("not_a_real_sacrifice")));
    }
}
