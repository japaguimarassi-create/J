package com.japaguimarassi.arsenalanomaly.injury;

import com.japaguimarassi.arsenalanomaly.config.ArsenalConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.entity.player.AttackEntityEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

public final class InjuryRecoveryEvents {
    @SubscribeEvent
    public void onBedInteraction(PlayerInteractEvent.RightClickBlock event) {
        Player player = event.getEntity();
        if (event.getLevel().isClientSide || !ArsenalConfig.BED_RECOVERY_ENABLED.get()) {
            return;
        }

        BlockPos position = event.getPos();
        if (!event.getLevel().getBlockState(position).is(BlockTags.BEDS)) {
            return;
        }

        InjurySnapshot current = InjuryStorage.read(player);
        if (current.consciousness() != ConsciousnessState.INCAPACITATED) {
            return;
        }

        InjurySnapshot recovered = InjuryRules.recover(current, ArsenalConfig.BED_RECOVERY_BLOOD.get());
        InjuryStorage.write(player, recovered);
        InjuryStorage.clearWounds(player);
        clearDownedEffects(player);
        player.setHealth(Math.max(1.0F, player.getHealth()));
        player.setDeltaMovement(0.0, 0.0, 0.0);
        player.displayClientMessage(Component.literal("You recovered enough to regain consciousness. Bleeding has been stabilized."), true);
        event.setCanceled(true);
        event.setCancellationResult(InteractionResult.SUCCESS);
    }

    @SubscribeEvent
    public void onAttackWhileDowned(AttackEntityEvent event) {
        if (InjuryStorage.read(event.getEntity()).consciousness() == ConsciousnessState.INCAPACITATED) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public void onItemUseWhileDowned(PlayerInteractEvent.RightClickItem event) {
        if (event.getLevel().isClientSide) {
            return;
        }
        Player player = event.getEntity();
        if (InjuryStorage.read(player).consciousness() == ConsciousnessState.INCAPACITATED) {
            ItemStack held = player.getItemInHand(event.getHand());
            if (!(held.getItem() instanceof MedicalSupplyItem)) {
                event.setCanceled(true);
                event.setCancellationResult(InteractionResult.FAIL);
            }
        }
    }

    private static void clearDownedEffects(Player player) {
        player.removeEffect(MobEffects.MOVEMENT_SLOWDOWN);
        player.removeEffect(MobEffects.WEAKNESS);
    }
}
