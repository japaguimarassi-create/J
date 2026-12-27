from pathlib import Path
import sys

root = Path(sys.argv[1] if len(sys.argv) > 1 else "eclipse-blood-breath-roblox")
combat_path = root / "src/server/Services/CombatService.lua"
npc_path = root / "src/server/Services/NPCService.lua"

def replace_once(source, old, new, label):
    count = source.count(old)
    if count != 1:
        raise SystemExit(f"{label}: expected exactly one match, found {count}")
    return source.replace(old, new, 1)

combat = combat_path.read_text()

combat = replace_once(
    combat,
    "local cooldowns = {}\n",
    "local cooldowns = {}\nlocal requestTimes = {}\n",
    "combat state tables",
)

combat = replace_once(
    combat,
    '''local function ready(player, action, cooldown)
\tlocal tableForPlayer = getCooldownTable(player)
\tlocal now = os.clock()
\tif now - (tableForPlayer[action] or 0) < cooldown then
\t\treturn false
\tend
\ttableForPlayer[action] = now
\treturn true
end''',
    '''local function ready(player, action, cooldown)
\tlocal tableForPlayer = getCooldownTable(player)
\treturn os.clock() - (tableForPlayer[action] or 0) >= cooldown
end

local function markCooldown(player, action)
\tgetCooldownTable(player)[action] = os.clock()
end''',
    "cooldown semantics",
)

combat = replace_once(
    combat,
    "local function performHitbox(player, action, settings)",
    '''local function canSeeTarget(character, origin, targetModel, targetRoot)
\tlocal direction = targetRoot.Position - origin
\tif direction.Magnitude <= 0.001 then
\t\treturn true
\tend
\tlocal params = RaycastParams.new()
\tparams.FilterType = Enum.RaycastFilterType.Exclude
\tparams.FilterDescendantsInstances = { character }
\tparams.IgnoreWater = true
\tlocal result = Workspace:Raycast(origin, direction, params)
\treturn result == nil or result.Instance:IsDescendantOf(targetModel)
end

local function performHitbox(player, action, settings)''',
    "player hitbox line-of-sight helper",
)

combat = replace_once(
    combat,
    "if targetRoot and (targetRoot.Position - root.Position).Magnitude <= settings.Range + 3 then",
    "if targetRoot and (targetRoot.Position - root.Position).Magnitude <= settings.Range + 3 and canSeeTarget(character, root.Position, target, targetRoot) then",
    "normal attack obstruction check",
)

combat = replace_once(
    combat,
    "if targetRoot and (targetRoot.Position - root.Position).Magnitude <= settings.Range + 4 then",
    "if targetRoot and (targetRoot.Position - root.Position).Magnitude <= settings.Range + 4 and canSeeTarget(character, root.Position, target, targetRoot) then",
    "skill obstruction check",
)

combat = replace_once(
    combat,
    '''\tplayer:SetAttribute("CombatLocked", true)
\tremotes.CombatFeedback:FireAllClients("attack_windup", character:GetPivot().Position, settings.Range, profile.Faction)''',
    '''\tplayer:SetAttribute("CombatLocked", true)
\tmarkCooldown(player, action)
\tremotes.CombatFeedback:FireAllClients("attack_windup", character:GetPivot().Position, settings.Range, profile.Faction)''',
    "commit normal attack cooldown",
)

combat = replace_once(
    combat,
    '''\tplayer:SetAttribute("Energy", energy - settings.EnergyCost)
\tplayer:SetAttribute("CombatLocked", true)
\tremotes.CombatFeedback:FireAllClients("skill_windup", character:GetPivot().Position, settings.Radius, profile.Faction)''',
    '''\tmarkCooldown(player, "Skill")
\tplayer:SetAttribute("Energy", energy - settings.EnergyCost)
\tplayer:SetAttribute("CombatLocked", true)
\tremotes.CombatFeedback:FireAllClients("skill_windup", character:GetPivot().Position, settings.Radius, profile.Faction)''',
    "commit skill cooldown",
)

combat = replace_once(
    combat,
    '''\tplayer:SetAttribute("Energy", energy - settings.EnergyCost)
\tplayer:SetAttribute("DodgingUntil", os.clock() + settings.Duration)''',
    '''\tmarkCooldown(player, "Dodge")
\tplayer:SetAttribute("Energy", energy - settings.EnergyCost)
\tplayer:SetAttribute("DodgingUntil", os.clock() + settings.Duration)''',
    "commit dodge cooldown",
)

combat = replace_once(
    combat,
    '''\tremotes.CombatRequest.OnServerEvent:Connect(function(player, action)
\t\tif typeof(action) ~= "string" or #action > 20 then
\t\t\treturn
\t\tend
\t\tif action == "Light" or action == "Heavy" then''',
    '''\tremotes.CombatRequest.OnServerEvent:Connect(function(player, action)
\t\tif typeof(action) ~= "string" or #action > 20 then
\t\t\treturn
\t\tend
\t\tlocal allowed = action == "Light" or action == "Heavy" or action == "Skill"
\t\t\tor action == "Dodge" or action == "BlockStart" or action == "BlockEnd"
\t\tif not allowed then
\t\t\treturn
\t\tend
\t\tlocal now = os.clock()
\t\tif action ~= "BlockEnd" then
\t\t\tlocal lastRequest = requestTimes[player.UserId] or 0
\t\t\tif now - lastRequest < 1 / 18 then
\t\t\t\treturn
\t\t\tend
\t\t\trequestTimes[player.UserId] = now
\t\tend
\t\tif action == "Light" or action == "Heavy" then''',
    "server action allowlist and request rate limit",
)

combat = replace_once(
    combat,
    '''\tPlayers.PlayerRemoving:Connect(function(player)
\t\tcooldowns[player.UserId] = nil
\tend)''',
    '''\tPlayers.PlayerRemoving:Connect(function(player)
\t\tcooldowns[player.UserId] = nil
\t\trequestTimes[player.UserId] = nil
\tend)''',
    "request limiter cleanup",
)

combat_path.write_text(combat)

npc = npc_path.read_text()
npc = replace_once(
    npc,
    '''local function damagePlayer(player, humanoid, baseDamage)
\tif not player or not humanoid or humanoid.Health <= 0 then
\t\treturn
\tend

\tlocal dodgeUntil = player:GetAttribute("DodgingUntil") or 0
\tif dodgeUntil > os.clock() then
\t\tremotes.CombatFeedback:FireAllClients("dodge", player.Character.HumanoidRootPart.Position, 4, "")
\t\treturn
\tend

\tlocal damage = baseDamage
\tif player:GetAttribute("Blocking") == true then
\t\tdamage = math.max(1, math.floor(baseDamage * Config.Combat.BlockDamageMultiplier))
\tend

\thumanoid:TakeDamage(damage)
\tremotes.CombatFeedback:FireAllClients("enemy_hit", player.Character.HumanoidRootPart.Position, 5, "")
end''',
    '''local function damagePlayer(player, humanoid, baseDamage, attackerRoot, attackerModel)
\tif not player or not humanoid or humanoid.Health <= 0 then
\t\treturn
\tend

\tlocal character = player.Character
\tlocal victimRoot = character and character:FindFirstChild("HumanoidRootPart")
\tif not character or not victimRoot then
\t\treturn
\tend

\tif attackerRoot and attackerModel then
\t\tlocal direction = victimRoot.Position - attackerRoot.Position
\t\tlocal params = RaycastParams.new()
\t\tparams.FilterType = Enum.RaycastFilterType.Exclude
\t\tparams.FilterDescendantsInstances = { attackerModel }
\t\tparams.IgnoreWater = true
\t\tlocal result = Workspace:Raycast(attackerRoot.Position, direction, params)
\t\tif result and not result.Instance:IsDescendantOf(character) then
\t\t\treturn
\t\tend
\tend

\tlocal dodgeUntil = player:GetAttribute("DodgingUntil") or 0
\tif dodgeUntil > os.clock() then
\t\tremotes.CombatFeedback:FireAllClients("dodge", victimRoot.Position, 4, "")
\t\treturn
\tend

\tlocal damage = baseDamage
\tif player:GetAttribute("Blocking") == true then
\t\tdamage = math.max(1, math.floor(baseDamage * Config.Combat.BlockDamageMultiplier))
\tend

\thumanoid:TakeDamage(damage)
\tremotes.CombatFeedback:FireAllClients("enemy_hit", victimRoot.Position, 5, "")
end''',
    "NPC damage line-of-sight and character safety",
)

npc = replace_once(
    npc,
    "damagePlayer(victim, victimHumanoid, settings.Damage)",
    "damagePlayer(victim, victimHumanoid, settings.Damage, root, model)",
    "boss attack line-of-sight arguments",
)
npc = replace_once(
    npc,
    "damagePlayer(player, targetHumanoid, settings.Damage)",
    "damagePlayer(player, targetHumanoid, settings.Damage, root, model)",
    "enemy attack line-of-sight arguments",
)
npc_path.write_text(npc)

print("ECLIPSE_HARDENING_V1 applied")
print("Combat: cooldowns commit only after validation; remote action allowlist and 18 req/s limiter; player hitboxes respect walls.")
print("NPCs: attacks respect walls; missing character roots are handled safely; block and dodge behavior preserved.")
