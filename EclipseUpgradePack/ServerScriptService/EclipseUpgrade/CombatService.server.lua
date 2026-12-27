local Players = game:GetService("Players")
local ReplicatedStorage = game:GetService("ReplicatedStorage")
local RunService = game:GetService("RunService")
local Config = require(script.Parent:WaitForChild("CombatConfig"))

local folder = ReplicatedStorage:FindFirstChild("EclipseUpgradeRemotes")
if not folder then
    folder = Instance.new("Folder")
    folder.Name = "EclipseUpgradeRemotes"
    folder.Parent = ReplicatedStorage
end

local remote = folder:FindFirstChild("CombatRequest")
if not remote then
    remote = Instance.new("RemoteEvent")
    remote.Name = "CombatRequest"
    remote.Parent = folder
end

local states = {}
local function newState()
    return { stamina = Config.MaxStamina, blocking = false, lastAction = {}, lastRequest = 0, lastStaminaUse = 0 }
end

local function characterParts(player)
    local character = player.Character
    if not character then return nil end
    local humanoid = character:FindFirstChildOfClass("Humanoid")
    local root = character:FindFirstChild("HumanoidRootPart")
    if not humanoid or not root or humanoid.Health <= 0 then return nil end
    return character, humanoid, root
end

local function publish(player, state)
    player:SetAttribute("EclipseStamina", math.floor(state.stamina + 0.5))
    player:SetAttribute("EclipseBlocking", state.blocking)
end

local function spend(player, state, amount)
    if state.stamina < amount then return false end
    state.stamina -= amount
    state.lastStaminaUse = os.clock()
    publish(player, state)
    return true
end

local function ready(state, action, cooldown)
    return os.clock() - (state.lastAction[action] or 0) >= cooldown
end

local function markAction(state, action)
    state.lastAction[action] = os.clock()
end

local function hit(player, damage, range, boxSize)
    local character, _, root = characterParts(player)
    if not character then return end

    local params = OverlapParams.new()
    params.FilterType = Enum.RaycastFilterType.Exclude
    params.FilterDescendantsInstances = { character }

    local cf = root.CFrame * CFrame.new(0, 0, -(range * 0.5 + 1))
    local hitParts = workspace:GetPartBoundsInBox(cf, boxSize, params)
    local rayParams = RaycastParams.new()
    rayParams.FilterType = Enum.RaycastFilterType.Exclude
    rayParams.FilterDescendantsInstances = { character }
    local hitHumanoids = {}

    for _, part in ipairs(hitParts) do
        local model = part:FindFirstAncestorOfClass("Model")
        local targetHumanoid = model and model:FindFirstChildOfClass("Humanoid")
        if targetHumanoid and targetHumanoid.Health > 0 and not hitHumanoids[targetHumanoid] then
            local targetPlayer = Players:GetPlayerFromCharacter(model)
            local sameFaction = targetPlayer
                and player:GetAttribute("Faction") ~= nil
                and player:GetAttribute("Faction") == targetPlayer:GetAttribute("Faction")

            if targetPlayer and not Config.AllowPvP then continue end
            if sameFaction and not Config.FriendlyFire then continue end

            local targetRoot = model:FindFirstChild("HumanoidRootPart")
            local destination = targetRoot and targetRoot.Position or part.Position
            local ray = workspace:Raycast(root.Position, destination - root.Position, rayParams)
            if ray and not ray.Instance:IsDescendantOf(model) then continue end

            hitHumanoids[targetHumanoid] = true
            local targetState = targetPlayer and states[targetPlayer]
            local finalDamage = targetState and targetState.blocking
                and damage * Config.BlockDamageMultiplier or damage
            targetHumanoid:TakeDamage(finalDamage)
        end
    end
end

local actions = {
    Light = { cost = Config.LightCost, cooldown = Config.LightCooldown, damage = Config.LightDamage, range = Config.LightRange, box = Config.LightBox },
    Heavy = { cost = Config.HeavyCost, cooldown = Config.HeavyCooldown, damage = Config.HeavyDamage, range = Config.HeavyRange, box = Config.HeavyBox },
    Skill = { cost = Config.SkillCost, cooldown = Config.SkillCooldown, damage = Config.SkillDamage, range = Config.SkillRange, box = Config.SkillBox },
}

local function act(player, action)
    local state = states[player]
    if not state then return end
    local character, humanoid, root = characterParts(player)
    if not character then return end

    if action == "BlockStart" then
        if state.stamina <= 0 then return end
        state.blocking = true
        publish(player, state)
        return
    elseif action == "BlockEnd" then
        state.blocking = false
        publish(player, state)
        return
    elseif action == "Dodge" then
        if not ready(state, action, Config.DodgeCooldown) then return end
        if not spend(player, state, Config.DodgeCost) then return end
        markAction(state, action)
        local direction = humanoid.MoveDirection
        if direction.Magnitude < 0.1 then direction = root.CFrame.LookVector end
        root.AssemblyLinearVelocity = Vector3.new(direction.Unit.X * 48, math.max(root.AssemblyLinearVelocity.Y, 5), direction.Unit.Z * 48)
        return
    end

    local spec = actions[action]
    if not spec or state.blocking then return end
    if not ready(state, action, spec.cooldown) then return end
    if not spend(player, state, spec.cost) then return end
    markAction(state, action)
    hit(player, spec.damage, spec.range, spec.box)
end

local function addPlayer(player)
    local state = newState()
    states[player] = state
    publish(player, state)
    player.CharacterAdded:Connect(function()
        state.blocking = false
        state.stamina = Config.MaxStamina
        state.lastAction = {}
        publish(player, state)
    end)
end

Players.PlayerAdded:Connect(addPlayer)
Players.PlayerRemoving:Connect(function(player) states[player] = nil end)
for _, player in ipairs(Players:GetPlayers()) do addPlayer(player) end

local allowed = { Light = true, Heavy = true, Skill = true, Dodge = true, BlockStart = true, BlockEnd = true }
remote.OnServerEvent:Connect(function(player, action)
    local state = states[player]
    if not state or type(action) ~= "string" or not allowed[action] then return end
    if action == "BlockEnd" then
        act(player, action)
        return
    end

    local now = os.clock()
    if now - state.lastRequest < 1 / Config.RequestRate then return end
    state.lastRequest = now
    act(player, action)
end)

local accumulator = 0
RunService.Heartbeat:Connect(function(dt)
    accumulator += dt
    if accumulator < 0.2 then return end
    local elapsed = accumulator
    accumulator = 0
    local now = os.clock()
    for player, state in pairs(states) do
        if player.Parent == Players then
            if state.blocking then
                state.stamina = math.max(0, state.stamina - Config.BlockDrainPerSecond * elapsed)
                state.lastStaminaUse = now
                if state.stamina <= 0 then state.blocking = false end
                publish(player, state)
            elseif now - state.lastStaminaUse >= Config.StaminaRegenDelay and state.stamina < Config.MaxStamina then
                state.stamina = math.min(Config.MaxStamina, state.stamina + Config.StaminaRegenPerSecond * elapsed)
                publish(player, state)
            end
        end
    end
end)
