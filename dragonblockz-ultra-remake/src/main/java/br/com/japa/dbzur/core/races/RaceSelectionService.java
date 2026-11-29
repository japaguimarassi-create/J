package br.com.japa.dbzur.core.races;

import br.com.japa.dbzur.core.content.MechanicDefinition;
import br.com.japa.dbzur.core.content.MechanicsCatalog;
import br.com.japa.dbzur.core.progression.ICharacterProgression;
import br.com.japa.dbzur.core.progression.LongStat;
import br.com.japa.dbzur.core.progression.TrainingService;
import net.minecraft.resources.ResourceLocation;

import java.util.EnumSet;
import java.util.Set;

public final class RaceSelectionService {
    private static final Set<LongStat> BASE_STATS = EnumSet.of(
        LongStat.STRENGTH,
        LongStat.DEXTERITY,
        LongStat.CONSTITUTION,
        LongStat.WILLPOWER,
        LongStat.MIND,
        LongStat.CONCENTRATION
    );

    private RaceSelectionService() {
    }

    public static Result select(ICharacterProgression progression, String raceId) {
        if (progression == null || raceId == null || !raceId.matches("[a-z0-9_.-]+")) {
            return Result.failure("invalid_race");
        }

        ResourceLocation id = new ResourceLocation("dbzur", raceId);
        MechanicDefinition race = MechanicsCatalog.find("races", id);
        if (race == null) {
            return Result.failure("unknown_race");
        }

        progression.setRaceId(id.getPath());
        progression.setAppearanceEnabled(true);
        race.objectValue("base_stats").entrySet().forEach(entry -> {
            LongStat.byKey(entry.getKey()).filter(BASE_STATS::contains).ifPresent(stat -> {
                if (entry.getValue().isJsonPrimitive() && entry.getValue().getAsJsonPrimitive().isNumber()) {
                    progression.setValue(
                        stat,
                        Math.max(progression.getValue(stat), Math.max(0L, entry.getValue().getAsLong()))
                    );
                }
            });
        });

        long kiMaximum = Math.max(0L, race.longValue("ki_capacity", 1000L));
        long staminaMaximum = Math.max(0L, race.longValue("stamina_capacity", 1000L));
        progression.setValue(LongStat.KI_MAXIMUM, kiMaximum);
        progression.setValue(LongStat.STAMINA_MAXIMUM, staminaMaximum);
        progression.setValue(LongStat.KI_CURRENT, kiMaximum);
        progression.setValue(LongStat.STAMINA_CURRENT, staminaMaximum);
        progression.setValue(LongStat.KI_REGENERATION, Math.max(0L, race.longValue("ki_regeneration", 1L)));
        progression.setValue(LongStat.STAMINA_REGENERATION, Math.max(0L, race.longValue("stamina_regeneration", 1L)));
        TrainingService.recalculatePower(progression);
        return Result.success(race.name());
    }

    public record Result(boolean success, String reason, String displayName) {
        private static Result failure(String reason) {
            return new Result(false, reason, "");
        }

        private static Result success(String displayName) {
            return new Result(true, "ok", displayName);
        }
    }
}
