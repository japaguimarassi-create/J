package br.com.japa.dbzur.core.progression;

import br.com.japa.dbzur.DragonBlockZUltraRemake;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.AttachCapabilitiesEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

public final class ProgressionEvents {
    private static final ResourceLocation PLAYER_DATA_ID =
        new ResourceLocation(DragonBlockZUltraRemake.MOD_ID, "player_progression");

    private ProgressionEvents() {
    }

    @SubscribeEvent
    public static void attachPlayerData(AttachCapabilitiesEvent<Entity> event) {
        if (event.getObject() instanceof Player) {
            ProgressionProvider provider = new ProgressionProvider();
            event.addCapability(PLAYER_DATA_ID, provider);
            event.addListener(provider::invalidate);
        }
    }

    @SubscribeEvent
    public static void copyPlayerData(PlayerEvent.Clone event) {
        Player original = event.getOriginal();
        original.reviveCaps();

        try {
            original.getCapability(ProgressionCapability.PLAYER).ifPresent(source ->
                event.getEntity().getCapability(ProgressionCapability.PLAYER)
                    .ifPresent(target -> target.copyFrom(source))
            );
        } finally {
            original.invalidateCaps();
        }
    }
}
