package br.com.japa.dbzur.network;

import br.com.japa.dbzur.DragonBlockZUltraRemake;
import br.com.japa.dbzur.core.progression.ICharacterProgression;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;

public final class DBZURNetwork {
    private static final String PROTOCOL = "1";
    private static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
        new ResourceLocation(DragonBlockZUltraRemake.MOD_ID, "main"),
        () -> PROTOCOL,
        PROTOCOL::equals,
        PROTOCOL::equals
    );
    private static boolean registered;

    private DBZURNetwork() {
    }

    public static void register() {
        if (registered) {
            return;
        }
        CHANNEL.registerMessage(
            0,
            ProgressionSyncPacket.class,
            ProgressionSyncPacket::encode,
            ProgressionSyncPacket::decode,
            ProgressionSyncPacket::handle
        );
        registered = true;
    }

    public static void sync(ServerPlayer player, ICharacterProgression progression) {
        CHANNEL.send(
            PacketDistributor.PLAYER.with(() -> player),
            new ProgressionSyncPacket(player.getUUID(), progression)
        );
    }
}
