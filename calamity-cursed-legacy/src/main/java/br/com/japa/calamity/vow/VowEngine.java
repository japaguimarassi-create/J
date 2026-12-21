package br.com.japa.calamity.vow;

import br.com.japa.calamity.CalamityMod;
import br.com.japa.calamity.data.CalamityData;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.entity.Entity;

import java.util.List;
import java.util.UUID;

public final class VowEngine {
    private static final String CUSTOM_VOWS_KEY = "custom_vows";

    private VowEngine() {
    }

    public static String create(Entity entity, String name, String sacrifice, String reward,
                                String activation, String duration, String scope,
                                String condition, String move) {
        VowOption sacrificeOption = VowCatalog.sacrifice(sacrifice)
                .orElseThrow(() -> new IllegalArgumentException("Unknown sacrifice: " + sacrifice));
        VowOption rewardOption = VowCatalog.reward(reward)
                .orElseThrow(() -> new IllegalArgumentException("Unknown reward: " + reward));

        requireChoice(VowCatalog.ACTIVATIONS, activation, "activation");
        requireChoice(VowCatalog.DURATIONS, duration, "duration");
        requireChoice(VowCatalog.TARGETS, scope, "target scope");

        if (activation.equals("conditional")) {
            requireChoice(VowCatalog.CONDITIONS, condition, "conditional trigger");
        } else if (!condition.equals("none")) {
            throw new IllegalArgumentException("Use condition 'none' unless activation is conditional.");
        }

        if (scope.equals("body") && !move.equals("none")) {
            throw new IllegalArgumentException("Body vows must use move 'none'.");
        }
        if (scope.equals("move") && move.equals("none")) {
            throw new IllegalArgumentException("Move vows must specify a move ID.");
        }

        int newBalance = VowService.resultingLinks(
                CalamityData.getStat(entity, "links"),
                List.of(sacrifice),
                List.of(reward));

        CompoundTag vow = new CompoundTag();
        String id = UUID.randomUUID().toString();
        vow.putString("id", id);
        vow.putString("name", name);
        vow.putString("sacrifice", sacrificeOption.id());
        vow.putString("reward", rewardOption.id());
        vow.putString("activation", activation);
        vow.putString("duration", duration);
        vow.putString("scope", scope);
        vow.putString("condition", condition);
        vow.putString("move", move);
        vow.putInt("links_earned", sacrificeOption.links());
        vow.putInt("links_spent", rewardOption.links());
        vow.putBoolean("active", activation.equals("always"));

        CompoundTag persistent = entity.getPersistentData();
        if (!persistent.contains(CalamityMod.MOD_ID, Tag.TAG_COMPOUND)) {
            persistent.put(CalamityMod.MOD_ID, new CompoundTag());
        }
        CompoundTag profile = persistent.getCompound(CalamityMod.MOD_ID);
        ListTag vows = profile.getList(CUSTOM_VOWS_KEY, Tag.TAG_COMPOUND);
        vows.add(vow);
        profile.put(CUSTOM_VOWS_KEY, vows);
        CalamityData.setStat(entity, "links", newBalance);
        return id;
    }

    public static List<CompoundTag> getCustomVows(Entity entity) {
        CompoundTag persistent = entity.getPersistentData();
        if (!persistent.contains(CalamityMod.MOD_ID, Tag.TAG_COMPOUND)) {
            return List.of();
        }
        ListTag vows = persistent.getCompound(CalamityMod.MOD_ID)
                .getList(CUSTOM_VOWS_KEY, Tag.TAG_COMPOUND);
        return vows.stream().map(tag -> (CompoundTag) tag).toList();
    }

    private static void requireChoice(List<String> allowed, String choice, String label) {
        if (!allowed.contains(choice)) {
            throw new IllegalArgumentException("Invalid " + label + ": " + choice);
        }
    }
}
