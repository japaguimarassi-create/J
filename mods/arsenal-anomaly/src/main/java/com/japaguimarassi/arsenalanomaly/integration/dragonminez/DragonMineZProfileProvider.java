package com.japaguimarassi.arsenalanomaly.integration.dragonminez;

import com.japaguimarassi.arsenalanomaly.profile.EntityProfile;
import com.japaguimarassi.arsenalanomaly.profile.EntityProfileProvider;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

import java.util.Locale;
import java.util.Optional;

public final class DragonMineZProfileProvider implements EntityProfileProvider {
    @Override
    public Optional<EntityProfile> getProfile(LivingEntity entity) {
        if (!(entity instanceof Player player)) {
            return Optional.empty();
        }

        DragonMineZSnapshot snapshot = DragonMineZBridge.readPlayer(player);
        if (snapshot == null || snapshot.race() == null) {
            return Optional.empty();
        }

        String race = snapshot.race().trim().toLowerCase(Locale.ROOT)
                .replace('-', '_')
                .replace(' ', '_');

        return switch (race) {
            case "human", "saiyan", "half_saiyan", "namekian", "frost_demon", "majin",
                    "bio_android", "kaioshin", "demon_realm_race" ->
                    Optional.of(new EntityProfile("dragonminez:" + race, true, true, 0.0));
            case "android" ->
                    Optional.of(new EntityProfile("dragonminez:android", true, false, 1.0));
            default -> Optional.empty();
        };
    }
}
