package com.originalverse.client;

public final class ClientCombatData {
    public static int energy = 100;
    public static int maxEnergy = 100;
    public static int stamina = 100;
    public static int maxStamina = 100;
    public static int combo;
    public static boolean guarding;

    private ClientCombatData() { }

    public static void update(int currentEnergy, int energyMaximum, int currentStamina,
                              int staminaMaximum, int currentCombo, boolean isGuarding) {
        energy = Math.max(0, currentEnergy);
        maxEnergy = Math.max(1, energyMaximum);
        stamina = Math.max(0, currentStamina);
        maxStamina = Math.max(1, staminaMaximum);
        combo = Math.max(0, currentCombo);
        guarding = isGuarding;
    }
}
