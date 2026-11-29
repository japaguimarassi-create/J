package br.com.japa.dbzur.core.progression;

import java.util.EnumSet;
import java.util.Set;

public final class TrainingService {
    private static final Set<LongStat> TRAINABLE = EnumSet.of(
        LongStat.STRENGTH,
        LongStat.DEXTERITY,
        LongStat.CONSTITUTION,
        LongStat.WILLPOWER,
        LongStat.MIND,
        LongStat.CONCENTRATION
    );

    private TrainingService() {
    }

    public static Result train(ICharacterProgression progression, LongStat stat, long units, long baseCost, long growth) {
        if (progression == null || stat == null || !TRAINABLE.contains(stat)) {
            return Result.failure("invalid_stat");
        }
        if (units < 1L || units > 1_000_000L) {
            return Result.failure("invalid_units");
        }
        if (baseCost < 0L || growth < 0L) {
            return Result.failure("invalid_cost");
        }

        long current = progression.getValue(stat);
        long updated = LongValueMath.saturatingAdd(current, units, 0L, Long.MAX_VALUE);
        if (updated == current) {
            return Result.failure("stat_at_limit");
        }

        long cost = LongValueMath.progressionCost(current, units, baseCost, growth);
        long available = progression.getValue(LongStat.TRAINING_POINTS);
        if (available < cost) {
            return Result.failure("insufficient_training_points");
        }

        progression.setValue(stat, updated);
        progression.setValue(LongStat.TRAINING_POINTS, available - cost);
        progression.addValue(LongStat.TRAINING_SESSIONS, 1L);
        recalculatePower(progression);
        return Result.success(cost, updated);
    }

    public static void recalculatePower(ICharacterProgression progression) {
        long total = 0L;
        for (LongStat stat : TRAINABLE) {
            total = LongValueMath.saturatingAdd(total, progression.getValue(stat), 0L, Long.MAX_VALUE);
        }
        progression.setValue(LongStat.POWER_LEVEL, total);
    }

    public record Result(boolean success, String reason, long cost, long resultingValue) {
        private static Result failure(String reason) {
            return new Result(false, reason, 0L, 0L);
        }

        private static Result success(long cost, long resultingValue) {
            return new Result(true, "ok", cost, resultingValue);
        }
    }
}
