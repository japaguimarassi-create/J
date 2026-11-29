package br.com.japa.dbzur.core.commands;

import br.com.japa.dbzur.DragonBlockZUltraRemake;
import br.com.japa.dbzur.core.content.MechanicDefinition;
import br.com.japa.dbzur.core.content.MechanicsCatalog;
import br.com.japa.dbzur.core.forms.TransformationService;
import br.com.japa.dbzur.core.progression.LongStat;
import br.com.japa.dbzur.core.progression.ProgressionCapability;
import br.com.japa.dbzur.core.progression.TrainingService;
import br.com.japa.dbzur.core.techniques.TechniqueService;
import com.mojang.brigadier.arguments.LongArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

import java.util.Map;

public final class DBZURCommands {
    private DBZURCommands() {
    }

    @SubscribeEvent
    public static void register(RegisterCommandsEvent event) {
        event.getDispatcher().register(
            Commands.literal("dbzur")
                .then(Commands.literal("profile").executes(context -> {
                    ServerPlayer player = context.getSource().getPlayerOrException();
                    player.getCapability(ProgressionCapability.PLAYER).ifPresent(data ->
                        player.sendSystemMessage(Component.literal(
                            "Race: " + data.getRaceId()
                                + " | Class: " + data.getClassId()
                                + " | Form: " + (data.getActiveFormId().isEmpty() ? "none" : data.getActiveFormId())
                                + " | Power: " + data.getValue(LongStat.POWER_LEVEL)
                                + " | TP: " + data.getValue(LongStat.TRAINING_POINTS)
                                + " | Ki: " + data.getValue(LongStat.KI_CURRENT) + "/" + data.getValue(LongStat.KI_MAXIMUM)
                                + " | Stamina: " + data.getValue(LongStat.STAMINA_CURRENT) + "/" + data.getValue(LongStat.STAMINA_MAXIMUM)
                        ))
                    );
                    return 1;
                }))
                .then(Commands.literal("catalog").executes(context -> {
                    StringBuilder summary = new StringBuilder("Loaded mechanics: ");
                    boolean first = true;
                    for (Map.Entry<String, java.util.List<MechanicDefinition>> entry : MechanicsCatalog.snapshot().entrySet()) {
                        if (!first) {
                            summary.append(", ");
                        }
                        summary.append(entry.getKey()).append("=").append(entry.getValue().size());
                        first = false;
                    }
                    context.getSource().sendSuccess(() -> Component.literal(summary.toString()), false);
                    return 1;
                }))
                .then(Commands.literal("race")
                    .then(Commands.argument("id", StringArgumentType.word()).executes(context -> {
                        ServerPlayer player = context.getSource().getPlayerOrException();
                        String raceId = StringArgumentType.getString(context, "id");
                        ResourceLocation id = parseId(raceId);
                        MechanicDefinition race = id == null ? null : MechanicsCatalog.find("races", id);
                        if (race == null) {
                            player.sendSystemMessage(Component.literal("Unknown race: " + raceId));
                            return 0;
                        }
                        player.getCapability(ProgressionCapability.PLAYER).ifPresent(data -> {
                            data.setRaceId(id.getPath());
                            var baseStats = race.objectValue("base_stats");
                            baseStats.entrySet().forEach(entry -> LongStat.byKey(entry.getKey()).ifPresent(stat -> {
                                if (entry.getValue().isJsonPrimitive() && entry.getValue().getAsJsonPrimitive().isNumber()) {
                                    data.setValue(stat, Math.max(data.getValue(stat), entry.getValue().getAsLong()));
                                }
                            }));
                            data.setValue(LongStat.KI_MAXIMUM, race.longValue("ki_capacity", 1000L));
                            data.setValue(LongStat.STAMINA_MAXIMUM, race.longValue("stamina_capacity", 1000L));
                            data.setValue(LongStat.KI_CURRENT, data.getValue(LongStat.KI_MAXIMUM));
                            data.setValue(LongStat.STAMINA_CURRENT, data.getValue(LongStat.STAMINA_MAXIMUM));
                            player.sendSystemMessage(Component.literal("Race selected: " + race.name()));
                        });
                        return 1;
                    })))
                .then(Commands.literal("train")
                    .then(Commands.argument("stat", StringArgumentType.word())
                        .then(Commands.argument("units", LongArgumentType.longArg(1L, 1_000_000L)).executes(context -> {
                            ServerPlayer player = context.getSource().getPlayerOrException();
                            String key = StringArgumentType.getString(context, "stat");
                            LongStat stat = LongStat.byKey(key).orElse(null);
                            if (stat == null) {
                                player.sendSystemMessage(Component.literal("Unknown stat key."));
                                return 0;
                            }
                            player.getCapability(ProgressionCapability.PLAYER).ifPresent(data -> {
                                TrainingService.Result result = TrainingService.train(data, stat, LongArgumentType.getLong(context, "units"), 1L, 1L);
                                player.sendSystemMessage(Component.literal(
                                    result.success()
                                        ? "Training complete. Cost: " + result.cost() + " TP. New value: " + result.resultingValue()
                                        : "Training rejected: " + result.reason()
                                ));
                            });
                            return 1;
                        }))))
                .then(Commands.literal("transform")
                    .then(Commands.argument("id", StringArgumentType.word()).executes(context -> {
                        ServerPlayer player = context.getSource().getPlayerOrException();
                        String id = StringArgumentType.getString(context, "id");
                        player.getCapability(ProgressionCapability.PLAYER).ifPresent(data -> {
                            TransformationService.Result result = TransformationService.activate(data, id);
                            player.sendSystemMessage(Component.literal(
                                result.success() ? "Transformation active: " + result.displayName() : "Transformation rejected: " + result.reason()
                            ));
                        });
                        return 1;
                    })))
                .then(Commands.literal("untransform").executes(context -> {
                    ServerPlayer player = context.getSource().getPlayerOrException();
                    player.getCapability(ProgressionCapability.PLAYER).ifPresent(data -> {
                        data.setActiveFormId("");
                        player.sendSystemMessage(Component.literal("Transformation cleared."));
                    });
                    return 1;
                }))
                .then(Commands.literal("cast")
                    .then(Commands.argument("id", StringArgumentType.word()).executes(context -> {
                        ServerPlayer player = context.getSource().getPlayerOrException();
                        TechniqueService.Result result = TechniqueService.castAtNearestTarget(
                            player,
                            StringArgumentType.getString(context, "id")
                        );
                        player.sendSystemMessage(Component.literal(
                            result.success()
                                ? "Technique hit " + result.targetName() + " for " + result.damage() + " damage."
                                : "Technique rejected: " + result.reason()
                        ));
                        return result.success() ? 1 : 0;
                    })))
                .then(Commands.literal("admin")
                    .requires(source -> source.hasPermission(2))
                    .then(Commands.literal("grant-tp")
                        .then(Commands.argument("amount", LongArgumentType.longArg(1L, Long.MAX_VALUE)).executes(context -> {
                            ServerPlayer player = context.getSource().getPlayerOrException();
                            long amount = LongArgumentType.getLong(context, "amount");
                            player.getCapability(ProgressionCapability.PLAYER).ifPresent(data ->
                                data.addValue(LongStat.TRAINING_POINTS, amount)
                            );
                            player.sendSystemMessage(Component.literal("Granted " + amount + " TP."));
                            return 1;
                        }))))
        );
    }

    private static ResourceLocation parseId(String value) {
        if (value == null || !value.matches("[a-z0-9_.-]+")) {
            return null;
        }
        return new ResourceLocation(DragonBlockZUltraRemake.MOD_ID, value);
    }
}
