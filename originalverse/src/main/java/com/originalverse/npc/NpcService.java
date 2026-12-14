package com.originalverse.npc;

import com.originalverse.domain.CharacterProfile;
import com.originalverse.domain.CombatState;
import com.originalverse.entity.OriginalVerseCreature;
import com.originalverse.entity.OriginalVerseNpc;
import com.originalverse.registry.ModEntities;
import com.originalverse.registry.ModItems;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public final class NpcService {
    private NpcService() { }

    public static void perform(ServerPlayer player, OriginalVerseNpc npc, String action) {
        if (!NpcCatalog.actions(npc.getArchetype()).contains(action)) {
            player.sendSystemMessage(Component.literal("Este NPC não oferece essa interação."));
            return;
        }
        NpcCatalog.Definition definition = NpcCatalog.find(npc.getArchetype());
        if (definition == null) return;
        switch (action) {
            case "talk" -> player.sendSystemMessage(Component.literal(definition.name() + ": " + definition.greeting()));
            case "train" -> train(player, definition.name());
            case "contract" -> contract(player);
            case "trade" -> trade(player);
            case "heal" -> heal(player);
            case "guide" -> guide(player);
            case "trial" -> trial(player, npc);
            default -> player.sendSystemMessage(Component.literal("Interação indisponível."));
        }
    }

    private static void train(ServerPlayer player, String mentor) {
        if (!CharacterProfile.load(player).hasIdentity()) {
            player.sendSystemMessage(Component.literal("Crie um personagem antes de treinar."));
            return;
        }
        if (!CombatState.spendEnergy(player, 18)) {
            player.sendSystemMessage(Component.literal("Reserva insuficiente. Recupere sua energia antes do treino."));
            return;
        }
        CombatState.addTraining(player, 1);
        player.giveExperiencePoints(12);
        player.sendSystemMessage(Component.literal(mentor + " concluiu uma sessão de treino. Treinos registrados: "
                + CombatState.training(player) + "."));
    }

    private static void contract(ServerPlayer player) {
        if (!CombatState.activeQuest(player).isBlank()) {
            player.sendSystemMessage(Component.literal("Contrato ativo: " + CombatState.questProgress(player) + "/3 criaturas derrotadas."));
            return;
        }
        CombatState.startHuntQuest(player);
        player.sendSystemMessage(Component.literal("Novo contrato: derrote 3 criaturas do OriginalVerse. Recompensa: XP e esmeraldas."));
    }

    private static void trade(ServerPlayer player) {
        if (!consume(player, Items.EMERALD, 8)) {
            player.sendSystemMessage(Component.literal("A troca exige 8 esmeraldas."));
            return;
        }
        player.getInventory().add(new ItemStack(ModItems.LINEAGE_TOKEN.get(), 1));
        player.sendSystemMessage(Component.literal("Troca concluída: você recebeu 1 Token de Linhagem."));
    }

    private static void heal(ServerPlayer player) {
        if (!consume(player, Items.EMERALD, 3)) {
            player.sendSystemMessage(Component.literal("O tratamento exige 3 esmeraldas."));
            return;
        }
        player.heal(player.getMaxHealth());
        player.sendSystemMessage(Component.literal("Seus ferimentos foram tratados."));
    }

    private static void guide(ServerPlayer player) {
        player.sendSystemMessage(Component.literal("Controles: clique esquerdo = ataque básico; R = Técnica I; F = Técnica II; C = guarda; X = esquiva. Os atalhos podem ser remapeados em Opções > Controles."));
    }

    private static void trial(ServerPlayer player, OriginalVerseNpc npc) {
        OriginalVerseCreature creature = ModEntities.CREATURE.get().create(player.level());
        if (creature == null) {
            player.sendSystemMessage(Component.literal("Não foi possível iniciar o desafio neste mundo."));
            return;
        }
        creature.setCreatureId("void_sentinel");
        creature.moveTo(npc.getX() + 3.0, npc.getY(), npc.getZ(), npc.getYRot() + 180.0F, 0.0F);
        player.level().addFreshEntity(creature);
        player.sendSystemMessage(Component.literal("O Void Sentinel foi convocado. Prepare-se para o desafio."));
    }

    private static boolean consume(ServerPlayer player, Item item, int amount) {
        if (player.getInventory().countItem(item) < amount) return false;
        int remaining = amount;
        for (int slot = 0; slot < player.getInventory().getContainerSize() && remaining > 0; slot++) {
            ItemStack stack = player.getInventory().getItem(slot);
            if (!stack.is(item)) continue;
            int used = Math.min(remaining, stack.getCount());
            stack.shrink(used);
            remaining -= used;
        }
        return remaining == 0;
    }
}
