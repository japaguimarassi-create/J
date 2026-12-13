package com.originalverse.command;

import com.originalverse.domain.CharacterCatalog;
import com.originalverse.domain.CharacterProfile;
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
        int[] stats = calculateAttributes(profile);
        player.sendSystemMessage(Component.literal("Base profile attributes — vitality: " + stats[0]
                + ", agility: " + stats[1] + ", potential: " + stats[2]));
        player.sendSystemMessage(Component.literal("Skin resource key: " + profile.skinResource()));
        player.sendSystemMessage(Component.literal("The profile is saved; attributes are currently descriptive and do not yet alter combat."));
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
        player.sendSystemMessage(Component.literal("Hybrid ancestry saved: " + primary.displayName() + " + "
                + secondary.displayName() + " | " + phenotype + "."));
        player.sendSystemMessage(Component.literal("Visual resource: " + CharacterProfile.load(player).skinResource()));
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
        player.sendSystemMessage(Component.literal("Profession saved: " + professionId + "."));
        return 1;
    }

    private static int clearProfile(ServerPlayer player) {
        player.getPersistentData().remove(CharacterProfile.NBT_KEY);
        player.sendSystemMessage(Component.literal("OriginalVerse character profile cleared."));
        return 1;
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
