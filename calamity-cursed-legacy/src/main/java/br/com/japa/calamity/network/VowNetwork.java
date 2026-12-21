package br.com.japa.calamity.network;

import br.com.japa.calamity.data.CalamityData;
import br.com.japa.calamity.vow.VowEngine;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;

import java.util.Optional;
import java.util.function.Supplier;

public final class VowNetwork {
    private static final String PROTOCOL = "1";
    private static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
            new ResourceLocation("calamity", "main"),
            () -> PROTOCOL,
            PROTOCOL::equals,
            PROTOCOL::equals
    );
    private static int packetId;

    private VowNetwork() {
    }

    public static void register() {
        CHANNEL.registerMessage(packetId++, RequestProfileC2S.class,
                RequestProfileC2S::encode, RequestProfileC2S::decode,
                RequestProfileC2S::handle, Optional.of(NetworkDirection.PLAY_TO_SERVER));
        CHANNEL.registerMessage(packetId++, CreateVowC2S.class,
                CreateVowC2S::encode, CreateVowC2S::decode,
                CreateVowC2S::handle, Optional.of(NetworkDirection.PLAY_TO_SERVER));
        CHANNEL.registerMessage(packetId++, ProfileSyncS2C.class,
                ProfileSyncS2C::encode, ProfileSyncS2C::decode,
                ProfileSyncS2C::handle, Optional.of(NetworkDirection.PLAY_TO_CLIENT));
        CHANNEL.registerMessage(packetId++, ActionResultS2C.class,
                ActionResultS2C::encode, ActionResultS2C::decode,
                ActionResultS2C::handle, Optional.of(NetworkDirection.PLAY_TO_CLIENT));
    }

    public static void requestProfile() {
        CHANNEL.sendToServer(new RequestProfileC2S());
    }

    public static void createVow(String name, String sacrifice, String reward,
                                 String activation, String duration, String scope,
                                 String condition, String move) {
        CHANNEL.sendToServer(new CreateVowC2S(name, sacrifice, reward, activation,
                duration, scope, condition, move));
    }

    private static void sendProfile(ServerPlayer player) {
        CompoundTag data = new CompoundTag();
        data.putLong("yen", CalamityData.getYen(player));
        data.putLong("ce", CalamityData.getStat(player, "ce"));
        data.putLong("max_ce", CalamityData.getStat(player, "maxce"));
        data.putLong("output", CalamityData.getStat(player, "output"));
        data.putLong("curse_level", CalamityData.getStat(player, "curselevel"));
        data.putLong("links", CalamityData.getStat(player, "links"));
        data.putString("technique", CalamityData.getIdentity(player, "technique"));
        data.putString("clan", CalamityData.getIdentity(player, "clan"));
        data.putString("path", CalamityData.getIdentity(player, "path"));

        ListTag vows = new ListTag();
        for (CompoundTag vow : VowEngine.getCustomVows(player)) {
            vows.add(vow);
        }
        data.put("custom_vows", vows);
        CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), new ProfileSyncS2C(data));
    }

    private static final class RequestProfileC2S {
        private static void encode(RequestProfileC2S message, FriendlyByteBuf buffer) {
        }

        private static RequestProfileC2S decode(FriendlyByteBuf buffer) {
            return new RequestProfileC2S();
        }

        private static void handle(RequestProfileC2S message, Supplier<NetworkEvent.Context> contextSupplier) {
            NetworkEvent.Context context = contextSupplier.get();
            context.enqueueWork(() -> {
                ServerPlayer player = context.getSender();
                if (player != null) {
                    sendProfile(player);
                }
            });
            context.setPacketHandled(true);
        }
    }

    private record CreateVowC2S(String name, String sacrifice, String reward, String activation,
                                String duration, String scope, String condition, String move) {
        private static void encode(CreateVowC2S message, FriendlyByteBuf buffer) {
            buffer.writeUtf(message.name(), 40);
            buffer.writeUtf(message.sacrifice(), 64);
            buffer.writeUtf(message.reward(), 64);
            buffer.writeUtf(message.activation(), 32);
            buffer.writeUtf(message.duration(), 32);
            buffer.writeUtf(message.scope(), 16);
            buffer.writeUtf(message.condition(), 32);
            buffer.writeUtf(message.move(), 64);
        }

        private static CreateVowC2S decode(FriendlyByteBuf buffer) {
            return new CreateVowC2S(
                    buffer.readUtf(40), buffer.readUtf(64), buffer.readUtf(64),
                    buffer.readUtf(32), buffer.readUtf(32), buffer.readUtf(16),
                    buffer.readUtf(32), buffer.readUtf(64));
        }

        private static void handle(CreateVowC2S message, Supplier<NetworkEvent.Context> contextSupplier) {
            NetworkEvent.Context context = contextSupplier.get();
            context.enqueueWork(() -> {
                ServerPlayer player = context.getSender();
                if (player == null) {
                    return;
                }
                try {
                    VowEngine.create(player, message.name(), message.sacrifice(), message.reward(),
                            message.activation(), message.duration(), message.scope(),
                            message.condition(), message.move());
                    sendProfile(player);
                    CHANNEL.send(PacketDistributor.PLAYER.with(() -> player),
                            new ActionResultS2C(true, "Voto salvo no seu perfil."));
                } catch (IllegalArgumentException exception) {
                    CHANNEL.send(PacketDistributor.PLAYER.with(() -> player),
                            new ActionResultS2C(false, exception.getMessage()));
                }
            });
            context.setPacketHandled(true);
        }
    }

    private record ProfileSyncS2C(CompoundTag data) {
        private static void encode(ProfileSyncS2C message, FriendlyByteBuf buffer) {
            buffer.writeNbt(message.data());
        }

        private static ProfileSyncS2C decode(FriendlyByteBuf buffer) {
            CompoundTag tag = buffer.readNbt();
            return new ProfileSyncS2C(tag == null ? new CompoundTag() : tag);
        }

        private static void handle(ProfileSyncS2C message, Supplier<NetworkEvent.Context> contextSupplier) {
            NetworkEvent.Context context = contextSupplier.get();
            context.enqueueWork(() -> DistExecutor.unsafeRunWhenOn(
                    Dist.CLIENT, () -> () -> br.com.japa.calamity.client.ClientHudState.apply(message.data())));
            context.setPacketHandled(true);
        }
    }

    private record ActionResultS2C(boolean success, String message) {
        private static void encode(ActionResultS2C packet, FriendlyByteBuf buffer) {
            buffer.writeBoolean(packet.success());
            buffer.writeUtf(packet.message(), 256);
        }

        private static ActionResultS2C decode(FriendlyByteBuf buffer) {
            return new ActionResultS2C(buffer.readBoolean(), buffer.readUtf(256));
        }

        private static void handle(ActionResultS2C packet, Supplier<NetworkEvent.Context> contextSupplier) {
            NetworkEvent.Context context = contextSupplier.get();
            context.enqueueWork(() -> DistExecutor.unsafeRunWhenOn(
                    Dist.CLIENT, () -> () -> br.com.japa.calamity.client.ClientHudState.setStatus(
                            (packet.success() ? "OK: " : "ERRO: ") + packet.message())));
            context.setPacketHandled(true);
        }
    }
}
