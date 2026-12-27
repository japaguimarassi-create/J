local GameConfig = {
    GameName = "Ragdoll Universe",
    Version = "0.2.0-alpha-test",
    NPC_COUNT = 4,
    NPC_NOTICE_DISTANCE = 28,
    NPC_KEEP_DISTANCE = 8,
    AI_UPDATE_INTERVAL = 1.25,
    INTERACTION_DISTANCE = 10,
    ARENA_HALF_SIZE = 80,
    NPC_SPAWN_POSITIONS = {
        Vector3.new(-14, 4, -10),
        Vector3.new(14, 4, -10),
        Vector3.new(-14, 4, 12),
        Vector3.new(14, 4, 12),
    },
}

return table.freeze(GameConfig)
