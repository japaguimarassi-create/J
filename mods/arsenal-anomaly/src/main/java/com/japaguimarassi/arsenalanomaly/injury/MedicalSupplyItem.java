package com.japaguimarassi.arsenalanomaly.injury;

import com.japaguimarassi.arsenalanomaly.config.ArsenalConfig;
import com.japaguimarassi.arsenalanomaly.effect.ModEffects;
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
        BANDAGE(0.65, 4.0, 0.05, 2.0F, 2),
        FIRST_AID_KIT(1.0, 30.0, 0.35, 8.0F, 5);

        private final double bleedingReduction;
        private final double restoredBlood;
        private final double shockReduction;
        private final float restoredHealth;
        private final int woundCarePoints;

        Treatment(double bleedingReduction, double restoredBlood, double shockReduction, float restoredHealth, int woundCarePoints) {
            this.bleedingReduction = bleedingReduction;
            this.restoredBlood = restoredBlood;
            this.shockReduction = shockReduction;
            this.restoredHealth = restoredHealth;
            this.woundCarePoints = woundCarePoints;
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
        boolean noActiveInjury = current.bleedingPerSecond() <= 0.0
                && current.blood() >= 100.0
                && current.shock() <= 0.0
                && current.consciousness() == ConsciousnessState.CONSCIOUS
                && InjuryStorage.totalWounds(target) == 0;
        boolean needsHealth = target.getHealth() < target.getMaxHealth();
        if (noActiveInjury && !needsHealth) {
            return false;
        }

        InjurySnapshot treated = InjuryRules.treat(
                current,
                treatment.bleedingReduction,
                treatment.restoredBlood,
                treatment.shockReduction,
                ArsenalConfig.INCAPACITATION_BLOOD_THRESHOLD.get(),
                ArsenalConfig.SHOCK_THRESHOLD.get()
        );
        InjuryStorage.write(target, treated);
        InjuryStorage.reduceWounds(target, treatment.woundCarePoints);
        target.heal(treatment.restoredHealth);
        if (!user.getAbilities().instabuild) {
            stack.shrink(1);
        }
        user.getCooldowns().addCooldown(this, 20);
        String messageKey = treatment == Treatment.BANDAGE
                ? "message.arsenalanomaly.bandage_used"
                : "message.arsenalanomaly.first_aid_used";
        user.sendSystemMessage(Component.translatable(messageKey));
        if (target instanceof Player patient && patient != user) {
            patient.displayClientMessage(Component.translatable("message.arsenalanomaly.received_aid"), true);
        }
        if (treated.consciousness() == ConsciousnessState.CONSCIOUS
                && current.consciousness() == ConsciousnessState.INCAPACITATED) {
            target.removeEffect(ModEffects.INCAPACITATED.get());
            target.removeEffect(ModEffects.LEG_INJURY.get());
        }
        return true;
    }
}