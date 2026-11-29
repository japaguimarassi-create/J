package br.com.japa.dbzur.core.techniques;

import br.com.japa.dbzur.core.content.MechanicDefinition;
import br.com.japa.dbzur.core.content.MechanicsCatalog;
import br.com.japa.dbzur.core.ki.KiService;
import br.com.japa.dbzur.core.progression.ICharacterProgression;
import br.com.japa.dbzur.core.progression.LongStat;
import br.com.japa.dbzur.core.progression.LongValueMath;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.server.level.ServerPlayer;

import java.util.Comparator;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

public final class TechniqueService {
    private static final ConcurrentMap<UUID, ConcurrentMap<ResourceLocation, Long>> COOLDOWNS = new ConcurrentHashMap<>();

    private TechniqueService() {
    }

    public static Result castAtNearestTarget(ServerPlayer player, String techniqueId) {
        if (player == null || player.isSpectator() || player.isCreative()) {
            return Result.failure("invalid_caster");
        }
        ResourceLocation id = parseId(techniqueId);
        if (id == null) {
            return Result.failure("invalid_technique");
        }
        MechanicDefinition technique = MechanicsCatalog.find("techniques", id);
        if (technique == null) {
            return Result.failure("unknown_technique");
        }

        ICharacterProgression progression = player.getCapability(
            br.com.japa.dbzur.core.progression.ProgressionCapability.PLAYER
        ).orElse(null);
        if (progression == null) {
            return Result.failure("missing_character_data");
        }
        if (progression.getValue(LongStat.POWER_LEVEL) < technique.longValue("required_power", 0L)) {
            return Result.failure("insufficient_power");
        }

        double range = Math.max(1.0D, Math.min(64.0D, technique.doubleValue("range", 8.0D)));
        double rangeSquared = range * range;
        List<LivingEntity> targets = player.level().getEntitiesOfClass(
            LivingEntity.class,
            player.getBoundingBox().inflate(range),
            target -> target != player && target.isAlive() && !target.isAlliedTo(player)
                && target.distanceToSqr(player) <= rangeSquared
        );
        LivingEntity target = targets.stream()
            .min(Comparator.comparingDouble(entity -> entity.distanceToSqr(player)))
            .orElse(null);
        if (target == null) {
            return Result.failure("no_target_in_range");
        }

        long now = player.level().getGameTime();
        ConcurrentMap<ResourceLocation, Long> playerCooldowns =
            COOLDOWNS.computeIfAbsent(player.getUUID(), ignored -> new ConcurrentHashMap<>());
        long nextUse = playerCooldowns.getOrDefault(id, 0L);
        if (now < nextUse) {
            return Result.failure("cooldown");
        }

        long kiCost = Math.max(0L, technique.longValue("ki_cost", 0L));
        long staminaCost = Math.max(0L, technique.longValue("stamina_cost", 0L));
        if (!KiService.spend(progression, kiCost, staminaCost)) {
            return Result.failure("insufficient_energy");
        }

        String scalingKey = technique.stringValue("scaling_stat", "power_level");
        LongStat scalingStat = LongStat.byKey(scalingKey).orElse(LongStat.POWER_LEVEL);
        double baseDamage = Math.max(0.0D, technique.doubleValue("base_power", 1.0D));
        double scaleFactor = Math.max(0.0D, technique.doubleValue("scale_factor", 1.0D));
        double damage = baseDamage + progression.getValue(scalingStat) * scaleFactor / 1000.0D;

        String activeForm = progression.getActiveFormId();
        if (!activeForm.isEmpty()) {
            MechanicDefinition form = MechanicsCatalog.find("forms", new ResourceLocation("dbzur", activeForm));
            if (form != null) {
                damage *= Math.max(0.1D, Math.min(1000.0D, form.doubleValue("power_multiplier", 1.0D)));
            }
        }

        float safeDamage = (float) Math.max(0.0D, Math.min(1_000_000.0D, damage));
        target.hurt(player.damageSources().playerAttack(player), safeDamage);
        long cooldown = Math.max(0L, technique.longValue("cooldown_ticks", 20L));
        long cooldownDeadline = LongValueMath.saturatingAdd(now, cooldown, 0L, Long.MAX_VALUE);
        playerCooldowns.put(id, cooldownDeadline);
        progression.addValue(LongStat.TECHNIQUE_MASTERY, 1L);
        return Result.success(target.getName().getString(), safeDamage);
    }

    public static void clear(UUID playerId) {
        COOLDOWNS.remove(playerId);
    }

    private static ResourceLocation parseId(String value) {
        if (value == null || !value.matches("[a-z0-9_.-]+")) {
            return null;
        }
        return new ResourceLocation("dbzur", value);
    }

    public record Result(boolean success, String reason, String targetName, float damage) {
        private static Result failure(String reason) {
            return new Result(false, reason, "", 0.0F);
        }

        private static Result success(String targetName, float damage) {
            return new Result(true, "ok", targetName, damage);
        }
    }
}
