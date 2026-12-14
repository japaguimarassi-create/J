package com.originalverse.command;

import com.originalverse.domain.CharacterCatalog;
import com.originalverse.domain.CharacterProfile;
import com.originalverse.domain.CombatState;
import com.originalverse.domain.CombatStats;
import com.originalverse.entity.CreatureCatalog;
import com.originalverse.entity.OriginalVerseCreature;
import com.originalverse.entity.OriginalVerseNpc;
import com.originalverse.npc.NpcCatalog;
import com.originalverse.registry.ModEntities;
import com.originalverse.structure.StructureCatalog;
import com.originalverse.structure.StructureService;
import com.originalverse.domain.SpeciesCatalog;
import com.originalverse.domain.SpeciesDefinition;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

public final class OriginalVerseCommands {
    private OriginalVerseCommands() { }

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal("originalverse")
            .then(Commands.literal("catalog").executes(context -> showCatalog(context.getSource())))
            .then(Commands.literal("species").executes(context -> showCatalog(context.getSource())))
            .then(Commands.literal("profile").executes(context -> showProfile(context.getSource().getPlayerOrException())))
            .then(Commands.literal("choose")
                .then(Commands.argument("species", StringArgumentType.word())
                    .suggests((context, builder) -> SharedSuggestionProvider.suggest(CharacterCatalog.speciesIds(), builder))
                    .then(Commands.argument("lineage_slot", IntegerArgumentType.integer(1, 4))
                        .executes(context -> chooseSpecies(context.getSource().getPlayerOrException(),
                                StringArgumentType.getString(context, "species"),
                                IntegerArgumentType.getInteger(context, "lineage_slot"))))))
            .then(Commands.literal("hybrid")
                .then(Commands.argument("primary_species", StringArgumentType.word())
                    .suggests((context, builder) -> SharedSuggestionProvider.suggest(CharacterCatalog.speciesIds(), builder))
                    .then(Commands.argument("primary_lineage_slot", IntegerArgumentType.integer(1, 4))
                        .then(Commands.argument("secondary_species", StringArgumentType.word())
                            .suggests((context, builder) -> SharedSuggestionProvider.suggest(
                                    CharacterCatalog.compatibleSecondarySpecies(
                                            StringArgumentType.getString(context, "primary_species")), builder))
                            .then(Commands.argument("secondary_lineage_slot", IntegerArgumentType.integer(1, 4))
                                .then(Commands.argument("phenotype", StringArgumentType.word())
                                    .suggests((context, builder) -> SharedSuggestionProvider.suggest(
                                            CharacterCatalog.phenotypeIds(), builder))
                                    .executes(context -> chooseHybrid(
                                            context.getSource().getPlayerOrException(),
                                            StringArgumentType.getString(context, "primary_species"),
                                            IntegerArgumentType.getInteger(context, "primary_lineage_slot"),
                                            StringArgumentType.getString(context, "secondary_species"),
                                            IntegerArgumentType.getInteger(context, "secondary_lineage_slot"),
                                            StringArgumentType.getString(context, "phenotype")))))))))
            .then(Commands.literal("class")
                .then(Commands.argument("class_id", StringArgumentType.word())
                    .suggests((context, builder) -> SharedSuggestionProvider.suggest(CharacterCatalog.classIds(), builder))
                    .executes(context -> chooseClass(context.getSource().getPlayerOrException(),
                            StringArgumentType.getString(context, "class_id")))))
            .then(Commands.literal("profession")
                .then(Commands.argument("profession_id", StringArgumentType.word())
                    .suggests((context, builder) -> SharedSuggestionProvider.suggest(
                            CharacterCatalog.professionIds(), builder))
                    .executes(context -> chooseProfession(context.getSource().getPlayerOrException(),
                            StringArgumentType.getString(context, "profession_id")))))
            .then(Commands.literal("spawn")
                .requires(source -> source.hasPermission(2))
                .then(Commands.literal("npc")
                    .then(Commands.argument("archetype", StringArgumentType.word())
                        .suggests((context, builder) -> SharedSuggestionProvider.suggest(NpcCatalog.ids(), builder))
                        .executes(context -> spawnNpc(context.getSource(),
                                StringArgumentType.getString(context, "archetype")))))
                .then(Commands.literal("creature")
                    .then(Commands.argument("creature_id", StringArgumentType.word())
                        .suggests((context, builder) -> SharedSuggestionProvider.suggest(CreatureCatalog.ids(), builder))
                        .executes(context -> spawnCreature(context.getSource(),
                                StringArgumentType.getString(context, "creature_id"))))))
            .then(Commands.literal("structures").executes(context -> listStructures(context.getSource())))
            .then(Commands.literal("structure")
                .requires(source -> source.hasPermission(2))
                .then(Commands.argument("structure_id", StringArgumentType.word())
                    .suggests((context, builder) -> SharedSuggestionProvider.suggest(StructureCatalog.ids(), builder))
                    .executes(context -> StructureService.build(context.getSource().getPlayerOrException(),
                            StringArgumentType.getString(context, "structure_id")))))
            .then(Commands.literal("discipline")
                .then(Commands.argument("discipline_id", StringArgumentType.word())
                    .suggests((context, builder) -> SharedSuggestionProvider.suggest(
                            CharacterCatalog.energyDisciplineIds(), builder))
                    .executes(context -> chooseDiscipline(context.getSource().getPlayerOrException(),
                            StringArgumentType.getString(context, "discipline_id")))))
            .then(Commands.literal("disciplines").executes(context -> showDisciplines(context.getSource().getPlayerOrException())))
            .then(Commands.literal("combat").executes(context -> showCombat(context.getSource().getPlayerOrException())))
            .then(Commands.literal("quest").executes(context -> showQuest(context.getSource().getPlayerOrException())))
            .then(Commands.literal("clear").executes(context -> clearProfile(context.getSource().getPlayerOrException())))
        );
    }

    private static int showCatalog(CommandSourceStack source) {
        source.sendSuccess(() -> Component.literal("OriginalVerse — species and lineage slots:"), false);
        for (SpeciesDefinition species : SpeciesCatalog.all()) {
            StringBuilder line = new StringBuilder(species.displayName()).append(" [").append(species.id()).append("]");
            for (int i = 0; i < species.lineages().size(); i++) {
                line.append(" | ").append(i + 1).append(": ").append(species.lineages().get(i));
            }
            source.sendSuccess(() -> Component.literal(line.toString()), false);
        }
        source.sendSuccess(() -> Component.literal("Classes (" + CharacterCatalog.classIds().size()
                + "): " + String.join(", ", CharacterCatalog.classIds())), false);
        source.sendSuccess(() -> Component.literal("Professions (" + CharacterCatalog.professionIds().size()
                + "): " + String.join(", ", CharacterCatalog.professionIds())), false);
        source.sendSuccess(() -> Component.literal("Hybrid phenotypes: "
                + String.join(", ", CharacterCatalog.phenotypeIds())), false);
        source.sendSuccess(() -> Component.literal("Energy disciplines: "
                + String.join(", ", CharacterCatalog.energyDisciplineIds())), false);
        return SpeciesCatalog.all().size();
    }

    private static int showProfile(ServerPlayer player) {
        CharacterProfile profile = CharacterProfile.load(player);
        if (!profile.hasIdentity()) {
            player.sendSystemMessage(Component.literal(
                    "No character profile yet. Use /originalverse choose or /originalverse hybrid."));
            return 0;
        }
        SpeciesDefinition primary = SpeciesCatalog.find(profile.primarySpecies());
        String primaryLineage = primary.lineages().get(profile.primaryLineageSlot() - 1);
        player.sendSystemMessage(Component.literal("OriginalVerse character profile"));
        player.sendSystemMessage(Component.literal("Species: " + primary.displayName()
                + " | lineage: " + primaryLineage));
        if (profile.isHybrid()) {
            SpeciesDefinition secondary = SpeciesCatalog.find(profile.secondarySpecies());
            player.sendSystemMessage(Component.literal("Secondary ancestry: " + secondary.displayName()
                    + " | lineage: " + secondary.lineages().get(profile.secondaryLineageSlot() - 1)));
            player.sendSystemMessage(Component.literal("Phenotype: " + profile.phenotype()));
        }
        player.sendSystemMessage(Component.literal("Class: " + displayOrNone(profile.classId())));
        player.sendSystemMessage(Component.literal("Profession: " + displayOrNone(profile.professionId())));
        player.sendSystemMessage(Component.literal("Energy discipline: " + profile.energyDiscipline()
                + " | reserve: " + CombatState.energy(player) + "/" + CombatState.maxEnergy(player)));
        int[] stats = calculateAttributes(profile);
        player.sendSystemMessage(Component.literal("Base profile attributes — vitality: " + stats[0]
                + ", agility: " + stats[1] + ", potential: " + stats[2]));
        player.sendSystemMessage(Component.literal("Skin resource key: " + profile.skinResource()));
        player.sendSystemMessage(Component.literal("Profile attributes are active: vitality influences health, agility influences movement, and selected class roles affect combat or defense."));
        return 1;
    }

    private static int chooseSpecies(ServerPlayer player, String speciesId, int lineageSlot) {
        SpeciesDefinition species = SpeciesCatalog.find(speciesId);
        if (species == null || lineageSlot > species.lineages().size()) {
            player.sendSystemMessage(Component.literal("Unknown species or lineage slot. Check /originalverse catalog."));
            return 0;
        }
        CharacterProfile old = CharacterProfile.load(player);
        CharacterProfile.pure(speciesId, lineageSlot, old).save(player);
        CombatStats.apply(player);
        player.sendSystemMessage(Component.literal("Character ancestry saved: " + species.displayName()
                + " / " + species.lineages().get(lineageSlot - 1) + "."));
        player.sendSystemMessage(Component.literal("Visual resource: " + CharacterProfile.load(player).skinResource()));
        return 1;
    }

    private static int chooseHybrid(ServerPlayer player, String primaryId, int primarySlot,
                                    String secondaryId, int secondarySlot, String phenotype) {
        SpeciesDefinition primary = SpeciesCatalog.find(primaryId);
        SpeciesDefinition secondary = SpeciesCatalog.find(secondaryId);
        if (primary == null || secondary == null || primarySlot > 4 || secondarySlot > 4
                || !CharacterCatalog.isHybridCompatible(primaryId, secondaryId)
                || !CharacterCatalog.isValidPhenotype(phenotype)) {
            player.sendSystemMessage(Component.literal("Invalid hybrid combination. Use the suggested compatible pair and phenotype."));
            return 0;
        }
        CharacterProfile old = CharacterProfile.load(player);
        CharacterProfile.hybrid(primaryId, primarySlot, secondaryId, secondarySlot, phenotype, old).save(player);
        CombatStats.apply(player);
        player.sendSystemMessage(Component.literal("Hybrid ancestry saved: " + primary.displayName() + " + "
                + secondary.displayName() + " | " + phenotype + "."));
        player.sendSystemMessage(Component.literal("Visual resource: " + CharacterProfile.load(player).skinResource()));
        return 1;
    }

    private static int chooseDiscipline(ServerPlayer player, String disciplineId) {
        if (!CharacterCatalog.energyDisciplineIds().contains(disciplineId)) {
            player.sendSystemMessage(Component.literal("Unknown energy discipline. Use /originalverse disciplines."));
            return 0;
        }
        CharacterProfile profile = CharacterProfile.load(player);
        if (!profile.hasIdentity()) {
            player.sendSystemMessage(Component.literal("Choose a species or hybrid ancestry first."));
            return 0;
        }
        profile.withEnergyDiscipline(disciplineId).save(player);
        player.sendSystemMessage(Component.literal("Active energy discipline: " + disciplineId
                + " | reserve: " + CombatState.energy(player) + "/" + CombatState.maxEnergy(player) + "."));
        return 1;
    }

    private static int chooseClass(ServerPlayer player, String classId) {
        if (!CharacterCatalog.isValidClass(classId)) {
            player.sendSystemMessage(Component.literal("Unknown class. Use /originalverse catalog."));
            return 0;
        }
        CharacterProfile profile = CharacterProfile.load(player);
        if (!profile.hasIdentity()) {
            player.sendSystemMessage(Component.literal("Choose a species or hybrid ancestry first."));
            return 0;
        }
        profile.withClass(classId).save(player);
        CombatStats.apply(player);
        player.sendSystemMessage(Component.literal("Class saved: " + classId + "."));
        return 1;
    }

    private static int chooseProfession(ServerPlayer player, String professionId) {
        if (!CharacterCatalog.isValidProfession(professionId)) {
            player.sendSystemMessage(Component.literal("Unknown profession. Use /originalverse catalog."));
            return 0;
        }
        CharacterProfile profile = CharacterProfile.load(player);
        if (!profile.hasIdentity()) {
            player.sendSystemMessage(Component.literal("Choose a species or hybrid ancestry first."));
            return 0;
        }
        profile.withProfession(professionId).save(player);
        CombatStats.apply(player);
        player.sendSystemMessage(Component.literal("Profession saved: " + professionId + "."));
        return 1;
    }

    private static int clearProfile(ServerPlayer player) {
        player.getPersistentData().remove(CharacterProfile.NBT_KEY);
        CombatStats.apply(player);
        com.originalverse.network.NetworkHandler.syncPlayerAppearance(player);
        player.sendSystemMessage(Component.literal("OriginalVerse character profile cleared."));
        return 1;
    }


    private static int spawnNpc(CommandSourceStack source, String id) throws com.mojang.brigadier.exceptions.CommandSyntaxException {
        NpcCatalog.Definition definition = NpcCatalog.find(id);
        if (definition == null) return 0;
        ServerPlayer player = source.getPlayerOrException();
        OriginalVerseNpc npc = ModEntities.NPC.get().create(player.level());
        if (npc == null) return 0;
        npc.setArchetype(id);
        npc.moveTo(player.getX() + 1.5, player.getY(), player.getZ(), player.getYRot(), 0.0F);
        player.level().addFreshEntity(npc);
        player.sendSystemMessage(Component.literal("NPC criado: " + definition.name()
                + ". Clique com o botão direito para interagir."));
        return 1;
    }

    private static int spawnCreature(CommandSourceStack source, String id) throws com.mojang.brigadier.exceptions.CommandSyntaxException {
        CreatureCatalog.Definition definition = CreatureCatalog.find(id);
        if (definition == null) return 0;
        ServerPlayer player = source.getPlayerOrException();
        OriginalVerseCreature creature = ModEntities.CREATURE.get().create(player.level());
        if (creature == null) return 0;
        creature.setCreatureId(id);
        creature.setPersistenceRequired();
        creature.moveTo(player.getX() + 4.0, player.getY(), player.getZ(), player.getYRot(), 0.0F);
        player.level().addFreshEntity(creature);
        player.sendSystemMessage(Component.literal("Criatura criada: " + definition.name()
                + " | porte: " + definition.size() + " | habilidade: " + definition.signature() + "."));
        return 1;
    }

    private static int showDisciplines(ServerPlayer player) {
        String active = CharacterProfile.load(player).energyDiscipline();
        player.sendSystemMessage(Component.literal("OriginalVerse — independent energy reserves"));
        player.sendSystemMessage(Component.literal("Active: " + active
                + " | " + CombatState.energy(player, active) + "/" + CombatState.maxEnergy(player, active)));
        for (String id : CharacterCatalog.energyDisciplineIds()) {
            String affinity = CombatState.hasDisciplineAffinity(player, id) ? " ★ affinity" : "";
            player.sendSystemMessage(Component.literal(id + " — "
                    + CombatState.energy(player, id) + "/" + CombatState.maxEnergy(player, id) + affinity));
        }
        player.sendSystemMessage(Component.literal("Switch with /originalverse discipline <id>. Only the active reserve regenerates."));
        return CharacterCatalog.energyDisciplineIds().size();
    }

    private static int showCombat(ServerPlayer player) {
        player.sendSystemMessage(Component.literal("OriginalVerse Combat"));
        player.sendSystemMessage(Component.literal("Disciplina: " + CharacterProfile.load(player).energyDiscipline()
                + " | reserva ativa: " + CombatState.energy(player) + "/" + CombatState.maxEnergy(player)));
        player.sendSystemMessage(Component.literal("Fôlego: " + CombatState.stamina(player) + "/100"
                + " | combo: " + CombatState.combo(player) + " | treino: " + CombatState.training(player)
                + " | domínio: " + CombatState.masteryLevel(player) + "/10"));
        player.sendSystemMessage(Component.literal("Técnicas: R, F, V | Despertar: G | Defesa: C | Esquiva: X."));
        if (CombatState.isAwakened(player)) {
            player.sendSystemMessage(Component.literal("DESPERTAR ATIVO: "
                    + (CombatState.awakeningTicksRemaining(player) / 20) + "s restantes."));
        } else {
            player.sendSystemMessage(Component.literal("Despertar: 60 energia + 35 fôlego | duração: 10s | recarga: 60s."));
        }
        return 1;
    }

    private static int showQuest(ServerPlayer player) {
        String quest = CombatState.activeQuest(player);
        if (quest.isBlank()) {
            player.sendSystemMessage(Component.literal("Nenhum contrato ativo. Procure um NPC que ofereça contratos."));
        } else {
            player.sendSystemMessage(Component.literal("Contrato de caça: "
                    + CombatState.questProgress(player) + "/3 criaturas derrotadas."));
        }
        return 1;
    }


    private static int listStructures(CommandSourceStack source) {
        source.sendSuccess(() -> Component.literal("OriginalVerse — blueprints disponíveis:"), false);
        for (String id : StructureCatalog.ids()) {
            StructureCatalog.Definition definition = StructureCatalog.find(id);
            source.sendSuccess(() -> Component.literal(id + " — " + definition.name()
                    + ": " + definition.description()), false);
        }
        source.sendSuccess(() -> Component.literal("Use /originalverse structure <id> para construir à sua frente."), false);
        return StructureCatalog.ids().size();
    }

    private static int[] calculateAttributes(CharacterProfile profile) {
        SpeciesDefinition primary = SpeciesCatalog.find(profile.primarySpecies());
        if (!profile.isHybrid()) {
            return new int[] { primary.vitality(), primary.agility(), primary.potential() };
        }
        SpeciesDefinition secondary = SpeciesCatalog.find(profile.secondarySpecies());
        double primaryWeight = switch (profile.phenotype()) {
            case "primary_dominant" -> 0.70;
            case "secondary_dominant" -> 0.30;
            default -> 0.50;
        };
        int vitality = blend(primary.vitality(), secondary.vitality(), primaryWeight);
        int agility = blend(primary.agility(), secondary.agility(), primaryWeight);
        int potential = blend(primary.potential(), secondary.potential(), primaryWeight);
        if ("rare_mutation".equals(profile.phenotype())) {
            vitality = clamp(vitality - 4);
            agility = clamp(agility + 2);
            potential = clamp(potential + 4);
        }
        return new int[] { vitality, agility, potential };
    }

    private static int blend(int primary, int secondary, double weight) {
        return (int) Math.round(primary * weight + secondary * (1.0 - weight));
    }

    private static int clamp(int value) { return Math.max(0, Math.min(100, value)); }
    private static String displayOrNone(String value) { return value.isBlank() ? "not selected" : value; }
}
