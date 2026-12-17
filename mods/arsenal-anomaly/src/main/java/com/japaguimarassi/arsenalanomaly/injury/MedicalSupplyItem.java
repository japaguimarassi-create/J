package com.japaguimarassi.arsenalanomaly.injury;

import com.japaguimarassi.arsenalanomaly.profile.EntityProfile;
import com.japaguimarassi.arsenalanomaly.profile.ProfileRegistry;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public final class MedicalSupplyItem extends Item {
    public enum Treatment {
        BANDAGE(0.65, 4.0, 0.05),
        FIRST_AID_KIT(1.0, 30.0, 0.35);

        private final double bleedingReduction;
        private final double restoredBlood;
        private final double shockReduction;

        Treatment(double bleedingReduction, double restoredBlood, double shockReduction) {
            this.bleedingReduction = bleedingReduction;
            this.restoredBlood = restoredBlood;
            this.shockReduction = shockReduction;
        }
    }

    private final Treatment treatment;

    public MedicalSupplyItem(Treatment treatment, Properties properties) {
        super(properties);
        this.treatment = treatment;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (level.isClientSide) {
            return InteractionResultHolder.sidedSuccess(stack, true);
        }
        return applyTreatment(stack, player, player)
                ? InteractionResultHolder.sidedSuccess(stack, false)
                : InteractionResultHolder.fail(stack);
    }

    @Override
    public InteractionResult interactLivingEntity(
            ItemStack stack,
            Player player,
            LivingEntity target,
            InteractionHand hand
    ) {
        if (target.level().isClientSide) {
            return InteractionResult.sidedSuccess(true);
        }
        return applyTreatment(stack, player, target)
                ? InteractionResult.CONSUME
                : InteractionResult.PASS;
    }

    private boolean applyTreatment(ItemStack stack, Player user, LivingEntity target) {
        if (stack.isEmpty() || !target.isAlive() || user.getCooldowns().isOnCooldown(this)) {
            return false;
        }

        EntityProfile profile = ProfileRegistry.resolve(target);
        if (!profile.supportsBleeding()) {
            return false;
        }

        InjurySnapshot current = InjuryStorage.read(target);
        if (current.bleedingPerSecond() <= 0.0
                && current.blood() >= 100.0
                && current.shock() <= 0.0
                && current.consciousness() == ConsciousnessState.CONSCIOUS) {
            return false;
        }

        InjurySnapshot treated = InjuryRules.treat(
                current,
                treatment.bleedingReduction,
                treatment.restoredBlood,
                treatment.shockReduction,
                30.0,
                0.75
        );
        InjuryStorage.write(target, treated);
        if (!user.getAbilities().instabuild) {
            stack.shrink(1);
        }
        user.getCooldowns().addCooldown(this, 20);
        String message = treatment == Treatment.BANDAGE
                ? "Wound dressed. Bleeding reduced."
                : "First aid applied. Bleeding stabilized and blood reserve restored.";
        user.sendSystemMessage(Component.literal(message));
        if (target instanceof Player patient && patient != user) {
            patient.displayClientMessage(Component.literal("You received emergency medical treatment."), true);
        }
        if (treated.consciousness() == ConsciousnessState.CONSCIOUS
                && current.consciousness() == ConsciousnessState.INCAPACITATED) {
            target.removeEffect(net.minecraft.world.effect.MobEffects.MOVEMENT_SLOWDOWN);
            target.removeEffect(net.minecraft.world.effect.MobEffects.WEAKNESS);
        }
        return true;
    }
}