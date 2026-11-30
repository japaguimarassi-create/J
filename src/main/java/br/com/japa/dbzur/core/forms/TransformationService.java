package br.com.japa.dbzur.core.forms;

import br.com.japa.dbzur.core.content.MechanicDefinition;
import br.com.japa.dbzur.core.content.MechanicsCatalog;
import br.com.japa.dbzur.core.progression.ICharacterProgression;
import br.com.japa.dbzur.core.progression.LongStat;
import br.com.japa.dbzur.core.ki.KiService;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;

public final class TransformationService {
    private TransformationService() {
    }

    public static Result activate(ICharacterProgression progression, String formId) {
        ResourceLocation id = parseId(formId);
        if (progression == null || id == null) {
            return Result.failure("invalid_form");
        }
        MechanicDefinition form = MechanicsCatalog.find("forms", id);
        if (form == null) {
            return Result.failure("unknown_form");
        }

        String requiredFamily = form.stringValue("race_family", "any");
        MechanicDefinition race = MechanicsCatalog.find(
            "races",
            new ResourceLocation("dbzur", progression.getRaceId())
        );
        String playerFamily = race == null ? progression.getRaceId() : race.stringValue("family", progression.getRaceId());
        if (!requiredFamily.equals("any") && !requiredFamily.equals(playerFamily)) {
            return Result.failure("race_not_compatible");
        }
        if (progression.getValue(LongStat.POWER_LEVEL) < form.longValue("required_power", 0L)) {
            return Result.failure("insufficient_power");
        }
        if (progression.getValue(LongStat.TRANSFORMATION_MASTERY) < form.longValue("minimum_mastery", 0L)) {
            return Result.failure("insufficient_mastery");
        }

        progression.setActiveFormId(id.getPath());
        return Result.success(form.name());
    }

    public static void maintain(ServerPlayer player, ICharacterProgression progression) {
        String activeId = progression.getActiveFormId();
        if (activeId.isEmpty()) {
            return;
        }
        MechanicDefinition form = MechanicsCatalog.find(
            "forms",
            new ResourceLocation("dbzur", activeId)
        );
        if (form == null) {
            progression.setActiveFormId("");
            return;
        }
        long kiCost = Math.max(0L, form.longValue("ki_drain_per_second", 0L));
        long staminaCost = Math.max(0L, form.longValue("stamina_drain_per_second", 0L));
        if (!KiService.spend(progression, kiCost, staminaCost)) {
            progression.setActiveFormId("");
            player.displayClientMessage(net.minecraft.network.chat.Component.literal("Transformation ended: insufficient energy."), true);
        }
    }

    private static ResourceLocation parseId(String value) {
        if (value == null || !value.matches("[a-z0-9_.-]+")) {
            return null;
        }
        return new ResourceLocation("dbzur", value);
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
