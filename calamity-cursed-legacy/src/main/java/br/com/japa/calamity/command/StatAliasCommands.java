package br.com.japa.calamity.command;

import br.com.japa.calamity.data.CalamityData;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.LongArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;

import java.util.Collection;

public final class StatAliasCommands {
    private StatAliasCommands() {
    }

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        registerStat(dispatcher, "ce", "ce");
        registerStat(dispatcher, "maxce", "maxce");
        registerStat(dispatcher, "output", "output");
        registerStat(dispatcher, "curselevel", "curselevel");
        registerStat(dispatcher, "vowlinks", "links");
    }

    private static void registerStat(CommandDispatcher<CommandSourceStack> dispatcher,
                                     String commandName, String field) {
        LiteralArgumentBuilder<CommandSourceStack> root = Commands.literal(commandName)
                .requires(source -> source.hasPermission(2));
        for (String operation : new String[]{"set", "add", "take"}) {
            root.then(Commands.literal(operation)
                    .then(Commands.argument("targets", EntityArgument.entities())
                            .then(Commands.argument("value", LongArgumentType.longArg(0, CalamityData.MAX_CE))
                                    .executes(context -> apply(
                                            context.getSource(),
                                            EntityArgument.getEntities(context, "targets"),
                                            LongArgumentType.getLong(context, "value"),
                                            operation,
                                            field)))));
        }
        dispatcher.register(root);
    }

    private static int apply(CommandSourceStack source, Collection<? extends Entity> targets,
                             long value, String operation, String field) {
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
                "Calamity: " + operation + " " + field + " for " + targets.size() + " target(s)."), true);
        return targets.size();
    }
}
