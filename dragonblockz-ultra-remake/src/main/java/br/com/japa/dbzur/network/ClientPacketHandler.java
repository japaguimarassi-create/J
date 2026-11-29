package br.com.japa.dbzur.network;

import br.com.japa.dbzur.core.progression.LongStat;
import br.com.japa.dbzur.core.progression.ProgressionCapability;
import net.minecraft.client.Minecraft;

public final class ClientPacketHandler {
    private ClientPacketHandler() {
    }

    public static void apply(ProgressionSyncPacket packet) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null || !minecraft.player.getUUID().equals(packet.playerId())) {
            return;
        }
        minecraft.player.getCapability(ProgressionCapability.PLAYER).ifPresent(progression -> {
            for (LongStat stat : LongStat.values()) {
                progression.setValue(stat, packet.value(stat));
            }
            progression.setRaceId(packet.raceId());
            progression.setClassId(packet.classId());
            progression.setActiveFormId(packet.activeFormId());
            progression.setAppearanceEnabled(packet.appearanceEnabled());
            progression.setNoseStyle(packet.noseStyle());
            progression.setMouthStyle(packet.mouthStyle());
            progression.setEyeStyle(packet.eyeStyle());
            progression.setHairStyle(packet.hairStyle());
            progression.setHairColor(packet.hairColor());
            progression.setAppearanceEra(packet.appearanceEra());
        });
    }
}
