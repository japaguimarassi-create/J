package com.originalverse.client;

public final class ClientCombatData {
    public static int energy = 100;
    public static int maxEnergy = 100;
    public static int stamina = 100;
    public static int maxStamina = 100;
    public static int combo;
    public static int masteryLevel;
    public static int awakeningTicks;
    public static String disciplineId = "vital_force";
    public static boolean guarding;
    public static boolean awakened;

    private ClientCombatData() { }

    public static void update(int currentEnergy, int energyMaximum, int currentStamina,
                              int staminaMaximum, int currentCombo, boolean isGuarding,
                              boolean isAwakened, int remainingAwakeningTicks,
                              int currentMasteryLevel, String activeDiscipline) {
        energy = Math.max(0, currentEnergy);
        maxEnergy = Math.max(1, energyMaximum);
        stamina = Math.max(0, currentStamina);
        maxStamina = Math.max(1, staminaMaximum);
        combo = Math.max(0, currentCombo);
        masteryLevel = Math.max(0, Math.min(10, currentMasteryLevel));
        awakeningTicks = Math.max(0, Math.min(200, remainingAwakeningTicks));
        disciplineId = activeDiscipline == null || activeDiscipline.isBlank() ? "vital_force" : activeDiscipline;
        guarding = isGuarding;
        awakened = isAwakened;
    }
}
