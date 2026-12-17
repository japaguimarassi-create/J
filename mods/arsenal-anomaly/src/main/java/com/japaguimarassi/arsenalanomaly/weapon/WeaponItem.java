package com.japaguimarassi.arsenalanomaly.weapon;

import com.japaguimarassi.arsenalanomaly.injury.BodyRegion;
import com.japaguimarassi.arsenalanomaly.injury.InjuryEvents;
import com.japaguimarassi.arsenalanomaly.injury.InjuryRules;
import com.japaguimarassi.arsenalanomaly.injury.InjuryStorage;
import com.japaguimarassi.arsenalanomaly.profile.EntityProfile;
import com.japaguimarassi.arsenalanomaly.profile.ProfileRegistry;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.ClipContext;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import java.util.List;
import java.util.Optional;

public final class WeaponItem extends Item {
    private static final String MAGAZINE_TAG = "ArsenalAnomalyMagazine";
    private static final String RECOIL_TAG = "arsenalanomaly_recoil";
    private final WeaponSpec spec;

    public WeaponItem(WeaponSpec spec, Properties properties) {
        super(properties);
        this.spec = spec;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (level.isClientSide) {
            return InteractionResultHolder.sidedSuccess(stack, true);
        }

        if (player.isShiftKeyDown()) {
            reload(stack, player);
            return InteractionResultHolder.sidedSuccess(stack, false);
        }

        fire(stack, player, level);
        return InteractionResultHolder.sidedSuccess(stack, false);
    }

    @Override
    public void appendHoverText(ItemStack stack, Level level, List<Component> tooltip, TooltipFlag flag) {
        super.appendHoverText(stack, level, tooltip, flag);
        int loaded = Math.max(0, Math.min(spec.magazineSize(), stack.getOrCreateTag().getInt(MAGAZINE_TAG)));
        tooltip.add(Component.literal("Magazine: " + loaded + "/" + spec.magazineSize()));
        tooltip.add(Component.literal("Damage: " + String.format(java.util.Locale.ROOT, "%.1f", spec.damage())
                + " | Range: " + String.format(java.util.Locale.ROOT, "%.0f", spec.range())));
        tooltip.add(Component.literal("Ammunition: " + spec.ammunitionType().name()));
        tooltip.add(Component.literal("Spread: " + String.format(java.util.Locale.ROOT, "%.2f", spec.spreadDegrees()) + "°"));
        tooltip.add(Component.literal("Recoil: " + String.format(java.util.Locale.ROOT, "%.2f", stack.getOrCreateTag().getDouble(RECOIL_TAG)) + "°"));
        if (spec.pellets() > 1) {
            tooltip.add(Component.literal("Pellets: " + spec.pellets()));
        }
    }

    private void reload(ItemStack weapon, Player player) {
        int loaded = Math.max(0, Math.min(spec.magazineSize(), weapon.getOrCreateTag().getInt(MAGAZINE_TAG)));
        int needed = spec.magazineSize() - loaded;
        if (needed <= 0) {
            player.sendSystemMessage(Component.literal("Magazine already full."));
            return;
        }

        if (player.getAbilities().instabuild) {
            weapon.getOrCreateTag().putInt(MAGAZINE_TAG, spec.magazineSize());
            player.sendSystemMessage(Component.literal("Magazine filled."));
            return;
        }

        Item ammo = AmmoItems.get(spec.ammunitionType());
        int added = 0;
        for (ItemStack inventoryStack : player.getInventory().items) {
            if (!inventoryStack.is(ammo) || inventoryStack.isEmpty()) {
                continue;
            }
            int amount = Math.min(needed - added, inventoryStack.getCount());
            inventoryStack.shrink(amount);
            added += amount;
            if (added >= needed) {
                break;
            }
        }

        if (added <= 0) {
            player.sendSystemMessage(Component.literal("No compatible ammunition."));
            return;
        }

        weapon.getOrCreateTag().putInt(MAGAZINE_TAG, loaded + added);
        player.sendSystemMessage(Component.literal("Loaded " + (loaded + added) + "/" + spec.magazineSize() + " rounds."));
    }

    @Override
    public void inventoryTick(ItemStack stack, Level level, Entity entity, int slot, boolean selected) {
        super.inventoryTick(stack, level, entity, slot, selected);
        if (level.isClientSide || !stack.hasTag()) {
            return;
        }
        double recoil = stack.getOrCreateTag().getDouble(RECOIL_TAG);
        if (recoil <= 0.06) {
            stack.getOrCreateTag().remove(RECOIL_TAG);
        } else {
            stack.getOrCreateTag().putDouble(RECOIL_TAG, recoil - 0.06);
        }
    }

    private static Vec3 applySpread(Vec3 direction, double spreadDegrees, Player player) {
        Vec3 forward = direction.normalize();
        if (spreadDegrees <= 0.0) {
            return forward;
        }

        Vec3 reference = Math.abs(forward.y) > 0.96
                ? new Vec3(0.0, 0.0, 1.0)
                : new Vec3(0.0, 1.0, 0.0);
        Vec3 right = forward.cross(reference).normalize();
        Vec3 up = right.cross(forward).normalize();
        double radius = Math.tan(Math.toRadians(spreadDegrees))
                * Math.sqrt(player.getRandom().nextDouble());
        double angle = player.getRandom().nextDouble() * Math.PI * 2.0;
        double horizontal = Math.cos(angle) * radius;
        double vertical = Math.sin(angle) * radius;
        return forward.add(right.scale(horizontal)).add(up.scale(vertical)).normalize();
    }

    private void fire(ItemStack weapon, Player player, Level level) {
        int loaded = weapon.getOrCreateTag().getInt(MAGAZINE_TAG);
        if (loaded <= 0) {
            player.sendSystemMessage(Component.literal("Empty magazine. Sneak and use to reload."));
            return;
        }

        weapon.getOrCreateTag().putInt(MAGAZINE_TAG, loaded - 1);
        player.getCooldowns().addCooldown(this, spec.cooldownTicks());
        level.playSound(null, player.blockPosition(), SoundEvents.CROSSBOW_SHOOT,
                SoundSource.PLAYERS, 0.8F, 0.75F + (float) (spec.damage() / 30.0));
        if (level instanceof ServerLevel serverLevel) {
            Vec3 muzzle = player.getEyePosition().add(player.getLookAngle().scale(0.45));
            serverLevel.sendParticles(ParticleTypes.SMOKE, muzzle.x, muzzle.y, muzzle.z,
                    2, 0.025, 0.025, 0.025, 0.005);
            serverLevel.sendParticles(ParticleTypes.FLAME, muzzle.x, muzzle.y, muzzle.z,
                    1, 0.015, 0.015, 0.015, 0.002);
        }

        int armTrauma = Math.max(
                Math.max(InjuryStorage.woundLevel(player, BodyRegion.LEFT_ARM),
                        InjuryStorage.woundLevel(player, BodyRegion.RIGHT_ARM)),
                Math.max(InjuryStorage.woundLevel(player, BodyRegion.LEFT_HAND),
                        InjuryStorage.woundLevel(player, BodyRegion.RIGHT_HAND))
        );
        double recoil = Math.max(0.0, Math.min(5.0, weapon.getOrCreateTag().getDouble(RECOIL_TAG)));
        double movementSpread = player.getDeltaMovement().horizontalDistanceSqr() > 0.0036 ? 0.8 : 0.0;
        double sprintSpread = player.isSprinting() ? 1.2 : 0.0;
        double airSpread = player.onGround() ? 0.0 : 0.6;
        double effectiveSpread = Math.min(
                15.0,
                spec.spreadDegrees() + armTrauma * 0.35 + recoil + movementSpread + sprintSpread + airSpread
        );
        weapon.getOrCreateTag().putDouble(RECOIL_TAG,
                Math.min(5.0, recoil + 0.25 + spec.spreadDegrees() * 0.04));
        double pelletDamage = spec.damage() / spec.pellets();
        Vec3 start = player.getEyePosition();

        for (int pellet = 0; pellet < spec.pellets(); pellet++) {
            firePellet(player, level, start, effectiveSpread, pelletDamage);
        }
    }

    private void firePellet(
            Player player,
            Level level,
            Vec3 start,
            double spreadDegrees,
            double damage
    ) {
        Vec3 direction = applySpread(player.getLookAngle(), spreadDegrees, player);
        Vec3 end = start.add(direction.scale(spec.range()));
        BlockHitResult blockHit = level.clip(new ClipContext(
                start, end, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, player
        ));
        if (blockHit.getType() != HitResult.Type.MISS) {
            end = blockHit.getLocation();
        }

        AABB searchBox = player.getBoundingBox()
                .expandTowards(end.subtract(start))
                .inflate(1.0);
        List<Entity> candidates = level.getEntities(player, searchBox,
                entity -> entity instanceof LivingEntity && entity.isPickable() && !entity.isSpectator());

        LivingEntity target = null;
        Vec3 impactPosition = null;
        double nearestDistance = start.distanceToSqr(end);

        for (Entity candidate : candidates) {
            Optional<Vec3> hit = candidate.getBoundingBox().inflate(0.25).clip(start, end);
            if (hit.isEmpty()) {
                continue;
            }

            double distance = start.distanceToSqr(hit.get());
            if (distance < nearestDistance) {
                nearestDistance = distance;
                target = (LivingEntity) candidate;
                impactPosition = hit.get();
            }
        }

        if (target == null || impactPosition == null) {
            return;
        }

        EntityProfile profile = ProfileRegistry.resolve(target);
        double normalizedHeight = (impactPosition.y - target.getY()) / Math.max(target.getBbHeight(), 0.001);
        Vec3 localRight = new Vec3(0.0, 1.0, 0.0).cross(target.getLookAngle());
        if (localRight.lengthSqr() < 0.0001) {
            localRight = new Vec3(1.0, 0.0, 0.0);
        } else {
            localRight = localRight.normalize();
        }
        double normalizedLateral = impactPosition.subtract(target.getBoundingBox().getCenter())
                .dot(localRight) / Math.max(target.getBbWidth() * 0.5, 0.001);
        BodyRegion region = InjuryRules.resolveRegion(
                normalizedHeight, normalizedLateral, profile.humanoidAnatomy()
        );
        LivingEntity hitTarget = target;
        InjuryEvents.withWeaponImpact(hitTarget, region,
                () -> hitTarget.hurt(player.damageSources().playerAttack(player), (float) damage));
        if (level instanceof ServerLevel serverLevel) {
            serverLevel.sendParticles(ParticleTypes.CRIT, impactPosition.x, impactPosition.y, impactPosition.z,
                    3, 0.06, 0.06, 0.06, 0.02);
        }
    }
}
