package com.originalverse.command;

import com.originalverse.domain.SpeciesCatalog;
import com.mojang.brigadier.CommandDispatcher;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;

public final class OriginalVerseCommands {
    private OriginalVerseCommands() { }
    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal("originalverse")
            .then(Commands.literal("catalog").executes(context -> {
                var source = context.getSource();
                source.sendSuccess(() -> Component.literal("OriginalVerse Beta 0.0.1 — species catalog"), false);
                SpeciesCatalog.all().forEach(species -> source.sendSuccess(
                    () -> Component.literal(species.displayName() + " | lineages: "
                        + String.join(", ", species.lineages()) + " | affinity: "
                        + species.naturalAffinity().name().toLowerCase()), false));
                return SpeciesCatalog.all().size();
            })));
    }
}
