package com.japaguimarassi.chronicle.command;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.japaguimarassi.chronicle.ChronicleMod;
import com.mojang.brigadier.Command;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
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
                })));
    }
}