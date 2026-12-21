package br.com.japa.calamity.vow;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public final class VowCatalog {
    private static final Map<String, VowOption> SACRIFICES = new LinkedHashMap<>();
    private static final Map<String, VowOption> REWARDS = new LinkedHashMap<>();

    public static final List<String> ACTIVATIONS = List.of(
            "always", "fight_toggle", "hold", "conditional"
    );
    public static final List<String> CONDITIONS = List.of(
            "health_below_50", "health_below_33", "knocked_down", "grabbed", "guard_broken"
    );
    public static final List<String> DURATIONS = List.of(
            "ten_seconds", "until_death_or_logout", "permanent"
    );
    public static final List<String> TARGETS = List.of("body", "move");

    static {
        addSacrifice(new VowOption("health_tenth", "Give up 10% maximum health", 1,
                "Detailed community guide value: 1 Link.", true));
        addSacrifice(new VowOption("health_bleed", "Lose 1% health every second", 2,
                "Detailed community guide value: 2 Links.", true));
        addSacrifice(new VowOption("left_arm", "Break the left arm", 4,
                "Detailed community guide value: 4 Links; distinct from the both-arms option below.", true));
        addSacrifice(new VowOption("right_arm", "Break the right arm", 4,
                "Cursed Legacy counterpart balance value; single-arm option.", false));
        addSacrifice(new VowOption("left_leg", "Break the left leg", 5,
                "Detailed community guide value: 5 Links; distinct from the both-legs option below.", true));
        addSacrifice(new VowOption("right_leg", "Break the right leg", 5,
                "Cursed Legacy counterpart balance value; single-leg option.", false));
        addSacrifice(new VowOption("broken_arms", "Give up both arms", 12,
                "Severe restriction of arm-based actions. The 12-link value is documented by community testing.", true));
        addSacrifice(new VowOption("broken_legs", "Give up both legs", 10,
                "Severe restriction of movement. The 10-link value is documented by community testing.", true));
        addSacrifice(new VowOption("one_life", "Sacrifice one life", 12,
                "Lose one life in exchange for links. The 12-link value is documented by community testing.", true));
        addSacrifice(new VowOption("chant_windup", "Add a 2-3 second chant", 4,
                "Adds a casting delay. Four links is this mod's default inside the observed 2-6 range.", true));
        addSacrifice(new VowOption("health_fifth", "Give up one fifth of maximum health", 3,
                "Custom Cursed Legacy balance value; the source game value was not consistently captured.", false));
        addSacrifice(new VowOption("ce_third", "Give up one third of cursed energy", 3,
                "Custom Cursed Legacy balance value; the source game value was not consistently captured.", false));
        addSacrifice(new VowOption("reversal_half", "Give up half the reversal resource", 3,
                "Custom Cursed Legacy balance value.", false));
        addSacrifice(new VowOption("forbid_move", "Swear never to use one selected move", 3,
                "The selected move is disabled while the vow remains active. Custom link value.", false));
        addSacrifice(new VowOption("oath_no_retreat", "Never retreat from a declared fight", 3,
                "Breaking the oath triggers the Vow Breaker penalty. Custom link value.", false));
        addSacrifice(new VowOption("oath_strike_first", "You must strike first", 3,
                "Breaking the oath triggers the Vow Breaker penalty. Custom link value.", false));
        addSacrifice(new VowOption("forbid_domain", "Give up Domain Expansion", 4,
                "Domain Expansion is unavailable while the vow remains active. Custom link value.", false));
        addSacrifice(new VowOption("forbid_rct", "Give up Reverse Cursed Technique", 4,
                "Reverse Cursed Technique is unavailable while the vow remains active. Custom link value.", false));
        addSacrifice(new VowOption("forbid_weapon", "Give up one weapon category", 2,
                "The selected weapon category cannot be equipped. Custom link value.", false));
        addSacrifice(new VowOption("forbid_dash", "Give up dashing", 2,
                "Dash actions are disabled while the vow remains active. Custom link value.", false));

        addReward(new VowOption("technique_damage_25", "Technique damage +25%", 4,
                "Raises cursed-technique damage. The 75% overall cap follows community testing.", false));
        addReward(new VowOption("physical_damage_25", "Physical damage +25%", 4,
                "Raises physical damage. Custom link cost.", false));
        addReward(new VowOption("damage_reduction_10", "Damage reduction +10%", 4,
                "The total damage-reduction cap is 40% in this default balance profile.", false));
        addReward(new VowOption("max_ce_25", "Maximum cursed energy +25%", 4,
                "Increases maximum cursed energy. Custom link cost.", false));
        addReward(new VowOption("ce_regen_25", "Cursed-energy regeneration +25%", 4,
                "Increases cursed-energy regeneration. Custom link cost.", false));
        addReward(new VowOption("rct_speed_25", "Reverse Cursed Technique speed +25%", 3,
                "Improves healing speed. Custom link cost.", false));
        addReward(new VowOption("black_flash_rate_25", "Black Flash chance +25%", 4,
                "Improves Black Flash frequency, subject to the per-character cap.", false));
        addReward(new VowOption("cooldown_reset", "Reset one cooldown", 2,
                "One-time effect. Custom link cost.", false));
        addReward(new VowOption("ce_refill", "Refill cursed energy", 3,
                "One-time effect. Custom link cost.", false));
        addReward(new VowOption("stand_up", "Recover from knockdown", 3,
                "One-time effect. Custom link cost.", false));
        addReward(new VowOption("unlock_move_once", "Use one locked move once", 5,
                "One-time effect. Custom link cost.", false));
        addReward(new VowOption("next_move_max_output", "Next move uses maximum output", 3,
                "One-time effect. Custom link cost.", false));
        addReward(new VowOption("bleed", "Add bleed to the bound move", 2,
                "Move-specific modifier. Custom link cost.", false));
        addReward(new VowOption("guard_break", "Make the bound move break guard", 2,
                "Move-specific modifier. Custom link cost.", false));
        addReward(new VowOption("unparryable", "Make the bound move unparryable", 3,
                "Move-specific modifier. Custom link cost.", false));
        addReward(new VowOption("unblockable", "Make the bound move unblockable", 3,
                "Move-specific modifier. Custom link cost.", false));
        addReward(new VowOption("poison", "Add poison to the bound move", 3,
                "Original Cursed Legacy expansion, not a documented default Calamity option.", false));
        addReward(new VowOption("lifesteal", "Add limited lifesteal to the bound move", 4,
                "Original Cursed Legacy expansion, not a documented default Calamity option.", false));
    }

    private VowCatalog() {
    }

    private static void addSacrifice(VowOption option) {
        SACRIFICES.put(option.id(), option);
    }

    private static void addReward(VowOption option) {
        REWARDS.put(option.id(), option);
    }

    public static Optional<VowOption> sacrifice(String id) {
        return Optional.ofNullable(SACRIFICES.get(id));
    }

    public static Optional<VowOption> reward(String id) {
        return Optional.ofNullable(REWARDS.get(id));
    }

    public static Map<String, VowOption> sacrifices() {
        return Map.copyOf(SACRIFICES);
    }

    public static Map<String, VowOption> rewards() {
        return Map.copyOf(REWARDS);
    }
}
