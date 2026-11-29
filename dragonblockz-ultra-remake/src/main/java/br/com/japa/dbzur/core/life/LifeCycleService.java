package br.com.japa.dbzur.core.life;

import br.com.japa.dbzur.config.DBZURConfig;
import br.com.japa.dbzur.core.content.MechanicDefinition;
import br.com.japa.dbzur.core.content.MechanicsCatalog;
import br.com.japa.dbzur.core.progression.ICharacterProgression;
import br.com.japa.dbzur.core.progression.LongStat;
import br.com.japa.dbzur.core.progression.LongValueMath;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;

public final class LifeCycleService {
    public static final long TICKS_PER_YEAR = 7L * 24_000L;

    private LifeCycleService() {
    }

    public static void tick(ServerPlayer player, ICharacterProgression progression) {
        progression.addValue(LongStat.BIOLOGICAL_AGE_TICKS, 1L);
        progression.addValue(LongStat.LIFETIME_TICKS, 1L);
        if (DBZURConfig.NATURAL_DEATH.get()
            && player.tickCount % 20 == 0
            && hasReachedLifespan(progression)) {
            player.kill();
        }
    }

    public static boolean hasReachedLifespan(ICharacterProgression progression) {
        return progression.getValue(LongStat.BIOLOGICAL_AGE_TICKS) >= lifespanTicks(progression);
    }

    public static long lifespanTicks(ICharacterProgression progression) {
        MechanicDefinition race = MechanicsCatalog.find(
            "races",
            new ResourceLocation("dbzur", progression.getRaceId())
        );
        long lifespanYears = race == null ? 80L : Math.max(1L, race.longValue("lifespan_years", 80L));
        return LongValueMath.saturatingMultiply(
            lifespanYears,
            TICKS_PER_YEAR,
            1L,
            Long.MAX_VALUE
        );
    }

    public static void beginNextGeneration(ICharacterProgression progression) {
        progression.setValue(LongStat.BIOLOGICAL_AGE_TICKS, 0L);
        progression.addValue(LongStat.GENERATION, 1L);
        progression.setActiveFormId("");
        progression.setValue(LongStat.KI_CURRENT, progression.getValue(LongStat.KI_MAXIMUM));
        progression.setValue(LongStat.STAMINA_CURRENT, progression.getValue(LongStat.STAMINA_MAXIMUM));
    }

    public static String stageFor(
        long ageTicks,
        long ticksPerYear,
        long childhoodEndYears,
        long adulthoodStartYears,
        long elderStartYears
    ) {
        if (ticksPerYear <= 0L || childhoodEndYears < 0L
            || adulthoodStartYears < childhoodEndYears || elderStartYears < adulthoodStartYears) {
            throw new IllegalArgumentException("invalid life-stage boundaries");
        }
        long years = Math.max(0L, ageTicks) / ticksPerYear;
        if (years < childhoodEndYears) {
            return "child";
        }
        if (years < adulthoodStartYears) {
            return "teen";
        }
        if (years < elderStartYears) {
            return "adult";
        }
        return "elder";
    }
}
