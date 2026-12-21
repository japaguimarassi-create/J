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
    private static final int MAX_CUSTOM_VOWS = 32;

    private VowEngine() {
    }

    public static String create(Entity entity, String name, String sacrifice, String reward,
                                String activation, String duration, String scope,
                                String condition, String move) {
        if (name == null || name.isBlank() || name.length() > 40) {
            throw new IllegalArgumentException("Vow name must contain 1-40 characters.");
        }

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
        if (scope.equals("move") && (move.equals("none") || !move.matches("[a-z0-9_.:-]{1,64}"))) {
            throw new IllegalArgumentException("Move vows require a valid move ID.");
        }

        CompoundTag profile = getOrCreateProfile(entity);
        ListTag currentVows = profile.getList(CUSTOM_VOWS_KEY, Tag.TAG_COMPOUND);
        if (currentVows.size() >= MAX_CUSTOM_VOWS) {
            throw new IllegalArgumentException("A character can store at most " + MAX_CUSTOM_VOWS + " custom vows.");
        }

        int newBalance = VowService.resultingLinks(
                CalamityData.getStat(entity, "links"),
                List.of(sacrifice),
                List.of(reward));

        CompoundTag vow = new CompoundTag();
        String id = UUID.randomUUID().toString();
        vow.putString("id", id);
        vow.putString("name", name.trim());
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

        currentVows.add(vow);
        profile.put(CUSTOM_VOWS_KEY, currentVows);
        CalamityData.setStat(entity, "links", newBalance);
        return id;
    }

    public static List<CompoundTag> getCustomVows(Entity entity) {
        CompoundTag profile = getExistingProfile(entity);
        if (profile == null) {
            return List.of();
        }
        ListTag vows = profile.getList(CUSTOM_VOWS_KEY, Tag.TAG_COMPOUND);
        return vows.stream().map(tag -> ((CompoundTag) tag).copy()).toList();
    }

    private static CompoundTag getOrCreateProfile(Entity entity) {
        CompoundTag persistent = entity.getPersistentData();
        if (!persistent.contains(CalamityMod.MOD_ID, Tag.TAG_COMPOUND)) {
            persistent.put(CalamityMod.MOD_ID, new CompoundTag());
        }
        return persistent.getCompound(CalamityMod.MOD_ID);
    }

    private static CompoundTag getExistingProfile(Entity entity) {
        CompoundTag persistent = entity.getPersistentData();
        if (!persistent.contains(CalamityMod.MOD_ID, Tag.TAG_COMPOUND)) {
            return null;
        }
        return persistent.getCompound(CalamityMod.MOD_ID);
    }

    private static void requireChoice(List<String> allowed, String choice, String label) {
        if (!allowed.contains(choice)) {
            throw new IllegalArgumentException("Invalid " + label + ": " + choice);
        }
    }
}
