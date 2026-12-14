package com.originalverse.domain;

import com.originalverse.network.NetworkHandler;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.player.Player;
import net.minecraft.server.level.ServerPlayer;

public final class CombatState {
    public static final String NBT_KEY = "originalverse:combat";
    private static final int MAX_STAMINA = 100;

    private CombatState() { }

    private static CompoundTag data(Player player) {
        CompoundTag root = player.getPersistentData();
        if (!root.contains(NBT_KEY)) {
            CompoundTag tag = new CompoundTag();
            tag.putInt("stamina", MAX_STAMINA);
            tag.putInt("combo", 0);
            root.put(NBT_KEY, tag);
        }
        CompoundTag tag = root.getCompound(NBT_KEY);
        if (!tag.getBoolean("discipline_pools_v1")) {
            CharacterProfile profile = CharacterProfile.load(player);
            String active = EnergyDiscipline.fromId(profile.energyDiscipline()).id();
            boolean hasLegacyReserve = tag.contains("energy");
            int legacyEnergy = hasLegacyReserve ? Math.max(0, tag.getInt("energy")) : maxEnergy(player, active);
            for (String discipline : EnergyDiscipline.ids()) {
                String key = poolKey(discipline);
                if (!tag.contains(key)) {
                    int initial = discipline.equals(active)
                            ? Math.min(maxEnergy(player, discipline), legacyEnergy)
                            : Math.max(1, maxEnergy(player, discipline) / 2);
                    tag.putInt(key, initial);
                }
            }
            tag.remove("energy");
            tag.putBoolean("discipline_pools_v1", true);
        }
        return tag;
    }

    private static String poolKey(String discipline) {
        return "energy_" + EnergyDiscipline.fromId(discipline).id();
    }

    public static String activeDiscipline(Player player) {
        return EnergyDiscipline.fromId(CharacterProfile.load(player).energyDiscipline()).id();
    }

    public static boolean hasDisciplineAffinity(Player player, String discipline) {
        CharacterProfile profile = CharacterProfile.load(player);
        EnergyDiscipline affinity = EnergyDiscipline.affinityForSpecies(profile.primarySpecies());
        if (affinity.id().equals(discipline)) return true;
        if (profile.isHybrid()) {
            return EnergyDiscipline.affinityForSpecies(profile.secondarySpecies()).id().equals(discipline);
        }
        return false;
    }

    public static int energyCost(Player player, int baseCost) {
        return Math.max(1, Math.round(baseCost * (hasDisciplineAffinity(player, activeDiscipline(player)) ? 0.9F : 1.0F)));
    }

    public static int maxEnergy(Player player) {
        return maxEnergy(player, activeDiscipline(player));
    }

    public static int maxEnergy(Player player, String discipline) {
        CharacterProfile profile = CharacterProfile.load(player);
        if (!profile.hasIdentity()) return 100;
        SpeciesDefinition primary = SpeciesCatalog.find(profile.primarySpecies());
        if (primary == null) return 100;
        int potential = primary.potential();
        if (profile.isHybrid()) {
            SpeciesDefinition secondary = SpeciesCatalog.find(profile.secondarySpecies());
            if (secondary != null) {
                double weight = switch (profile.phenotype()) {
                    case "primary_dominant" -> 0.70;
                    case "secondary_dominant" -> 0.30;
                    default -> 0.50;
                };
                potential = (int) Math.round(primary.potential() * weight + secondary.potential() * (1.0 - weight));
                if ("rare_mutation".equals(profile.phenotype())) potential = Math.min(100, potential + 5);
            }
        }
        int affinityBonus = hasDisciplineAffinity(player, discipline) ? 10 : 0;
        return Math.min(160, 80 + potential / 4 + affinityBonus);
    }

    public static int energy(Player player) {
        return energy(player, activeDiscipline(player));
    }

    public static int energy(Player player, String discipline) {
        CompoundTag tag = data(player);
        String id = EnergyDiscipline.fromId(discipline).id();
        String key = poolKey(id);
        if (!tag.contains(key)) tag.putInt(key, Math.max(1, maxEnergy(player, id) / 2));
        return Math.max(0, Math.min(maxEnergy(player, id), tag.getInt(key)));
    }

    public static String disciplinePoolSummary(Player player) {
        StringBuilder result = new StringBuilder();
        for (String id : EnergyDiscipline.ids()) {
            if (result.length() > 0) result.append(" | ");
            result.append(id).append(": ").append(energy(player, id)).append("/").append(maxEnergy(player, id));
        }
        return result.toString();
    }

    public static int stamina(Player player) {
        CompoundTag tag = data(player);
        if (!tag.contains("stamina")) tag.putInt("stamina", MAX_STAMINA);
        return Math.max(0, Math.min(MAX_STAMINA, tag.getInt("stamina")));
    }

    public static boolean spendEnergy(Player player, int amount) {
        int cost = energyCost(player, amount);
        String key = poolKey(activeDiscipline(player));
        if (energy(player) < cost) return false;
        data(player).putInt(key, energy(player) - cost);
        return true;
    }

    public static boolean spendStamina(Player player, int amount) {
        if (stamina(player) < amount) return false;
        data(player).putInt("stamina", stamina(player) - amount);
        return true;
    }

    public static void restoreEnergy(Player player, int amount) {
        String key = poolKey(activeDiscipline(player));
        int affinityRegen = hasDisciplineAffinity(player, activeDiscipline(player)) ? 1 : 0;
        int restored = Math.max(0, amount) + affinityRegen;
        data(player).putInt(key, Math.min(maxEnergy(player), energy(player) + restored));
    }

    public static void restoreStamina(Player player, int amount) {
        data(player).putInt("stamina", Math.min(MAX_STAMINA, stamina(player) + Math.max(0, amount)));
    }

    public static boolean coolingDown(Player player, String id) {
        return player.level().getGameTime() < data(player).getLong("cooldown_" + id);
    }

    public static int cooldownRemaining(Player player, String id) {
        return (int) Math.max(0, data(player).getLong("cooldown_" + id) - player.level().getGameTime());
    }

    public static void setCooldown(Player player, String id, int ticks) {
        data(player).putLong("cooldown_" + id, player.level().getGameTime() + ticks);
    }

    public static boolean isGuarding(Player player) {
        CompoundTag tag = data(player);
        if (tag.getBoolean("guarding") && player.level().getGameTime() >= tag.getLong("guard_until")) {
            tag.putBoolean("guarding", false);
        }
        return tag.getBoolean("guarding");
    }

    public static void setGuarding(Player player, boolean guarding) {
        CompoundTag tag = data(player);
        tag.putBoolean("guarding", guarding);
        tag.putLong("guard_until", guarding ? player.level().getGameTime() + 120L : 0L);
    }

    public static int registerBasicHit(Player player) {
        CompoundTag tag = data(player);
        long now = player.level().getGameTime();
        int combo = tag.getInt("combo");
        long lastHit = tag.getLong("last_hit");
        combo = now - lastHit <= 36L ? Math.min(5, combo + 1) : 1;
        tag.putInt("combo", combo);
        tag.putLong("last_hit", now);
        return combo;
    }

    public static int combo(Player player) {
        CompoundTag tag = data(player);
        if (player.level().getGameTime() - tag.getLong("last_hit") > 36L) {
            tag.putInt("combo", 0);
            return 0;
        }
        return tag.getInt("combo");
    }

    public static void addTraining(Player player, int amount) {
        CompoundTag tag = data(player);
        tag.putInt("training", Math.min(1000, Math.max(0, tag.getInt("training") + amount)));
    }

    public static int training(Player player) {
        return data(player).getInt("training");
    }

    public static int masteryLevel(Player player) {
        return Math.min(10, training(player) / 100);
    }

    public static float masteryMultiplier(Player player) {
        return 1.0F + masteryLevel(player) * 0.025F;
    }

    public static boolean isAwakened(Player player) {
        CompoundTag tag = data(player);
        long until = tag.getLong("awakening_until");
        if (until <= 0L) return false;
        if (player.level().getGameTime() >= until) {
            tag.remove("awakening_until");
            return false;
        }
        return true;
    }

    public static int awakeningTicksRemaining(Player player) {
        long remaining = data(player).getLong("awakening_until") - player.level().getGameTime();
        return (int) Math.max(0L, Math.min(200L, remaining));
    }

    public static boolean activateAwakening(Player player) {
        if (isAwakened(player) || coolingDown(player, "awakening")) return false;
        if (energy(player) < 60 || stamina(player) < 35) return false;
        spendEnergy(player, 60);
        spendStamina(player, 35);
        data(player).putLong("awakening_until", player.level().getGameTime() + 200L);
        setCooldown(player, "awakening", 1200);
        addTraining(player, 5);
        return true;
    }

    public static String activeQuest(Player player) {
        return data(player).getString("quest_id");
    }

    public static int questProgress(Player player) {
        return data(player).getInt("quest_progress");
    }

    public static void startHuntQuest(Player player) {
        CompoundTag tag = data(player);
        tag.putString("quest_id", "creature_hunt");
        tag.putInt("quest_progress", 0);
        tag.putInt("quest_goal", 3);
    }

    public static boolean advanceHuntQuest(Player player) {
        CompoundTag tag = data(player);
        if (!"creature_hunt".equals(tag.getString("quest_id"))) return false;
        int progress = tag.getInt("quest_progress") + 1;
        int goal = Math.max(1, tag.getInt("quest_goal"));
        if (progress >= goal) {
            tag.putString("quest_id", "");
            tag.putInt("quest_progress", 0);
            tag.putInt("quest_goal", 0);
            player.giveExperiencePoints(45);
            player.getInventory().add(net.minecraft.world.item.Items.EMERALD.getDefaultInstance());
            player.getInventory().add(net.minecraft.world.item.Items.EMERALD.getDefaultInstance());
            return true;
        }
        tag.putInt("quest_progress", progress);
        return false;
    }

    public static void tick(ServerPlayer player) {
        long now = player.level().getGameTime();
        boolean guarding = isGuarding(player);
        if (guarding && now % 12L == 0L && !spendStamina(player, 1)) {
            setGuarding(player, false);
            player.sendSystemMessage(net.minecraft.network.chat.Component.literal("Defesa encerrada: energia física esgotada."));
        } else if (!guarding && now % 8L == 0L) {
            restoreStamina(player, 1);
        }
        if (now % 20L == 0L) restoreEnergy(player, 1);
        if (now % 5L == 0L) NetworkHandler.syncCombat(player);
    }

    public static CompoundTag copyData(Player player) {
        return data(player).copy();
    }

    public static void restoreData(Player player, CompoundTag copy) {
        if (copy != null && !copy.isEmpty()) player.getPersistentData().put(NBT_KEY, copy.copy());
    }
}
