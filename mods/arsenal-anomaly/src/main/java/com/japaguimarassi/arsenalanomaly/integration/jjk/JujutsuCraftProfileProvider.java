package com.japaguimarassi.arsenalanomaly.integration.jjk;

import com.japaguimarassi.arsenalanomaly.profile.EntityProfile;
import com.japaguimarassi.arsenalanomaly.profile.EntityProfileProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.Locale;
import java.util.Optional;
import java.util.Set;

public final class JujutsuCraftProfileProvider implements EntityProfileProvider {
    private static final String MOD_ID = "jujutsucraft";
    private static final ResourceLocation PLAYER_ID = new ResourceLocation("minecraft", "player");

    private static final Set<String> HUMANOID_CURSES = Set.of(
            "mahito", "jogo", "hanami", "dagon", "naoya_zenin_curse"
    );

    private static final Set<String> CURSED_SPIRITS = Set.of(
            "mahito", "jogo", "hanami", "dagon", "naoya_zenin_curse",
            "kurourushi", "finger_bearer", "smallpox_deity"
    );

    private static final Set<String> KNOWN_SORCERERS = Set.of(
            "gojo", "gojo_satoru", "sukuna", "ryomen_sukuna",
            "geto", "suguru_geto", "kenjaku", "yuta", "yuta_okkotsu",
            "yuji", "itadori_yuji", "megumi", "fushiguro_megumi",
            "nobara", "nanami", "toji", "maki", "choso"
    );

    @Override
    public Optional<EntityProfile> getProfile(LivingEntity entity) {
        if (entity == null || !ModList.get().isLoaded(MOD_ID)) {
            return Optional.empty();
        }

        ResourceLocation entityId = ForgeRegistries.ENTITY_TYPES.getKey(entity.getType());
        return profileForEntityId(entityId);
    }

    @Override
    public Optional<EntityProfile> getProfile(ResourceLocation entityTypeId) {
        if (!ModList.get().isLoaded(MOD_ID)) {
            return Optional.empty();
        }
        return profileForEntityId(entityTypeId);
    }

    static Optional<EntityProfile> profileForEntityId(ResourceLocation entityTypeId) {
        if (entityTypeId == null) {
            return Optional.empty();
        }
        if (PLAYER_ID.equals(entityTypeId)) {
            return Optional.of(playerProfile());
        }
        if (!MOD_ID.equals(entityTypeId.getNamespace())) {
            return Optional.empty();
        }
        return profileForPath(entityTypeId.getPath());
    }

    static EntityProfile playerProfile() {
        return new EntityProfile("jujutsucraft:player", true, true, 0.0, false);
    }

    static Optional<EntityProfile> profileForPath(String path) {
        if (path == null || path.isBlank()) {
            return Optional.empty();
        }

        String normalized = path.toLowerCase(Locale.ROOT).replace('-', '_');

        if (CURSED_SPIRITS.contains(normalized)) {
            return Optional.of(new EntityProfile(
                    "jujutsucraft:cursed_spirit",
                    HUMANOID_CURSES.contains(normalized),
                    false,
                    1.0,
                    false
            ));
        }

        if (KNOWN_SORCERERS.contains(normalized)) {
            return Optional.of(new EntityProfile(
                    "jujutsucraft:sorcerer",
                    true,
                    true,
                    0.0,
                    true
            ));
        }

        return Optional.empty();
    }
}
