local GameConfig = {
    GameName = "Ragdoll Universe",
    Version = "0.4.0-alpha",
    NPC_COUNT = 8,
    NPC_NOTICE_DISTANCE = 42,
    NPC_KEEP_DISTANCE = 9,
    AI_UPDATE_INTERVAL = 0.8,
    INTERACTION_DISTANCE = 11,
    ARENA_HALF_SIZE = 90,
    NPC_RESPAWN_TIME = 8,
    MAX_PLAYER_HEALTH = 100,
    KILL_UNLOCK_THRESHOLD = 45,
    NPC_SPAWN_POSITIONS = {
        Vector3.new(-24, 4, -18),
        Vector3.new(24, 4, -18),
        Vector3.new(-24, 4, 18),
        Vector3.new(24, 4, 18),
        Vector3.new(-48, 4, 0),
        Vector3.new(48, 4, 0),
        Vector3.new(0, 4, -48),
        Vector3.new(0, 4, 48),
    },
}
return table.freeze(GameConfig)
