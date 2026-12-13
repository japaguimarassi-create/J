package com.originalverse.events;

import com.originalverse.combat.CombatService;
import com.originalverse.domain.CombatState;
import com.originalverse.domain.CombatStats;
import com.originalverse.domain.CharacterProfile;
import com.originalverse.entity.OriginalVerseCreature;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.entity.player.PlayerEvent.PlayerLoggedInEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

public final class GameplayEvents {
    @SubscribeEvent
    public void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || event.player.level().isClientSide) return;
        if (event.player instanceof ServerPlayer player) CombatState.tick(player);
    }

    @SubscribeEvent
    public void onLivingHurt(LivingHurtEvent event) {
        if (event.getEntity().level().isClientSide) return;
        if (event.getEntity() instanceof ServerPlayer defender) CombatService.defend(defender, event);
        if (event.getSource().getEntity() instanceof ServerPlayer attacker
                && CharacterProfile.load(attacker).hasIdentity()) {
            event.setAmount(event.getAmount() * CombatService.comboMultiplier(attacker));
        }
    }

    @SubscribeEvent
    public void onLivingDeath(LivingDeathEvent event) {
        if (event.getEntity().level().isClientSide) return;
        if (event.getSource().getEntity() instanceof ServerPlayer player
                && event.getEntity() instanceof OriginalVerseCreature) {
            boolean completed = CombatState.advanceHuntQuest(player);
            if (completed) player.sendSystemMessage(net.minecraft.network.chat.Component.literal(
                    "Contrato concluído: caça de criaturas. Recompensa recebida."));
            else if (!CombatState.activeQuest(player).isBlank()) {
                player.sendSystemMessage(net.minecraft.network.chat.Component.literal(
                        "Contrato: " + CombatState.questProgress(player) + "/3 criaturas derrotadas."));
            }
        }
    }

    @SubscribeEvent
    public void onLogin(PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            CombatStats.apply(player);
            CombatState.tick(player);
        }
    }

    @SubscribeEvent
    public void onClone(PlayerEvent.Clone event) {
        event.getOriginal().getPersistentData().getCompound(CombatState.NBT_KEY);
        if (event.getOriginal().getPersistentData().contains(CombatState.NBT_KEY)) {
            CombatState.restoreData(event.getEntity(),
                    event.getOriginal().getPersistentData().getCompound(CombatState.NBT_KEY));
        }
        CombatStats.apply(event.getEntity());
    }
}
