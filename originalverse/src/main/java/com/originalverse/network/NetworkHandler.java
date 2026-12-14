package com.originalverse.network;

import com.originalverse.OriginalVerse;
import com.originalverse.combat.CombatAction;
import com.originalverse.combat.CombatService;
import com.originalverse.domain.CombatState;
import com.originalverse.entity.OriginalVerseNpc;
import com.originalverse.npc.NpcService;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.fml.DistExecutor;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;
import java.util.UUID;

public final class NetworkHandler {
    private static final String PROTOCOL = "1";
    public static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
            new ResourceLocation(OriginalVerse.MOD_ID, "main"),
            () -> PROTOCOL, PROTOCOL::equals, PROTOCOL::equals);
    private static boolean registered;

    private NetworkHandler() { }

    public static void registerPackets() {
        if (registered) return;
        registered = true;
        int id = 0;
        CHANNEL.registerMessage(id++, CombatActionMessage.class, CombatActionMessage::encode,
                CombatActionMessage::decode, CombatActionMessage::handle);
        CHANNEL.registerMessage(id++, CombatSyncMessage.class, CombatSyncMessage::encode,
                CombatSyncMessage::decode, CombatSyncMessage::handle);
        CHANNEL.registerMessage(id++, OpenNpcMenuMessage.class, OpenNpcMenuMessage::encode,
                OpenNpcMenuMessage::decode, OpenNpcMenuMessage::handle);
        CHANNEL.registerMessage(id++, NpcActionMessage.class, NpcActionMessage::encode,
                NpcActionMessage::decode, NpcActionMessage::handle);
        CHANNEL.registerMessage(id, PlayerAppearanceMessage.class, PlayerAppearanceMessage::encode,
                PlayerAppearanceMessage::decode, PlayerAppearanceMessage::handle);
    }

    public static void sendAction(CombatAction action) {
        CHANNEL.sendToServer(new CombatActionMessage(action));
    }

    public static void sendNpcAction(int entityId, String action) {
        CHANNEL.sendToServer(new NpcActionMessage(entityId, action));
    }

    public static void syncCombat(ServerPlayer player) {
        CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), new CombatSyncMessage(
                CombatState.energy(player), CombatState.maxEnergy(player),
                CombatState.stamina(player), 100, CombatState.combo(player),
                CombatState.isGuarding(player), CombatState.isAwakened(player),
                CombatState.awakeningTicksRemaining(player), CombatState.masteryLevel(player),
                CombatState.activeDiscipline(player)));
    }


    public static void syncPlayerAppearance(ServerPlayer target) {
        String texture = com.originalverse.domain.CharacterProfile.load(target).skinResource();
        if (texture.startsWith("assets/originalverse/")) {
            texture = texture.substring("assets/originalverse/".length());
        } else {
            texture = "";
        }
        CHANNEL.send(PacketDistributor.ALL.noArg(), new PlayerAppearanceMessage(target.getUUID(), texture));
    }

    public static void syncPlayerAppearanceTo(ServerPlayer viewer, ServerPlayer target) {
        String texture = com.originalverse.domain.CharacterProfile.load(target).skinResource();
        if (texture.startsWith("assets/originalverse/")) {
            texture = texture.substring("assets/originalverse/".length());
        } else {
            texture = "";
        }
        CHANNEL.send(PacketDistributor.PLAYER.with(() -> viewer),
                new PlayerAppearanceMessage(target.getUUID(), texture));
    }

    public static void syncAllPlayerAppearances(ServerPlayer joining) {
        for (ServerPlayer online : joining.server.getPlayerList().getPlayers()) {
            syncPlayerAppearanceTo(joining, online);
        }
        syncPlayerAppearance(joining);
    }

    public static void openNpcMenu(ServerPlayer player, OriginalVerseNpc npc, List<String> options) {
        CHANNEL.send(PacketDistributor.PLAYER.with(() -> player),
                new OpenNpcMenuMessage(npc.getId(), npc.getArchetype(), options));
    }

    public static final class CombatActionMessage {
        private final CombatAction action;
        public CombatActionMessage(CombatAction action) { this.action = action; }
        public void encode(FriendlyByteBuf buffer) { buffer.writeVarInt(action.ordinal()); }
        public static CombatActionMessage decode(FriendlyByteBuf buffer) {
            int value = buffer.readVarInt();
            CombatAction[] values = CombatAction.values();
            return new CombatActionMessage(value >= 0 && value < values.length ? values[value] : null);
        }
        public static void handle(CombatActionMessage message, Supplier<NetworkEvent.Context> context) {
            NetworkEvent.Context ctx = context.get();
            ctx.enqueueWork(() -> {
                ServerPlayer player = ctx.getSender();
                if (player != null && message.action != null) CombatService.execute(player, message.action);
            });
            ctx.setPacketHandled(true);
        }
    }

    public static final class CombatSyncMessage {
        private final int energy, maxEnergy, stamina, maxStamina, combo;
        private final boolean guarding;
        private final boolean awakened;
        private final int awakeningTicks;
        private final int masteryLevel;
        private final String disciplineId;
        public CombatSyncMessage(int energy, int maxEnergy, int stamina, int maxStamina,
                                 int combo, boolean guarding, boolean awakened,
                                 int awakeningTicks, int masteryLevel, String disciplineId) {
            this.energy = energy;
            this.maxEnergy = maxEnergy;
            this.stamina = stamina;
            this.maxStamina = maxStamina;
            this.combo = combo;
            this.guarding = guarding;
            this.awakened = awakened;
            this.awakeningTicks = Math.max(0, Math.min(200, awakeningTicks));
            this.masteryLevel = Math.max(0, Math.min(10, masteryLevel));
            this.disciplineId = com.originalverse.domain.EnergyDiscipline.fromId(disciplineId).id();
        }
        public void encode(FriendlyByteBuf buffer) {
            buffer.writeVarInt(energy); buffer.writeVarInt(maxEnergy);
            buffer.writeVarInt(stamina); buffer.writeVarInt(maxStamina);
            buffer.writeVarInt(combo);
            buffer.writeBoolean(guarding);
            buffer.writeBoolean(awakened);
            buffer.writeVarInt(awakeningTicks);
            buffer.writeVarInt(masteryLevel);
            buffer.writeUtf(disciplineId, 32);
        }
        public static CombatSyncMessage decode(FriendlyByteBuf buffer) {
            return new CombatSyncMessage(buffer.readVarInt(), buffer.readVarInt(),
                    buffer.readVarInt(), buffer.readVarInt(), buffer.readVarInt(), buffer.readBoolean(),
                    buffer.readBoolean(), buffer.readVarInt(), buffer.readVarInt(), buffer.readUtf(32));
        }
        public static void handle(CombatSyncMessage message, Supplier<NetworkEvent.Context> context) {
            NetworkEvent.Context ctx = context.get();
            ctx.enqueueWork(() -> DistExecutor.unsafeRunWhenOn(net.minecraftforge.api.distmarker.Dist.CLIENT,
                    () -> () -> com.originalverse.client.ClientPacketHandler.sync(message.energy,
                            message.maxEnergy, message.stamina, message.maxStamina, message.combo,
                            message.guarding, message.awakened, message.awakeningTicks, message.masteryLevel, message.disciplineId)));
            ctx.setPacketHandled(true);
        }
    }

    public static final class OpenNpcMenuMessage {
        private final int entityId;
        private final String npcId;
        private final List<String> options;
        public OpenNpcMenuMessage(int entityId, String npcId, List<String> options) {
            this.entityId = entityId;
            this.npcId = npcId;
            this.options = List.copyOf(options);
        }
        public void encode(FriendlyByteBuf buffer) {
            buffer.writeVarInt(entityId);
            buffer.writeUtf(npcId, 64);
            buffer.writeVarInt(Math.min(options.size(), 8));
            for (int i = 0; i < Math.min(options.size(), 8); i++) buffer.writeUtf(options.get(i), 24);
        }
        public static OpenNpcMenuMessage decode(FriendlyByteBuf buffer) {
            int entityId = buffer.readVarInt();
            String npcId = buffer.readUtf(64);
            int count = Math.max(0, Math.min(8, buffer.readVarInt()));
            List<String> options = new ArrayList<>();
            for (int i = 0; i < count; i++) options.add(buffer.readUtf(24));
            return new OpenNpcMenuMessage(entityId, npcId, options);
        }
        public static void handle(OpenNpcMenuMessage message, Supplier<NetworkEvent.Context> context) {
            NetworkEvent.Context ctx = context.get();
            ctx.enqueueWork(() -> DistExecutor.unsafeRunWhenOn(net.minecraftforge.api.distmarker.Dist.CLIENT,
                    () -> () -> com.originalverse.client.ClientPacketHandler.openNpcMenu(
                            message.entityId, message.npcId, message.options)));
            ctx.setPacketHandled(true);
        }
    }


    public static final class PlayerAppearanceMessage {
        private final UUID playerId;
        private final String texturePath;

        public PlayerAppearanceMessage(UUID playerId, String texturePath) {
            this.playerId = playerId;
            this.texturePath = texturePath == null ? "" : texturePath;
        }

        public void encode(FriendlyByteBuf buffer) {
            buffer.writeUUID(playerId);
            buffer.writeUtf(texturePath, 128);
        }

        public static PlayerAppearanceMessage decode(FriendlyByteBuf buffer) {
            return new PlayerAppearanceMessage(buffer.readUUID(), buffer.readUtf(128));
        }

        public static void handle(PlayerAppearanceMessage message, Supplier<NetworkEvent.Context> context) {
            NetworkEvent.Context ctx = context.get();
            ctx.enqueueWork(() -> DistExecutor.unsafeRunWhenOn(net.minecraftforge.api.distmarker.Dist.CLIENT,
                    () -> () -> com.originalverse.client.ClientPacketHandler.syncPlayerAppearance(
                            message.playerId, message.texturePath)));
            ctx.setPacketHandled(true);
        }
    }

    public static final class NpcActionMessage {
        private final int entityId;
        private final String action;
        public NpcActionMessage(int entityId, String action) {
            this.entityId = entityId;
            this.action = action;
        }
        public void encode(FriendlyByteBuf buffer) { buffer.writeVarInt(entityId); buffer.writeUtf(action, 24); }
        public static NpcActionMessage decode(FriendlyByteBuf buffer) {
            return new NpcActionMessage(buffer.readVarInt(), buffer.readUtf(24));
        }
        public static void handle(NpcActionMessage message, Supplier<NetworkEvent.Context> context) {
            NetworkEvent.Context ctx = context.get();
            ctx.enqueueWork(() -> {
                ServerPlayer player = ctx.getSender();
                if (player == null || message.entityId < 0 || message.entityId > 1_000_000) return;
                Entity entity = player.level().getEntity(message.entityId);
                if (entity instanceof OriginalVerseNpc npc && npc.isAlive()
                        && player.distanceToSqr(npc) <= 36.0
                        && player.level().hasChunkAt(npc.blockPosition())) {
                    NpcService.perform(player, npc, message.action);
                }
            });
            ctx.setPacketHandled(true);
        }
    }
}
