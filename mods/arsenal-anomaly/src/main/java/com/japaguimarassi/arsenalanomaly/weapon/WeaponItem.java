package com.japaguimarassi.arsenalanomaly.weapon;

import com.japaguimarassi.arsenalanomaly.combat.CombatEvents;
import com.japaguimarassi.arsenalanomaly.config.ArsenalConfig;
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
        if (player.isShiftKeyDown()) {
            if (!level.isClientSide) {
                reload(stack, player);
            }
            return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
        }

        if (spec.automatic()) {
            player.startUsingItem(hand);
            if (!level.isClientSide) {
                fire(stack, player, level);
            }
            return InteractionResultHolder.consume(stack);
        }

        if (level.isClientSide) {
            return InteractionResultHolder.sidedSuccess(stack, true);
        }

        fire(stack, player, level);
        return InteractionResultHolder.sidedSuccess(stack, false);
    }

    @Override
    public int getUseDuration(ItemStack stack) {
        return spec.automatic() ? 72000 : 0;
    }

    @Override
    public void onUseTick(Level level, LivingEntity entity, ItemStack stack, int remainingUseDuration) {
        if (level.isClientSide || !(entity instanceof Player player)
                || !spec.automatic() || player.getCooldowns().isOnCooldown(this)) {
            return;
        }
        if (loadedRounds(stack) <= 0) {
            player.sendSystemMessage(Component.translatable("message.arsenalanomaly.empty_magazine"));
            player.stopUsingItem();
            return;
        }
        fire(stack, player, level);
    }

    @Override
    public void appendHoverText(ItemStack stack, Level level, List<Component> tooltip, TooltipFlag flag) {
        super.appendHoverText(stack, level, tooltip, flag);
        int loaded = loadedRounds(stack);
        tooltip.add(Component.translatable("tooltip.arsenalanomaly.magazine", loaded, spec.magazineSize()));
        tooltip.add(Component.translatable(spec.automatic()
                ? "tooltip.arsenalanomaly.fire_mode_auto"
                : "tooltip.arsenalanomaly.fire_mode_semi"));
        tooltip.add(Component.translatable("tooltip.arsenalanomaly.damage_range",
                String.format(java.util.Locale.ROOT, "%.1f", spec.damage()),
                String.format(java.util.Locale.ROOT, "%.0f", spec.range())));
        tooltip.add(Component.translatable("tooltip.arsenalanomaly.ammunition",
                Component.translatable("item.arsenalanomaly.ammo_type."
                        + spec.ammunitionType().name().toLowerCase(java.util.Locale.ROOT))));
        tooltip.add(Component.translatable("tooltip.arsenalanomaly.spread",
                String.format(java.util.Locale.ROOT, "%.2f", spec.spreadDegrees())));
        tooltip.add(Component.translatable("tooltip.arsenalanomaly.recoil",
                String.format(java.util.Locale.ROOT, "%.2f", stack.getOrCreateTag().getDouble(RECOIL_TAG))));
        if (spec.pellets() > 1) {
            tooltip.add(Component.translatable("tooltip.arsenalanomaly.pellets", spec.pellets()));
        }
    }

    private int loadedRounds(ItemStack weapon) {
        if (!weapon.hasTag()) {
            return 0;
        }
        int stored = weapon.getTag().getInt(MAGAZINE_TAG);
        int safe = Math.max(0, Math.min(spec.magazineSize(), stored));
        if (stored != safe) {
            weapon.getTag().putInt(MAGAZINE_TAG, safe);
        }
        return safe;
    }

    private void setLoadedRounds(ItemStack weapon, int rounds) {
        weapon.getOrCreateTag().putInt(
                MAGAZINE_TAG,
                Math.max(0, Math.min(spec.magazineSize(), rounds))
        );
    }

    private void reload(ItemStack weapon, Player player) {
        int loaded = loadedRounds(weapon);
        int needed = spec.magazineSize() - loaded;
        if (needed <= 0) {
            player.sendSystemMessage(Component.translatable("message.arsenalanomaly.magazine_full"));
            return;
        }

        if (player.getAbilities().instabuild) {
            setLoadedRounds(weapon, spec.magazineSize());
            player.sendSystemMessage(Component.translatable("message.arsenalanomaly.magazine_filled"));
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
            player.sendSystemMessage(Component.translatable("message.arsenalanomaly.no_compatible_ammo"));
            return;
        }

        setLoadedRounds(weapon, loaded + added);
        player.sendSystemMessage(Component.translatable("message.arsenalanomaly.reloaded", loaded + added, spec.magazineSize()));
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
        int loaded = loadedRounds(weapon);
        if (loaded <= 0) {
            player.sendSystemMessage(Component.translatable("message.arsenalanomaly.empty_magazine"));
            return;
        }

        setLoadedRounds(weapon, loaded - 1);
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
        double shotMultiplier = 1.0;
        if (CombatEvents.imbuementAvailable() && CombatEvents.spendEnergy(player)) {
            shotMultiplier = ArsenalConfig.CURSED_DAMAGE_MULTIPLIER.get();
            player.displayClientMessage(Component.translatable("message.arsenalanomaly.cursed_imbued", CombatEvents.energy(player)), true);
        }
        double pelletDamage = (spec.damage() * shotMultiplier) / spec.pellets();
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
        Vec3 localRight = target.getLookAngle().cross(new Vec3(0.0, 1.0, 0.0));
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
