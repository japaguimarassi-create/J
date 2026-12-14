package com.originalverse.events;

import com.originalverse.combat.CombatService;
import com.originalverse.domain.CharacterProfile;
import com.originalverse.domain.CombatState;
import com.originalverse.domain.CombatStats;
import com.originalverse.entity.OriginalVerseCreature;
import com.originalverse.entity.OriginalVerseNpc;
import com.originalverse.entity.CreatureSpawnDirector;
import net.minecraftforge.event.entity.living.MobSpawnEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

public final class GameplayEvents {
    @SubscribeEvent
    public void onCreatureSpawnFinalize(MobSpawnEvent.FinalizeSpawn event) {
        if (!(event.getEntity() instanceof OriginalVerseCreature creature)
                || !(creature.level() instanceof net.minecraft.server.level.ServerLevel serverLevel)) return;
        if (event.getSpawnType() != net.minecraft.world.entity.MobSpawnType.NATURAL
                && event.getSpawnType() != net.minecraft.world.entity.MobSpawnType.CHUNK_GENERATION) return;
        String archetype = CreatureSpawnDirector.choose(serverLevel, creature.blockPosition(), serverLevel.getRandom());
        creature.setCreatureId(archetype);
    }

    @SubscribeEvent
    public void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || event.player.level().isClientSide) return;
        if (event.player instanceof ServerPlayer player) CombatState.tick(player);
    }

    @SubscribeEvent
    public void onLivingHurt(LivingHurtEvent event) {
        if (event.getEntity().level().isClientSide) return;
        if (event.getEntity() instanceof OriginalVerseNpc
                && event.getSource().getEntity() instanceof ServerPlayer) {
            event.setCanceled(true);
            return;
        }
        if (event.getEntity() instanceof ServerPlayer defender) CombatService.defend(defender, event);
        if (event.getSource().getEntity() instanceof ServerPlayer attacker
                && event.getSource().getDirectEntity() == attacker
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
            if (completed) player.sendSystemMessage(Component.literal(
                    "Contrato concluído: caça de criaturas. Recompensa recebida."));
            else if (!CombatState.activeQuest(player).isBlank()) {
                player.sendSystemMessage(Component.literal("Contrato: " + CombatState.questProgress(player)
                        + "/3 criaturas derrotadas."));
            }
        }
    }

    @SubscribeEvent
    public void onLogin(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            CombatStats.apply(player);
            CombatState.energy(player);
            CombatState.stamina(player);
            com.originalverse.network.NetworkHandler.syncCombat(player);
        }
    }
}
