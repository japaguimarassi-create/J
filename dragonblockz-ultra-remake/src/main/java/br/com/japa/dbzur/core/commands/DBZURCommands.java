package br.com.japa.dbzur.core.commands;

import br.com.japa.dbzur.core.content.MechanicDefinition;
import br.com.japa.dbzur.core.content.MechanicsCatalog;
import br.com.japa.dbzur.core.appearance.RaceAppearanceCatalog;
import br.com.japa.dbzur.core.dragon.DragonBallLedger;
import br.com.japa.dbzur.core.dragon.DragonBallService;
import br.com.japa.dbzur.core.forms.TransformationService;
import br.com.japa.dbzur.core.progression.LongStat;
import br.com.japa.dbzur.core.progression.ProgressionCapability;
import br.com.japa.dbzur.core.progression.TrainingService;
import br.com.japa.dbzur.core.races.RaceSelectionService;
import br.com.japa.dbzur.core.techniques.TechniqueService;
import br.com.japa.dbzur.network.DBZURNetwork;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.LongArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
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
                        player.getCapability(ProgressionCapability.PLAYER).ifPresent(data -> {
                            RaceSelectionService.Result result = RaceSelectionService.select(data, raceId);
                            player.sendSystemMessage(Component.literal(
                                result.success()
                                    ? "Race selected: " + result.displayName() + " | Power: " + data.getValue(LongStat.POWER_LEVEL)
                                    : "Race selection rejected: " + result.reason()
                            ));
                            if (result.success()) DBZURNetwork.sync(player, data);
                        });
                        return 1;
                    })))
                .then(Commands.literal("appearance")
                    .then(Commands.literal("face")
                        .then(Commands.argument("nose", IntegerArgumentType.integer(1, 2))
                            .then(Commands.argument("mouth", IntegerArgumentType.integer(1, 3))
                                .then(Commands.argument("eyes", IntegerArgumentType.integer(1, 6))
                                    .executes(context -> {
                                        ServerPlayer player = context.getSource().getPlayerOrException();
                                        int nose = IntegerArgumentType.getInteger(context, "nose") - 1;
                                        int mouth = IntegerArgumentType.getInteger(context, "mouth") - 1;
                                        int eyes = IntegerArgumentType.getInteger(context, "eyes") - 1;
                                        player.getCapability(ProgressionCapability.PLAYER).ifPresent(data -> {
                                            data.setAppearanceEnabled(true);
                                            data.setNoseStyle(nose);
                                            data.setMouthStyle(mouth);
                                            data.setEyeStyle(eyes);
                                            DBZURNetwork.sync(player, data);
                                            player.sendSystemMessage(Component.literal("Face updated: nose " + (nose + 1) + ", mouth " + (mouth + 1) + ", eyes " + (eyes + 1) + "."));
                                        });
                                        return 1;
                                    })))))
                    .then(Commands.literal("hair")
                        .then(Commands.argument("style", IntegerArgumentType.integer(1, 8))
                            .then(Commands.argument("color", IntegerArgumentType.integer(1, 8))
                                .executes(context -> {
                                    ServerPlayer player = context.getSource().getPlayerOrException();
                                    int style = IntegerArgumentType.getInteger(context, "style") - 1;
                                    int color = IntegerArgumentType.getInteger(context, "color") - 1;
                                    player.getCapability(ProgressionCapability.PLAYER).ifPresent(data -> {
                                        data.setAppearanceEnabled(true);
                                        data.setHairStyle(style);
                                        data.setHairColor(color);
                                        DBZURNetwork.sync(player, data);
                                        player.sendSystemMessage(Component.literal("Hair updated: style " + (style + 1) + ", color " + (color + 1) + "."));
                                    });
                                    return 1;
                                }))))
                    .then(Commands.literal("era")
                        .then(Commands.argument("id", StringArgumentType.word()).executes(context -> {
                            ServerPlayer player = context.getSource().getPlayerOrException();
                            String era = StringArgumentType.getString(context, "id").toLowerCase(java.util.Locale.ROOT);
                            if (!RaceAppearanceCatalog.supportsEra(era)) {
                                player.sendSystemMessage(Component.literal("Era must be classic, z, gt or super."));
                                return 0;
                            }
                            player.getCapability(ProgressionCapability.PLAYER).ifPresent(data -> {
                                data.setAppearanceEnabled(true);
                                data.setAppearanceEra(era);
                                DBZURNetwork.sync(player, data);
                                player.sendSystemMessage(Component.literal("Visual era set to " + era + "."));
                            });
                            return 1;
                        })))
                    .then(Commands.literal("reset").executes(context -> {
                        ServerPlayer player = context.getSource().getPlayerOrException();
                        player.getCapability(ProgressionCapability.PLAYER).ifPresent(data -> {
                            data.setNoseStyle(0);
                            data.setMouthStyle(0);
                            data.setEyeStyle(0);
                            data.setHairStyle(1);
                            data.setHairColor(0);
                            data.setAppearanceEra("z");
                            data.setAppearanceEnabled(true);
                            DBZURNetwork.sync(player, data);
                            player.sendSystemMessage(Component.literal("Appearance reset."));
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
                .then(Commands.literal("dragon")
                    .then(Commands.literal("status").executes(context -> {
                        ServerPlayer player = context.getSource().getPlayerOrException();
                        DragonBallLedger ledger = DragonBallLedger.get(player.getServer());
                        long collected = ledger.snapshot().values().stream().filter(DragonBallLedger.BallRecord::collected).count();
                        player.sendSystemMessage(Component.literal(
                            "Dragon Ball cycle " + ledger.cycle() + " | registered " + ledger.snapshot().size()
                                + "/7 | collected " + collected + "/7 | complete " + ledger.isComplete()
                        ));
                        return 1;
                    }))
                    .then(Commands.literal("collect")
                        .then(Commands.argument("id", com.mojang.brigadier.arguments.IntegerArgumentType.integer(1, 7)).executes(context -> {
                            ServerPlayer player = context.getSource().getPlayerOrException();
                            int id = com.mojang.brigadier.arguments.IntegerArgumentType.getInteger(context, "id");
                            DragonBallService.Result result = DragonBallService.collect(player, id);
                            player.sendSystemMessage(Component.literal(
                                result.success()
                                    ? "Dragon Ball " + id + " collected. Cycle: " + result.cycle()
                                    : "Collection rejected: " + result.reason()
                            ));
                            return result.success() ? 1 : 0;
                        })))
                    .then(Commands.literal("next-cycle")
                        .requires(source -> source.hasPermission(2))
                        .executes(context -> {
                            ServerPlayer player = context.getSource().getPlayerOrException();
                            DragonBallService.Result result = DragonBallService.nextCycle(player);
                            player.sendSystemMessage(Component.literal(
                                result.success()
                                    ? "Dragon Ball cycle restarted: " + result.cycle()
                                    : "Cycle restart rejected: " + result.reason()
                            ));
                            return result.success() ? 1 : 0;
                        })))
                .then(Commands.literal("admin")
                    .requires(source -> source.hasPermission(2))
                    .then(Commands.literal("dragon-register")
                        .then(Commands.argument("id", com.mojang.brigadier.arguments.IntegerArgumentType.integer(1, 7)).executes(context -> {
                            ServerPlayer player = context.getSource().getPlayerOrException();
                            int id = com.mojang.brigadier.arguments.IntegerArgumentType.getInteger(context, "id");
                            DragonBallService.Result result = DragonBallService.register(player, id, player.blockPosition());
                            player.sendSystemMessage(Component.literal(
                                result.success()
                                    ? "Dragon Ball " + id + " registered at your position in " + player.level().dimension().location()
                                    : "Registration rejected: " + result.reason()
                            ));
                            return result.success() ? 1 : 0;
                        })))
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
}
