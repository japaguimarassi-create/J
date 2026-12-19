package com.japaguimarassi.arsenalanomaly.integration.jjk;

import com.japaguimarassi.arsenalanomaly.profile.EntityProfile;
import com.japaguimarassi.arsenalanomaly.profile.EntityProfileProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.Locale;
import java.util.Optional;
import java.util.Set;

public final class JujutsuCraftProfileProvider implements EntityProfileProvider {
    private static final String MOD_ID = "jujutsucraft";
    private static final Set<String> HUMANOID_CURSES = Set.of(
            "mahito", "jogo", "hanami", "dagon", "naoya_zenin_curse"
    );
    private static final Set<String> KNOWN_SORCERERS = Set.of(
            "gojo", "gojo_satoru", "sukuna", "ryomen_sukuna", "geto", "suguru_geto",
            "kenjaku", "yuta", "yuta_okkotsu", "yuji", "itadori_yuji", "megumi",
            "fushiguro_megumi", "nobara", "nanami", "toji", "maki", "choso"
    );

    @Override
    public Optional<EntityProfile> getProfile(LivingEntity entity) {
        if (!ModList.get().isLoaded(MOD_ID)) {
            return Optional.empty();
        }

        if (entity instanceof Player) {
            return Optional.of(new EntityProfile("jujutsucraft:human_user", true, true, 0.0));
        }

        ResourceLocation entityId = ForgeRegistries.ENTITY_TYPES.getKey(entity.getType());
        if (entityId == null || !MOD_ID.equals(entityId.getNamespace())) {
            return Optional.empty();
        }

        String path = entityId.getPath().toLowerCase(Locale.ROOT);
        String normalized = path.replace('-', '_');

        if (isCursedSpirit(normalized)) {
            boolean humanoid = HUMANOID_CURSES.stream().anyMatch(normalized::contains);
            return Optional.of(new EntityProfile(
                    "jujutsucraft:cursed_spirit",
                    humanoid,
                    false,
                    1.0
            ));
        }

        if (KNOWN_SORCERERS.stream().anyMatch(normalized::contains)) {
            return Optional.of(new EntityProfile("jujutsucraft:sorcerer", true, true, 0.0));
        }

        return Optional.empty();
    }

    private static boolean isCursedSpirit(String path) {
        return path.contains("curse")
                || path.contains("spirit")
                || path.contains("jogo")
                || path.contains("hanami")
                || path.contains("dagon")
                || path.contains("mahito")
                || path.contains("kurourushi")
                || path.contains("finger_bearer")
                || path.contains("smallpox_deity");
    }
}
