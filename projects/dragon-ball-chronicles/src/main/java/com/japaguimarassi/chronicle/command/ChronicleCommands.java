package com.japaguimarassi.chronicle.command;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.japaguimarassi.chronicle.ChronicleMod;
import com.japaguimarassi.chronicle.registry.ChronicleBlocks;
import com.mojang.brigadier.Command;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;

@Mod.EventBusSubscriber(modid = ChronicleMod.MOD_ID)
public final class ChronicleCommands {
    private static final ResourceLocation CAMPAIGN = new ResourceLocation(ChronicleMod.MOD_ID, "chronicle_campaign_v2.json");

    private ChronicleCommands() {
    }

    @SubscribeEvent
    public static void register(RegisterCommandsEvent event) {
        event.getDispatcher().register(Commands.literal("chronicle")
            .then(Commands.literal("status").executes(context -> {
                context.getSource().sendSuccess(() -> Component.literal(
                    "Dragon Ball: Chronicles | Observador independente | Campanha carregada pelo datapack"), false);
                return Command.SINGLE_SUCCESS;
            }))
            .then(Commands.literal("catalog").executes(context -> {
                try (var stream = context.getSource().getServer().getResourceManager().open(CAMPAIGN)) {
                    JsonObject root = JsonParser.parseReader(new InputStreamReader(stream, StandardCharsets.UTF_8)).getAsJsonObject();
                    JsonArray continuities = root.getAsJsonArray("continuities");
                    int chapters = 0;
                    for (var continuity : continuities) {
                        chapters += continuity.getAsJsonObject().getAsJsonArray("chapters").size();
                    }
                    int count = chapters;
                    context.getSource().sendSuccess(() -> Component.literal(
                        "Arquivo histórico: " + continuities.size() + " continuidades, " + count + " capítulos catalogados."), false);
                    return Command.SINGLE_SUCCESS;
                } catch (Exception exception) {
                    context.getSource().sendFailure(Component.literal("Não foi possível ler chronicle_campaign_v2.json: " + exception.getMessage()));
                    return 0;
                }
            }))
            .then(Commands.literal("structure")
                .then(Commands.literal("kame_house").executes(context -> placeKameHouse(
                    context.getSource().getLevel(), context.getSource().getPlayerOrException().blockPosition().offset(6, 0, 6))))));
    }

    private static int placeKameHouse(ServerLevel level, BlockPos origin) {
        BlockState plaster = ChronicleBlocks.KAME_CORAL_PLASTER.get().defaultBlockState();
        BlockState roof = ChronicleBlocks.RED_TERRACE_TILE.get().defaultBlockState();
        BlockState trim = ChronicleBlocks.CAPSULE_COMPOSITE.get().defaultBlockState();
        BlockState glass = ChronicleBlocks.CAPSULE_BLUE_PANEL.get().defaultBlockState();
        BlockState sand = ChronicleBlocks.DIVINE_SANDSTONE.get().defaultBlockState();

        for (int x = -7; x <= 7; x++) {
            for (int z = -7; z <= 7; z++) {
                level.setBlockAndUpdate(origin.offset(x, -1, z), sand);
            }
        }

        for (int y = 0; y <= 4; y++) {
            for (int x = -4; x <= 4; x++) {
                for (int z = -3; z <= 3; z++) {
                    boolean wall = Math.abs(x) == 4 || Math.abs(z) == 3;
                    if (wall) {
                        boolean doorway = z == -3 && x == 0 && y <= 2;
                        boolean window = z == -3 && y >= 2 && (x == -2 || x == 2);
                        if (!doorway) {
                            level.setBlockAndUpdate(origin.offset(x, y, z), window ? glass : plaster);
                        }
                    }
                }
            }
        }

        for (int x = -5; x <= 5; x++) {
            for (int z = -4; z <= 4; z++) {
                level.setBlockAndUpdate(origin.offset(x, 5, z), roof);
            }
        }
        for (int layer = 1; layer <= 2; layer++) {
            for (int x = -5 + layer; x <= 5 - layer; x++) {
                for (int z = -4 + layer; z <= 4 - layer; z++) {
                    level.setBlockAndUpdate(origin.offset(x, 5 + layer, z), roof);
                }
            }
        }

        for (int x : new int[]{-4, 4}) {
            for (int z : new int[]{-3, 3}) {
                level.setBlockAndUpdate(origin.offset(x, 0, z), trim);
                level.setBlockAndUpdate(origin.offset(x, 1, z), trim);
            }
        }

        for (int x = -2; x <= 2; x++) {
            level.setBlockAndUpdate(origin.offset(x, 0, -5), Blocks.OAK_PLANKS.defaultBlockState());
            level.setBlockAndUpdate(origin.offset(x, 0, -6), Blocks.OAK_PLANKS.defaultBlockState());
        }

        placePalm(level, origin.offset(-6, 0, 5));
        placePalm(level, origin.offset(6, 0, 5));
        contextMessage(level, origin);
        return Command.SINGLE_SUCCESS;
    }

    private static void placePalm(ServerLevel level, BlockPos base) {
        for (int y = 0; y < 4; y++) {
            level.setBlockAndUpdate(base.above(y), Blocks.JUNGLE_LOG.defaultBlockState());
        }
        for (int x = -2; x <= 2; x++) {
            for (int z = -2; z <= 2; z++) {
                if (Math.abs(x) + Math.abs(z) <= 3) {
                    level.setBlockAndUpdate(base.above(4).offset(x, 0, z), Blocks.JUNGLE_LEAVES.defaultBlockState());
                }
            }
        }
    }

    private static void contextMessage(ServerLevel level, BlockPos origin) {
        level.getServer().getPlayerList().broadcastSystemMessage(
            Component.literal("Registro do Observador: estrutura Casa do Mestre Kame posicionada em " +
                origin.getX() + ", " + origin.getY() + ", " + origin.getZ() + "."), false);
    }
}
