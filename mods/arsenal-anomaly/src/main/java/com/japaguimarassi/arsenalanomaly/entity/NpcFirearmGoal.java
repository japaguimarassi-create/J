package com.japaguimarassi.arsenalanomaly.entity;

import com.japaguimarassi.arsenalanomaly.injury.BodyRegion;
import com.japaguimarassi.arsenalanomaly.injury.InjuryEvents;
import com.japaguimarassi.arsenalanomaly.injury.InjuryRules;
import com.japaguimarassi.arsenalanomaly.profile.EntityProfile;
import com.japaguimarassi.arsenalanomaly.profile.ProfileRegistry;
import com.japaguimarassi.arsenalanomaly.weapon.WeaponCatalog;
import com.japaguimarassi.arsenalanomaly.weapon.WeaponId;
import com.japaguimarassi.arsenalanomaly.weapon.WeaponSpec;
import net.minecraft.world.entity.LivingEntity;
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
    private final WeaponSpec spec;
    private int cooldown;

    public NpcFirearmGoal(ArsenalNpc shooter) {
        this.shooter = shooter;
        this.spec = WeaponCatalog.byId(
                shooter.getFaction() == Faction.POLICE
                        ? WeaponId.MODULAR_RIFLE
                        : WeaponId.AK_PATTERN_RIFLE
        );
        setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
    }

    @Override
    public boolean canUse() {
        LivingEntity target = shooter.getTarget();
        if (target == null || !target.isAlive() || !shooter.hasLineOfSight(target)) {
            return false;
        }
        double distance = shooter.distanceToSqr(target);
        return distance > 20.25 && distance <= spec.range() * spec.range() * 0.64;
    }

    @Override
    public boolean canContinueToUse() {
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
                : 18;
        if (loaded <= 0) {
            shooter.getPersistentData().putInt(RELOAD_TAG, 50);
            shooter.getPersistentData().putInt(MAGAZINE_TAG, 18);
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
        fireAt(target);
        cooldown = Math.max(8, spec.cooldownTicks() * 4);
    }

    private void fireAt(LivingEntity intendedTarget) {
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
        Optional<Vec3> hit = intendedTarget.getBoundingBox().inflate(0.2).clip(start, end);
        if (hit.isEmpty() || start.distanceToSqr(hit.get()) > start.distanceToSqr(end)) {
            return;
        }

        if (!searchBox.intersects(intendedTarget.getBoundingBox())) {
            return;
        }

        Vec3 impact = hit.get();
        EntityProfile profile = ProfileRegistry.resolve(intendedTarget);
        double height = (impact.y - intendedTarget.getY())
                / Math.max(intendedTarget.getBbHeight(), 0.001);
        Vec3 right = intendedTarget.getLookAngle().cross(new Vec3(0.0, 1.0, 0.0));
        right = right.lengthSqr() < 0.0001 ? new Vec3(1.0, 0.0, 0.0) : right.normalize();
        double lateral = impact.subtract(intendedTarget.getBoundingBox().getCenter())
                .dot(right) / Math.max(intendedTarget.getBbWidth() * 0.5, 0.001);
        BodyRegion region = InjuryRules.resolveRegion(height, lateral, profile.humanoidAnatomy());
        InjuryEvents.withWeaponImpact(intendedTarget, region,
                () -> intendedTarget.hurt(shooter.damageSources().mobAttack(shooter), (float) spec.damage()));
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