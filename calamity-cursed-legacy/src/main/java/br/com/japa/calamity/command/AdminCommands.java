package br.com.japa.calamity.command;

import br.com.japa.calamity.data.CalamityData;
import br.com.japa.calamity.vow.VowCatalog;
import br.com.japa.calamity.vow.VowOption;
import br.com.japa.calamity.vow.VowEngine;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.LongArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;

import java.util.Collection;

public final class AdminCommands {
    private static final SuggestionProvider<CommandSourceStack> STAT_SUGGESTIONS =
            (context, builder) -> SharedSuggestionProvider.suggest(
                    new String[]{"ce", "maxce", "output", "curselevel", "links"}, builder);
    private static final SuggestionProvider<CommandSourceStack> IDENTITY_SUGGESTIONS =
            (context, builder) -> SharedSuggestionProvider.suggest(
                    new String[]{"limitless", "shrine", "blood_manipulation", "ten_shadows",
                            "boogie_woogie", "projection_sorcery", "copy", "disaster_flames",
                            "inverse", "cursed_spirit_manipulation", "technique_extinguishment"}, builder);
    private static final SuggestionProvider<CommandSourceStack> VOW_SUGGESTIONS =
            (context, builder) -> SharedSuggestionProvider.suggest(
                    java.util.stream.Stream.concat(
                            VowCatalog.sacrifices().keySet().stream(),
                            VowCatalog.rewards().keySet().stream()).toArray(String[]::new), builder);

    private AdminCommands() {
    }

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        LiteralArgumentBuilder<CommandSourceStack> yen = Commands.literal("yen")
                .requires(source -> source.hasPermission(2));
        addYenOperation(yen, "set");
        addYenOperation(yen, "add");
        addYenOperation(yen, "take");
        yen.then(Commands.literal("get")
                .then(Commands.argument("targets", EntityArgument.entities())
                        .executes(context -> getYen(context.getSource(),
                                EntityArgument.getEntities(context, "targets")))));
        dispatcher.register(yen);

        dispatcher.register(Commands.literal("calamity")
                .then(Commands.literal("profile")
                        .executes(context -> showProfile(context.getSource(),
                                java.util.List.of(context.getSource().getEntityOrException()))))
                .then(Commands.literal("vows")
                        .executes(context -> listVows(context.getSource())))
                .then(Commands.literal("admin")
                        .requires(source -> source.hasPermission(2))
                        .then(buildStatsCommands())
                        .then(buildIdentityCommands())
                        .then(buildVowCommands())
                        .then(Commands.literal("reset")
                                .then(Commands.argument("targets", EntityArgument.entities())
                                        .executes(context -> reset(context.getSource(),
                                                EntityArgument.getEntities(context, "targets")))))));
    }

    private static void addYenOperation(LiteralArgumentBuilder<CommandSourceStack> root, String operation) {
        root.then(Commands.literal(operation)
                .then(Commands.argument("targets", EntityArgument.entities())
                        .then(Commands.argument("amount", LongArgumentType.longArg(0, CalamityData.MAX_YEN))
                                .executes(context -> changeYen(
                                        context.getSource(),
                                        EntityArgument.getEntities(context, "targets"),
                                        LongArgumentType.getLong(context, "amount"),
                                        operation)))));
    }

    private static int changeYen(CommandSourceStack source, Collection<? extends Entity> targets,
                                 long amount, String operation) {
        for (Entity entity : targets) {
            long current = CalamityData.getYen(entity);
            long next = switch (operation) {
                case "set" -> amount;
                case "add" -> current > CalamityData.MAX_YEN - amount
                        ? CalamityData.MAX_YEN : current + amount;
                case "take" -> Math.max(0L, current - amount);
                default -> current;
            };
            CalamityData.setYen(entity, next);
        }
        source.sendSuccess(() -> Component.literal(
                "Calamity: " + operation + " ¥" + amount + " for " + targets.size() + " target(s)."), true);
        return targets.size();
    }

    private static int getYen(CommandSourceStack source, Collection<? extends Entity> targets) {
        for (Entity entity : targets) {
            source.sendSuccess(() -> Component.literal(
                    entity.getName().getString() + ": ¥" + CalamityData.getYen(entity)), false);
        }
        return targets.size();
    }

    private static LiteralArgumentBuilder<CommandSourceStack> buildStatsCommands() {
        LiteralArgumentBuilder<CommandSourceStack> stats = Commands.literal("stats");
        for (String operation : new String[]{"set", "add", "take"}) {
            stats.then(Commands.literal(operation)
                    .then(Commands.argument("field", StringArgumentType.word())
                            .suggests(STAT_SUGGESTIONS)
                            .then(Commands.argument("targets", EntityArgument.entities())
                                    .then(Commands.argument("value", LongArgumentType.longArg(0, CalamityData.MAX_CE))
                                            .executes(context -> changeStat(
                                                    context.getSource(),
                                                    StringArgumentType.getString(context, "field"),
                                                    EntityArgument.getEntities(context, "targets"),
                                                    LongArgumentType.getLong(context, "value"),
                                                    operation))))));
        }
        return stats;
    }

    private static int changeStat(CommandSourceStack source, String field,
                                  Collection<? extends Entity> targets, long value, String operation) {
        if (!java.util.Set.of("ce", "maxce", "output", "curselevel", "links").contains(field)) {
            source.sendFailure(Component.literal("Unknown stat. Use: ce, maxce, output, curselevel, links."));
            return 0;
        }
        for (Entity entity : targets) {
            long current = CalamityData.getStat(entity, field);
            long requested = switch (operation) {
                case "set" -> value;
                case "add" -> current > Long.MAX_VALUE - value ? Long.MAX_VALUE : current + value;
                case "take" -> Math.max(0L, current - value);
                default -> current;
            };
            CalamityData.setStat(entity, field, requested);
        }
        source.sendSuccess(() -> Component.literal(
                "Calamity: " + operation + " " + field + " by/value " + value
                        + " for " + targets.size() + " target(s)."), true);
        return targets.size();
    }

    private static LiteralArgumentBuilder<CommandSourceStack> buildIdentityCommands() {
        LiteralArgumentBuilder<CommandSourceStack> identity = Commands.literal("identity");
        for (String key : new String[]{"technique", "clan", "path"}) {
            identity.then(Commands.literal(key)
                    .then(Commands.literal("set")
                            .then(Commands.argument("targets", EntityArgument.entities())
                                    .then(Commands.argument("id", StringArgumentType.word())
                                            .suggests(IDENTITY_SUGGESTIONS)
                                            .executes(context -> setIdentity(
                                                    context.getSource(),
                                                    EntityArgument.getEntities(context, "targets"),
                                                    key,
                                                    StringArgumentType.getString(context, "id")))))));
        }
        return identity;
    }

    private static int setIdentity(CommandSourceStack source, Collection<? extends Entity> targets,
                                   String key, String id) {
        for (Entity entity : targets) {
            CalamityData.setIdentity(entity, key, id);
        }
        source.sendSuccess(() -> Component.literal(
                "Calamity: set " + key + " to " + id + " for " + targets.size() + " target(s)."), true);
        return targets.size();
    }

    private static LiteralArgumentBuilder<CommandSourceStack> buildVowCommands() {
        LiteralArgumentBuilder<CommandSourceStack> vow = Commands.literal("vow");
        vow.then(Commands.literal("grant")
                .then(Commands.argument("targets", EntityArgument.entities())
                        .then(Commands.argument("id", StringArgumentType.word())
                                .suggests(VOW_SUGGESTIONS)
                                .executes(context -> grantVow(
                                        context.getSource(),
                                        EntityArgument.getEntities(context, "targets"),
                                        StringArgumentType.getString(context, "id"))))));
        vow.then(Commands.literal("remove")
                .then(Commands.argument("targets", EntityArgument.entities())
                        .then(Commands.argument("id", StringArgumentType.word())
                                .suggests(VOW_SUGGESTIONS)
                                .executes(context -> removeVow(
                                        context.getSource(),
                                        EntityArgument.getEntities(context, "targets"),
                                        StringArgumentType.getString(context, "id"))))));
        vow.then(Commands.literal("clear")
                .then(Commands.argument("targets", EntityArgument.entities())
                        .executes(context -> clearVows(
                                context.getSource(), EntityArgument.getEntities(context, "targets")))));
        vow.then(Commands.literal("forge")
                .then(Commands.argument("targets", EntityArgument.entities())
                        .then(Commands.argument("name", StringArgumentType.string())
                                .then(Commands.argument("sacrifice", StringArgumentType.word())
                                        .suggests((context, builder) -> SharedSuggestionProvider.suggest(
                                                VowCatalog.sacrifices().keySet(), builder))
                                        .then(Commands.argument("reward", StringArgumentType.word())
                                                .suggests((context, builder) -> SharedSuggestionProvider.suggest(
                                                        VowCatalog.rewards().keySet(), builder))
                                                .then(Commands.argument("activation", StringArgumentType.word())
                                                        .suggests((context, builder) -> SharedSuggestionProvider.suggest(
                                                                VowCatalog.ACTIVATIONS, builder))
                                                        .then(Commands.argument("duration", StringArgumentType.word())
                                                                .suggests((context, builder) -> SharedSuggestionProvider.suggest(
                                                                        VowCatalog.DURATIONS, builder))
                                                                .then(Commands.argument("scope", StringArgumentType.word())
                                                                        .suggests((context, builder) -> SharedSuggestionProvider.suggest(
                                                                                VowCatalog.TARGETS, builder))
                                                                        .then(Commands.argument("condition", StringArgumentType.word())
                                                                                .suggests((context, builder) -> SharedSuggestionProvider.suggest(
                                                                                        java.util.stream.Stream.concat(
                                                                                                java.util.stream.Stream.of("none"),
                                                                                                VowCatalog.CONDITIONS.stream()).toArray(String[]::new), builder))
                                                                                .then(Commands.argument("move", StringArgumentType.word())
                                                                                        .executes(context -> forgeVow(
                                                                                                context.getSource(),
                                                                                                EntityArgument.getEntities(context, "targets"),
                                                                                                StringArgumentType.getString(context, "name"),
                                                                                                StringArgumentType.getString(context, "sacrifice"),
                                                                                                StringArgumentType.getString(context, "reward"),
                                                                                                StringArgumentType.getString(context, "activation"),
                                                                                                StringArgumentType.getString(context, "duration"),
                                                                                                StringArgumentType.getString(context, "scope"),
                                                                                                StringArgumentType.getString(context, "condition"),
                                                                                                StringArgumentType.getString(context, "move")))))))))))));
        return vow;
    }

    private static int forgeVow(CommandSourceStack source, Collection<? extends Entity> targets,
                                String name, String sacrifice, String reward, String activation,
                                String duration, String scope, String condition, String move) {
        int created = 0;
        for (Entity entity : targets) {
            try {
                VowEngine.create(entity, name, sacrifice, reward, activation, duration, scope, condition, move);
                created++;
            } catch (IllegalArgumentException exception) {
                source.sendFailure(Component.literal(entity.getName().getString() + ": " + exception.getMessage()));
            }
        }
        int total = created;
        source.sendSuccess(() -> Component.literal(
                "Calamity: forged " + total + " custom vow(s)."), true);
        return created;
    }

    private static int grantVow(CommandSourceStack source, Collection<? extends Entity> targets, String id) {
        if (VowCatalog.sacrifice(id).isEmpty() && VowCatalog.reward(id).isEmpty()) {
            source.sendFailure(Component.literal("Unknown vow option: " + id));
            return 0;
        }
        int changed = 0;
        for (Entity entity : targets) {
            if (CalamityData.addVow(entity, id)) {
                changed++;
            }
        }
        int result = changed;
        source.sendSuccess(() -> Component.literal(
                "Calamity: granted option " + id + " to " + result + " target(s)."), true);
        return changed;
    }

    private static int removeVow(CommandSourceStack source, Collection<? extends Entity> targets, String id) {
        int changed = 0;
        for (Entity entity : targets) {
            if (CalamityData.removeVow(entity, id)) {
                changed++;
            }
        }
        int result = changed;
        source.sendSuccess(() -> Component.literal(
                "Calamity: removed option " + id + " from " + result + " target(s)."), true);
        return changed;
    }

    private static int clearVows(CommandSourceStack source, Collection<? extends Entity> targets) {
        targets.forEach(CalamityData::clearVows);
        source.sendSuccess(() -> Component.literal(
                "Calamity: cleared active vow options for " + targets.size() + " target(s)."), true);
        return targets.size();
    }

    private static int listVows(CommandSourceStack source) {
        source.sendSuccess(() -> Component.literal("=== CALAMITY-INSPIRED BINDING VOW OPTIONS ==="), false);
        for (VowOption option : VowCatalog.sacrifices().values()) {
            source.sendSuccess(() -> Component.literal(
                    "GIVE " + option.id() + " [" + option.links() + " links]: " + option.title()), false);
        }
        for (VowOption option : VowCatalog.rewards().values()) {
            source.sendSuccess(() -> Component.literal(
                    "ASK " + option.id() + " [" + option.links() + " links]: " + option.title()), false);
        }
        source.sendSuccess(() -> Component.literal(
                "Activation: always, fight_toggle, hold, conditional | Duration: ten_seconds, until_death_or_logout, permanent | Target: body, move"), false);
        return VowCatalog.sacrifices().size() + VowCatalog.rewards().size();
    }

    private static int showProfile(CommandSourceStack source, Collection<? extends Entity> targets) {
        for (Entity entity : targets) {
            source.sendSuccess(() -> Component.literal("=== " + entity.getName().getString() + " ==="), false);
            source.sendSuccess(() -> Component.literal(
                    "Yen: ¥" + CalamityData.getYen(entity)
                            + " | CE: " + CalamityData.getStat(entity, "ce") + "/"
                            + CalamityData.getStat(entity, "maxce")
                            + " | Output: " + CalamityData.getStat(entity, "output") + "%"), false);
            source.sendSuccess(() -> Component.literal(
                    "Curse level: " + CalamityData.getStat(entity, "curselevel")
                            + " | Vow links: " + CalamityData.getStat(entity, "links")), false);
            source.sendSuccess(() -> Component.literal(
                    "Technique: " + CalamityData.getIdentity(entity, "technique")
                            + " | Clan: " + CalamityData.getIdentity(entity, "clan")
                            + " | Path: " + CalamityData.getIdentity(entity, "path")), false);
        }
        return targets.size();
    }

    private static int reset(CommandSourceStack source, Collection<? extends Entity> targets) {
        targets.forEach(CalamityData::reset);
        source.sendSuccess(() -> Component.literal(
                "Calamity: reset profiles for " + targets.size() + " target(s)."), true);
        return targets.size();
    }
}
