package com.originalverse.domain;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.player.Player;

public final class CharacterProfile {
    public static final String NBT_KEY = "originalverse:character_profile";

    private final String primarySpecies;
    private final int primaryLineageSlot;
    private final String secondarySpecies;
    private final int secondaryLineageSlot;
    private final String phenotype;
    private final String classId;
    private final String professionId;
    private final String energyDiscipline;

    private CharacterProfile(String primarySpecies, int primaryLineageSlot, String secondarySpecies,
                             int secondaryLineageSlot, String phenotype, String classId, String professionId, String energyDiscipline) {
        this.primarySpecies = primarySpecies;
        this.primaryLineageSlot = primaryLineageSlot;
        this.secondarySpecies = secondarySpecies;
        this.secondaryLineageSlot = secondaryLineageSlot;
        this.phenotype = phenotype;
        this.classId = classId;
        this.professionId = professionId;
        this.energyDiscipline = EnergyDiscipline.fromId(energyDiscipline).id();
    }

    public static CharacterProfile load(Player player) {
        CompoundTag tag = player.getPersistentData().getCompound(NBT_KEY);
        return new CharacterProfile(tag.getString("primary_species"), tag.getInt("primary_lineage_slot"),
                tag.getString("secondary_species"), tag.getInt("secondary_lineage_slot"),
                tag.getString("phenotype"), tag.getString("class_id"), tag.getString("profession_id"),
                tag.getString("energy_discipline").isBlank()
                        ? EnergyDiscipline.defaultForSpecies(tag.getString("primary_species")).id()
                        : tag.getString("energy_discipline"));
    }

    public static CharacterProfile pure(String species, int lineageSlot, CharacterProfile previous) {
        return new CharacterProfile(species, lineageSlot, "", 0, "none",
                previous.classId, previous.professionId, EnergyDiscipline.defaultForSpecies(species).id());
    }

    public static CharacterProfile hybrid(String primary, int primarySlot, String secondary, int secondarySlot,
                                          String phenotype, CharacterProfile previous) {
        return new CharacterProfile(primary, primarySlot, secondary, secondarySlot, phenotype,
                previous.classId, previous.professionId, EnergyDiscipline.defaultForSpecies(primary).id());
    }

    public void save(Player player) {
        CompoundTag tag = new CompoundTag();
        tag.putString("primary_species", primarySpecies);
        tag.putInt("primary_lineage_slot", primaryLineageSlot);
        tag.putString("secondary_species", secondarySpecies);
        tag.putInt("secondary_lineage_slot", secondaryLineageSlot);
        tag.putString("phenotype", phenotype);
        tag.putString("class_id", classId);
        tag.putString("profession_id", professionId);
        tag.putString("energy_discipline", energyDiscipline);
        player.getPersistentData().put(NBT_KEY, tag);
        if (!player.level().isClientSide && player instanceof net.minecraft.server.level.ServerPlayer serverPlayer) {
            com.originalverse.network.NetworkHandler.syncPlayerAppearance(serverPlayer);
        }
    }

    public CharacterProfile withClass(String value) {
        return new CharacterProfile(primarySpecies, primaryLineageSlot, secondarySpecies, secondaryLineageSlot,
                phenotype, value, professionId, energyDiscipline);
    }

    public CharacterProfile withProfession(String value) {
        return new CharacterProfile(primarySpecies, primaryLineageSlot, secondarySpecies, secondaryLineageSlot,
                phenotype, classId, value, energyDiscipline);
    }

    public boolean hasIdentity() { return !primarySpecies.isBlank(); }
    public boolean isHybrid() { return !secondarySpecies.isBlank(); }
    public String primarySpecies() { return primarySpecies; }
    public int primaryLineageSlot() { return primaryLineageSlot; }
    public String secondarySpecies() { return secondarySpecies; }
    public int secondaryLineageSlot() { return secondaryLineageSlot; }
    public String phenotype() { return phenotype; }
    public String classId() { return classId; }
    public String professionId() { return professionId; }
    public String energyDiscipline() { return energyDiscipline; }

    public CharacterProfile withEnergyDiscipline(String value) {
        return new CharacterProfile(primarySpecies, primaryLineageSlot, secondarySpecies, secondaryLineageSlot,
                phenotype, classId, professionId, EnergyDiscipline.fromId(value).id());
    }

    public String skinResource() {
        if (!hasIdentity()) return "";
        if (isHybrid()) {
            return "assets/originalverse/textures/entity/player/hybrid_" + primarySpecies + "_"
                    + secondarySpecies + "_" + CharacterCatalog.hybridSkinVariant(
                    primarySpecies, secondarySpecies, phenotype) + ".png";
        }
        return "assets/originalverse/textures/entity/player/" + primarySpecies + "_"
                + CharacterCatalog.speciesSkinVariant(primarySpecies, primaryLineageSlot) + ".png";
    }
}
