package br.com.japa.dbzur.core.progression;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

final class TrainingServiceTest {
    @Test
    void chargesProgressiveCostOnlyAfterSuccessfulTraining() {
        CharacterProgression data = new CharacterProgression();
        data.setValue(LongStat.TRAINING_POINTS, 100L);

        TrainingService.Result result = TrainingService.train(data, LongStat.STRENGTH, 3L, 5L, 2L);

        assertTrue(result.success());
        assertEquals(81L, result.cost());
        assertEquals(19L, data.getValue(LongStat.TRAINING_POINTS));
        assertEquals(3L, data.getValue(LongStat.STRENGTH));
        assertEquals(3L, data.getValue(LongStat.POWER_LEVEL));
    }

    @Test
    void insufficientTrainingPointsDoNotMutateProgression() {
        CharacterProgression data = new CharacterProgression();
        data.setValue(LongStat.TRAINING_POINTS, 2L);

        TrainingService.Result result = TrainingService.train(data, LongStat.STRENGTH, 3L, 5L, 2L);

        assertFalse(result.success());
        assertEquals(2L, data.getValue(LongStat.TRAINING_POINTS));
        assertEquals(0L, data.getValue(LongStat.STRENGTH));
    }
}
