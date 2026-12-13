package com.originalverse.domain;

import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;

import java.util.UUID;

public final class CombatStats {
    private static final UUID VITALITY = UUID.fromString("c5a9f3a0-0f19-4b6a-9c43-13b73c7b1101");
    private static final UUID AGILITY = UUID.fromString("c5a9f3a0-0f19-4b6a-9c43-13b73c7b1102");
    private static final UUID CLASS_DAMAGE = UUID.fromString("c5a9f3a0-0f19-4b6a-9c43-13b73c7b1103");
    private static final UUID CLASS_ARMOR = UUID.fromString("c5a9f3a0-0f19-4b6a-9c43-13b73c7b1104");

    private CombatStats() { }

    public static void apply(Player player) {
        AttributeInstance health = player.getAttribute(Attributes.MAX_HEALTH);
        AttributeInstance speed = player.getAttribute(Attributes.MOVEMENT_SPEED);
        AttributeInstance damage = player.getAttribute(Attributes.ATTACK_DAMAGE);
        AttributeInstance armor = player.getAttribute(Attributes.ARMOR);
        remove(health, VITALITY);
        remove(speed, AGILITY);
        remove(damage, CLASS_DAMAGE);
        remove(armor, CLASS_ARMOR);

        CharacterProfile profile = CharacterProfile.load(player);
        if (!profile.hasIdentity()) return;
        SpeciesDefinition first = SpeciesCatalog.find(profile.primarySpecies());
        if (first == null) return;
        double vitality = first.vitality();
        double agility = first.agility();
        if (profile.isHybrid()) {
            SpeciesDefinition second = SpeciesCatalog.find(profile.secondarySpecies());
            if (second != null) {
                double weight = switch (profile.phenotype()) {
                    case "primary_dominant" -> 0.70;
                    case "secondary_dominant" -> 0.30;
                    default -> 0.50;
                };
                vitality = first.vitality() * weight + second.vitality() * (1.0 - weight);
                agility = first.agility() * weight + second.agility() * (1.0 - weight);
            }
        }
        add(health, new AttributeModifier(VITALITY, "OriginalVerse vitality", (vitality - 50.0) * 0.004, AttributeModifier.Operation.MULTIPLY_BASE));
        add(speed, new AttributeModifier(AGILITY, "OriginalVerse agility", (agility - 50.0) * 0.0012, AttributeModifier.Operation.MULTIPLY_BASE));

        String id = profile.classId();
        if (id.equals("vanguard") || id.equals("berserker") || id.equals("duelist") || id.equals("pugilist")) {
            add(damage, new AttributeModifier(CLASS_DAMAGE, "OriginalVerse combat discipline",
                    id.equals("berserker") ? 0.12 : 0.06, AttributeModifier.Operation.MULTIPLY_BASE));
        }
        if (id.equals("warden") || id.equals("sentinel") || id.equals("paladin")) {
            add(armor, new AttributeModifier(CLASS_ARMOR, "OriginalVerse defensive discipline",
                    id.equals("paladin") ? 2.0 : 1.0, AttributeModifier.Operation.ADDITION));
        }
        if (health != null) player.setHealth(Math.min(player.getHealth(), (float) health.getValue()));
    }

    private static void remove(AttributeInstance instance, UUID id) {
        if (instance != null) instance.removeModifier(id);
    }

    private static void add(AttributeInstance instance, AttributeModifier modifier) {
        if (instance != null) instance.addTransientModifier(modifier);
    }
}
