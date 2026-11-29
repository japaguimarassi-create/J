package br.com.japa.dbzur.core.ki;

import br.com.japa.dbzur.core.progression.ICharacterProgression;
import br.com.japa.dbzur.core.progression.LongStat;
import br.com.japa.dbzur.core.progression.LongValueMath;

public final class KiService {
    private KiService() {
    }

    public static boolean spend(ICharacterProgression progression, long kiCost, long staminaCost) {
        if (progression == null || kiCost < 0L || staminaCost < 0L) {
            return false;
        }
        long currentKi = progression.getValue(LongStat.KI_CURRENT);
        long currentStamina = progression.getValue(LongStat.STAMINA_CURRENT);
        if (currentKi < kiCost || currentStamina < staminaCost) {
            return false;
        }
        progression.setValue(LongStat.KI_CURRENT, currentKi - kiCost);
        progression.setValue(LongStat.STAMINA_CURRENT, currentStamina - staminaCost);
        return true;
    }

    public static void regenerate(ICharacterProgression progression, long kiAmount, long staminaAmount) {
        if (progression == null) {
            return;
        }
        long kiMaximum = progression.getValue(LongStat.KI_MAXIMUM);
        long staminaMaximum = progression.getValue(LongStat.STAMINA_MAXIMUM);
        long nextKi = LongValueMath.saturatingAdd(
            progression.getValue(LongStat.KI_CURRENT),
            Math.max(0L, kiAmount),
            0L,
            kiMaximum
        );
        long nextStamina = LongValueMath.saturatingAdd(
            progression.getValue(LongStat.STAMINA_CURRENT),
            Math.max(0L, staminaAmount),
            0L,
            staminaMaximum
        );
        progression.setValue(LongStat.KI_CURRENT, nextKi);
        progression.setValue(LongStat.STAMINA_CURRENT, nextStamina);
    }
}
