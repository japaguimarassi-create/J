package com.originalverse.combat;

import com.originalverse.domain.CharacterProfile;
import com.originalverse.domain.CombatState;
import com.originalverse.domain.SpeciesCatalog;
import com.originalverse.entity.OriginalVerseNpc;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.damagesource.DamageSource;

import java.util.Comparator;
import java.util.List;

public final class CombatService {
    private CombatService() { }

    public static void execute(ServerPlayer player, CombatAction action) {
        if (!CharacterProfile.load(player).hasIdentity()) {
            player.sendSystemMessage(Component.literal("Crie seu personagem antes de usar as técnicas do OriginalVerse."));
            return;
        }
        switch (action) {
            case TECHNIQUE_ONE -> techniqueOne(player);
            case TECHNIQUE_TWO -> techniqueTwo(player);
            case TECHNIQUE_THREE -> techniqueThree(player);
            case AWAKENING -> awakening(player);
            case DASH -> dash(player);
            case GUARD_TOGGLE -> guard(player);
        }
    }

    private static void techniqueOne(ServerPlayer player) {
        if (CombatState.coolingDown(player, "technique_one")) return;
        if (!CombatState.spendEnergy(player, 16)) {
            feedback(player, "Reserva insuficiente para Técnica I.");
            return;
        }
        CombatState.setCooldown(player, "technique_one", 18);
        Vec3 look = player.getLookAngle().normalize();
        AABB area = player.getBoundingBox().inflate(3.6, 1.7, 3.6);
        List<LivingEntity> targets = player.level().getEntitiesOfClass(LivingEntity.class, area,
                target -> target != player && !(target instanceof OriginalVerseNpc) && target.isAlive() && player.hasLineOfSight(target)
                        && target.position().subtract(player.position()).normalize().dot(look) > 0.28)
                .stream().sorted(Comparator.comparingDouble(player::distanceToSqr)).limit(3).toList();
        float damage = (float) ((player.getAttributeValue(Attributes.ATTACK_DAMAGE) * 0.95 + 2.5)
                * outputMultiplier(player));
        for (LivingEntity target : targets) {
            target.hurt(player.damageSources().playerAttack(player), damage);
            target.knockback(0.45, -look.x, -look.z);
            burst(player.serverLevel(), target.position().add(0, target.getBbHeight() * 0.55, 0),
                    disciplineParticle(player), 7, 0.35);
        }
        burst(player.serverLevel(), player.position().add(look.scale(1.4)).add(0, 1.0, 0),
                disciplineParticle(player), 12, 0.55);
        if (!targets.isEmpty()) CombatState.addTraining(player, 3);
        CombatState.combo(player);
        NetworkHandlerSync(player);
    }

    private static void techniqueTwo(ServerPlayer player) {
        if (CombatState.coolingDown(player, "technique_two")) return;
        if (!CombatState.spendEnergy(player, 34)) {
            feedback(player, "Reserva insuficiente para Técnica II.");
            return;
        }
        CombatState.setCooldown(player, "technique_two", 75);
        Vec3 look = player.getLookAngle().normalize();
        Vec3 origin = player.getEyePosition();
        ServerLevel level = player.serverLevel();
        for (int step = 1; step <= 12; step++) {
            Vec3 point = origin.add(look.scale(step));
            level.sendParticles(disciplineParticle(player), point.x, point.y, point.z,
                    3, 0.14, 0.14, 0.14, 0.005);
        }
        AABB area = player.getBoundingBox().inflate(12, 4, 12);
        List<LivingEntity> targets = player.level().getEntitiesOfClass(LivingEntity.class, area,
                target -> target != player && !(target instanceof OriginalVerseNpc) && target.isAlive() && player.hasLineOfSight(target)
                        && target.position().subtract(origin).normalize().dot(look) > 0.82
                        && target.distanceToSqr(player) <= 144.0)
                .stream().sorted(Comparator.comparingDouble(player::distanceToSqr)).limit(4).toList();
        float damage = (float) ((player.getAttributeValue(Attributes.ATTACK_DAMAGE) * 1.45 + 5.0)
                * outputMultiplier(player));
        for (LivingEntity target : targets) {
            target.hurt(player.damageSources().playerAttack(player), damage);
            target.knockback(0.9, -look.x, -look.z);
            burst(level, target.position().add(0, target.getBbHeight() * 0.5, 0),
                    ParticleTypes.END_ROD, 14, 0.65);
        }
        burst(level, origin.add(look.scale(12)), ParticleTypes.END_ROD, 22, 0.9);
        if (!targets.isEmpty()) CombatState.addTraining(player, 3);
        NetworkHandlerSync(player);
    }

    private static void techniqueThree(ServerPlayer player) {
        if (CombatState.coolingDown(player, "technique_three")) {
            feedback(player, "Técnica III ainda está recarregando.");
            return;
        }
        if (!CombatState.spendEnergy(player, 50)) {
            feedback(player, "Reserva insuficiente para Técnica III.");
            return;
        }
        CombatState.setCooldown(player, "technique_three", 200);
        ServerLevel level = player.serverLevel();
        Vec3 center = player.position().add(0, 0.9, 0);
        ParticleOptions particle = disciplineParticle(player);
        for (int i = 0; i < 36; i++) {
            double angle = Math.PI * 2.0 * i / 36.0;
            double x = center.x + Math.cos(angle) * 5.2;
            double z = center.z + Math.sin(angle) * 5.2;
            level.sendParticles(particle, x, center.y, z, 2, 0.04, 0.16, 0.04, 0.015);
        }
        List<LivingEntity> targets = player.level().getEntitiesOfClass(LivingEntity.class,
                player.getBoundingBox().inflate(5.5, 2.0, 5.5),
                target -> target != player && !(target instanceof OriginalVerseNpc)
                        && target.isAlive() && player.hasLineOfSight(target)
                        && target.distanceToSqr(player) <= 36.0)
                .stream().sorted(Comparator.comparingDouble(player::distanceToSqr)).limit(6).toList();
        float damage = (float) ((player.getAttributeValue(Attributes.ATTACK_DAMAGE) * 1.25 + 6.0)
                * outputMultiplier(player));
        for (LivingEntity target : targets) {
            target.hurt(player.damageSources().playerAttack(player), damage);
            target.addEffect(new net.minecraft.world.effect.MobEffectInstance(
                    net.minecraft.world.effect.MobEffects.MOVEMENT_SLOWDOWN, 40, 0));
            target.knockback(0.78, target.getX() - player.getX(), target.getZ() - player.getZ());
            burst(level, target.position().add(0, target.getBbHeight() * 0.5, 0),
                    particle, 10, 0.55);
        }
        burst(level, center, particle, 26, 1.2);
        if (!targets.isEmpty()) CombatState.addTraining(player, 5);
        NetworkHandlerSync(player);
    }

    private static void awakening(ServerPlayer player) {
        if (CombatState.isAwakened(player)) {
            feedback(player, "O despertar já está ativo.");
            return;
        }
        if (CombatState.coolingDown(player, "awakening")) {
            int seconds = (CombatState.cooldownRemaining(player, "awakening") + 19) / 20;
            feedback(player, "Despertar em recarga: " + seconds + "s.");
            return;
        }
        if (CombatState.energy(player) < 60 || CombatState.stamina(player) < 35) {
            feedback(player, "Despertar exige 60 de energia e 35 de fôlego.");
            return;
        }
        if (!CombatState.activateAwakening(player)) {
            feedback(player, "Não foi possível ativar o despertar.");
            return;
        }
        ServerLevel level = player.serverLevel();
        ParticleOptions particle = disciplineParticle(player);
        Vec3 center = player.position().add(0, 1.0, 0);
        for (int i = 0; i < 24; i++) {
            double angle = Math.PI * 2.0 * i / 24.0;
            double radius = 1.0 + (i % 3) * 0.22;
            level.sendParticles(particle, center.x + Math.cos(angle) * radius,
                    center.y + (i % 4) * 0.28, center.z + Math.sin(angle) * radius,
                    2, 0.05, 0.08, 0.05, 0.025);
        }
        feedback(player, "DESPERTAR ATIVADO — poder ampliado por 10 segundos.");
        NetworkHandlerSync(player);
    }

    private static float outputMultiplier(ServerPlayer player) {
        float mastery = CombatState.masteryMultiplier(player);
        return mastery * (CombatState.isAwakened(player) ? 1.5F : 1.0F);
    }

    private static void dash(ServerPlayer player) {
        if (CombatState.coolingDown(player, "dash")) return;
        if (!CombatState.spendStamina(player, 22)) {
            feedback(player, "Fôlego insuficiente para esquivar.");
            return;
        }
        CombatState.setCooldown(player, "dash", 30);
        Vec3 look = player.getLookAngle();
        Vec3 horizontal = new Vec3(look.x, 0, look.z);
        if (horizontal.lengthSqr() < 0.001) horizontal = new Vec3(0, 0, 1);
        horizontal = horizontal.normalize();
        Vec3 velocity = player.getDeltaMovement();
        player.setDeltaMovement(velocity.x * 0.35 + horizontal.x * 1.15,
                Math.max(velocity.y, 0.16), velocity.z * 0.35 + horizontal.z * 1.15);
        player.hasImpulse = true;
        player.serverLevel().sendParticles(ParticleTypes.CLOUD, player.getX(), player.getY() + 0.5,
                player.getZ(), 10, 0.35, 0.2, 0.35, 0.04);
        NetworkHandlerSync(player);
    }

    private static void guard(ServerPlayer player) {
        if (CombatState.isGuarding(player)) {
            CombatState.setGuarding(player, false);
            feedback(player, "Defesa desativada.");
            return;
        }
        if (!CombatState.spendStamina(player, 8)) {
            feedback(player, "Fôlego insuficiente para defender.");
            return;
        }
        CombatState.setGuarding(player, true);
        feedback(player, "Postura defensiva ativa por até 6 segundos.");
        player.serverLevel().sendParticles(ParticleTypes.ENCHANT, player.getX(), player.getY() + 1,
                player.getZ(), 12, 0.6, 0.6, 0.6, 0.04);
        NetworkHandlerSync(player);
    }

    public static void defend(ServerPlayer player, net.minecraftforge.event.entity.living.LivingHurtEvent event) {
        if (!CombatState.isGuarding(player)) return;
        if (!(event.getSource().getEntity() instanceof LivingEntity attacker)) return;
        Vec3 towardAttacker = attacker.position().subtract(player.position()).normalize();
        if (player.getLookAngle().normalize().dot(towardAttacker) < 0.18) return;
        event.setAmount(event.getAmount() * 0.42F);
        attacker.knockback(0.35, player.getX() - attacker.getX(), player.getZ() - attacker.getZ());
        player.serverLevel().sendParticles(ParticleTypes.CRIT, player.getX(), player.getY() + 1.0,
                player.getZ(), 7, 0.35, 0.4, 0.35, 0.06);
    }

    public static float comboMultiplier(ServerPlayer attacker) {
        int combo = CombatState.registerBasicHit(attacker);
        CharacterProfile profile = CharacterProfile.load(attacker);
        float classBonus = profile.classId().equals("duelist") || profile.classId().equals("blade_dancer") ? 1.06F
                : profile.classId().equals("berserker") ? 1.10F : 1.0F;
        CombatState.addTraining(attacker, 1);
        return classBonus * (1.0F + Math.max(0, combo - 1) * 0.035F) * outputMultiplier(attacker);
    }

    private static ParticleOptions disciplineParticle(ServerPlayer player) {
        String species = CharacterProfile.load(player).primarySpecies();
        if (species.equals("cinerian") || species.equals("emberkin") || species.equals("wyrmblood"))
            return ParticleTypes.FLAME;
        if (species.equals("riftbound") || species.equals("umbral") || species.equals("hollowborn"))
            return ParticleTypes.SOUL;
        if (species.equals("glassborn") || species.equals("resonant") || species.equals("astral"))
            return ParticleTypes.END_ROD;
        if (species.equals("verdant") || species.equals("mycelian"))
            return ParticleTypes.HAPPY_VILLAGER;
        if (species.equals("abyssari") || species.equals("tideborn"))
            return ParticleTypes.BUBBLE;
        return ParticleTypes.CRIT;
    }

    private static void burst(ServerLevel level, Vec3 position, ParticleOptions particle, int count, double spread) {
        level.sendParticles(particle, position.x, position.y, position.z, count,
                spread, spread * 0.65, spread, 0.025);
    }

    private static void feedback(ServerPlayer player, String text) {
        player.sendSystemMessage(Component.literal(text));
    }

    private static void NetworkHandlerSync(ServerPlayer player) {
        com.originalverse.network.NetworkHandler.syncCombat(player);
    }
}
