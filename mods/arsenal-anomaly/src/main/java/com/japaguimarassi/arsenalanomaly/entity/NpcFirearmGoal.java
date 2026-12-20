package com.japaguimarassi.arsenalanomaly.entity;

import com.japaguimarassi.arsenalanomaly.injury.BodyRegion;
import com.japaguimarassi.arsenalanomaly.injury.InjuryEvents;
import com.japaguimarassi.arsenalanomaly.injury.InjuryRules;
import com.japaguimarassi.arsenalanomaly.profile.EntityProfile;
import com.japaguimarassi.arsenalanomaly.profile.ProfileRegistry;
import com.japaguimarassi.arsenalanomaly.weapon.WeaponCatalog;
import com.japaguimarassi.arsenalanomaly.weapon.WeaponId;
import com.japaguimarassi.arsenalanomaly.weapon.WeaponSpec;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import java.util.EnumSet;
import java.util.Optional;

public final class NpcFirearmGoal extends Goal {
    private static final String MAGAZINE_TAG = "arsenalanomaly_npc_magazine";
    private static final String RELOAD_TAG = "arsenalanomaly_npc_reload";
    private final ArsenalNpc shooter;
    private int cooldown;

    public NpcFirearmGoal(ArsenalNpc shooter) {
        this.shooter = shooter;
        setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
    }

    private WeaponSpec weaponSpec() {
        return WeaponCatalog.byId(shooter.getFaction() == Faction.POLICE
                ? WeaponId.MODULAR_RIFLE
                : WeaponId.AK_PATTERN_RIFLE);
    }

    @Override
    public boolean canUse() {
        WeaponSpec spec = weaponSpec();
        LivingEntity target = shooter.getTarget();
        if (target == null || !target.isAlive() || !shooter.hasLineOfSight(target)) {
            return false;
        }
        double distance = shooter.distanceToSqr(target);
        return distance > 20.25 && distance <= spec.range() * spec.range() * 0.64;
    }

    @Override
    public boolean canContinueToUse() {
        WeaponSpec spec = weaponSpec();
        LivingEntity target = shooter.getTarget();
        return target != null
                && target.isAlive()
                && shooter.hasLineOfSight(target)
                && shooter.distanceToSqr(target) > 16.0
                && shooter.distanceToSqr(target) <= spec.range() * spec.range();
    }

    @Override
    public void start() {
        shooter.getNavigation().stop();
        cooldown = 10;
    }

    @Override
    public void tick() {
        WeaponSpec spec = weaponSpec();
        LivingEntity target = shooter.getTarget();
        if (target == null) {
            return;
        }

        shooter.getLookControl().setLookAt(target, 30.0F, 30.0F);
        shooter.getNavigation().stop();

        int reloadTicks = shooter.getPersistentData().getInt(RELOAD_TAG);
        if (reloadTicks > 0) {
            shooter.getPersistentData().putInt(RELOAD_TAG, reloadTicks - 1);
            return;
        }

        int loaded = shooter.getPersistentData().contains(MAGAZINE_TAG)
                ? shooter.getPersistentData().getInt(MAGAZINE_TAG)
                : spec.magazineSize();
        if (loaded <= 0) {
            shooter.getPersistentData().putInt(RELOAD_TAG, 50);
            shooter.getPersistentData().putInt(MAGAZINE_TAG, spec.magazineSize());
            return;
        }

        if (cooldown > 0) {
            cooldown--;
            return;
        }

        if (shooter.distanceToSqr(target) > spec.range() * spec.range()
                || !shooter.hasLineOfSight(target)) {
            return;
        }

        shooter.getPersistentData().putInt(MAGAZINE_TAG, loaded - 1);
        shooter.level().playSound(null, shooter.blockPosition(), SoundEvents.CROSSBOW_SHOOT,
                SoundSource.HOSTILE, 0.85F, 0.9F + (float) (shooter.getRandom().nextDouble() * 0.2));
        if (shooter.level() instanceof ServerLevel serverLevel) {
            Vec3 muzzle = shooter.getEyePosition().add(shooter.getLookAngle().scale(0.45));
            serverLevel.sendParticles(ParticleTypes.SMOKE, muzzle.x, muzzle.y, muzzle.z,
                    2, 0.025, 0.025, 0.025, 0.005);
            serverLevel.sendParticles(ParticleTypes.FLAME, muzzle.x, muzzle.y, muzzle.z,
                    1, 0.015, 0.015, 0.015, 0.002);
        }
        fireAt(target);
        cooldown = Math.max(8, spec.cooldownTicks() * 4);
    }

    private void fireAt(LivingEntity intendedTarget) {
        WeaponSpec spec = weaponSpec();
        Level level = shooter.level();
        Vec3 start = shooter.getEyePosition();
        Vec3 direction = spread(intendedTarget.getEyePosition().subtract(start).normalize(), 1.8);
        Vec3 end = start.add(direction.scale(spec.range()));

        BlockHitResult blockHit = level.clip(new ClipContext(
                start, end, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, shooter
        ));
        if (blockHit.getType() != HitResult.Type.MISS) {
            end = blockHit.getLocation();
        }

        AABB searchBox = shooter.getBoundingBox().expandTowards(end.subtract(start)).inflate(0.8);
        java.util.List<Entity> candidates = level.getEntities(shooter, searchBox,
                entity -> entity instanceof LivingEntity living
                        && living.isPickable()
                        && !living.isSpectator()
                        && shooter.canAttack(living));
        LivingEntity hitTarget = null;
        Vec3 impact = null;
        double nearestDistance = start.distanceToSqr(end);

        for (Entity candidate : candidates) {
            Optional<Vec3> hit = candidate.getBoundingBox().inflate(0.2).clip(start, end);
            if (hit.isEmpty()) {
                continue;
            }
            double distance = start.distanceToSqr(hit.get());
            if (distance < nearestDistance) {
                nearestDistance = distance;
                hitTarget = (LivingEntity) candidate;
                impact = hit.get();
            }
        }

        if (hitTarget == null || impact == null) {
            return;
        }

        EntityProfile profile = ProfileRegistry.resolve(hitTarget);
        double height = (impact.y - hitTarget.getY()) / Math.max(hitTarget.getBbHeight(), 0.001);
        Vec3 right = hitTarget.getLookAngle().cross(new Vec3(0.0, 1.0, 0.0));
        right = right.lengthSqr() < 0.0001 ? new Vec3(1.0, 0.0, 0.0) : right.normalize();
        double lateral = impact.subtract(hitTarget.getBoundingBox().getCenter())
                .dot(right) / Math.max(hitTarget.getBbWidth() * 0.5, 0.001);
        BodyRegion region = InjuryRules.resolveRegion(height, lateral, profile.humanoidAnatomy());
        LivingEntity finalTarget = hitTarget;
        InjuryEvents.withWeaponImpact(finalTarget, region,
                () -> finalTarget.hurt(shooter.damageSources().mobAttack(shooter), (float) spec.damage()));
        if (level instanceof ServerLevel serverLevel) {
            serverLevel.sendParticles(ParticleTypes.CRIT, impact.x, impact.y, impact.z,
                    3, 0.06, 0.06, 0.06, 0.02);
        }
    }

    private Vec3 spread(Vec3 direction, double spreadDegrees) {
        Vec3 reference = Math.abs(direction.y) > 0.96
                ? new Vec3(0.0, 0.0, 1.0)
                : new Vec3(0.0, 1.0, 0.0);
        Vec3 right = direction.cross(reference).normalize();
        Vec3 up = right.cross(direction).normalize();
        double radius = Math.tan(Math.toRadians(spreadDegrees)) * Math.sqrt(shooter.getRandom().nextDouble());
        double angle = shooter.getRandom().nextDouble() * Math.PI * 2.0;
        return direction.add(right.scale(Math.cos(angle) * radius))
                .add(up.scale(Math.sin(angle) * radius)).normalize();
    }

    @Override
    public void stop() {
        shooter.getNavigation().stop();
    }
}