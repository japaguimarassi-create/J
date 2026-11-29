package br.com.japa.dbzur.core.progression;

import br.com.japa.dbzur.config.DBZURConfig;
import br.com.japa.dbzur.core.content.MechanicDefinition;
import br.com.japa.dbzur.core.content.MechanicsCatalog;
import br.com.japa.dbzur.core.forms.TransformationService;
import br.com.japa.dbzur.core.ki.KiService;
import br.com.japa.dbzur.core.life.LifeCycleService;
import br.com.japa.dbzur.core.techniques.TechniqueService;
import br.com.japa.dbzur.network.DBZURNetwork;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.AttachCapabilitiesEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

public final class ProgressionEvents {
    private static final ResourceLocation PLAYER_DATA_ID =
        new ResourceLocation("dbzur", "player_progression");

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
        if (!event.isWasDeath()) {
            return;
        }
        Player original = event.getOriginal();
        original.reviveCaps();
        try {
            original.getCapability(ProgressionCapability.PLAYER).ifPresent(source ->
                event.getEntity().getCapability(ProgressionCapability.PLAYER).ifPresent(target -> {
                    target.copyFrom(source);
                    if (DBZURConfig.NATURAL_DEATH.get() && LifeCycleService.hasReachedLifespan(source)) {
                        LifeCycleService.beginNextGeneration(target);
                    }
                })
            );
        } finally {
            original.invalidateCaps();
        }
    }

    @SubscribeEvent
    public static void onLogin(PlayerEvent.PlayerLoggedInEvent event) {
        sync(event.getEntity());
    }

    @SubscribeEvent
    public static void onRespawn(PlayerEvent.PlayerRespawnEvent event) {
        sync(event.getEntity());
    }

    @SubscribeEvent
    public static void onDimensionChange(PlayerEvent.PlayerChangedDimensionEvent event) {
        sync(event.getEntity());
    }

    @SubscribeEvent
    public static void onLogout(PlayerEvent.PlayerLoggedOutEvent event) {
        TechniqueService.clear(event.getEntity().getUUID());
    }

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.player instanceof ServerPlayer player)) {
            return;
        }
        player.getCapability(ProgressionCapability.PLAYER).ifPresent(progression -> {
            LifeCycleService.tick(player, progression);
            if (player.tickCount % DBZURConfig.REGENERATION_INTERVAL.get() == 0) {
                MechanicDefinition race = MechanicsCatalog.find(
                    "races",
                    new ResourceLocation("dbzur", progression.getRaceId())
                );
                long kiRegen = race == null ? 1L : Math.max(0L, race.longValue("ki_regeneration", 1L));
                long staminaRegen = race == null ? 1L : Math.max(0L, race.longValue("stamina_regeneration", 1L));
                KiService.regenerate(progression, kiRegen, staminaRegen);
            }
            if (player.tickCount % 20 == 0) {
                TransformationService.maintain(player, progression);
                DBZURNetwork.sync(player, progression);
            }
        });
    }

    private static void sync(Player player) {
        if (player instanceof ServerPlayer serverPlayer) {
            player.getCapability(ProgressionCapability.PLAYER)
                .ifPresent(progression -> DBZURNetwork.sync(serverPlayer, progression));
        }
    }
}
