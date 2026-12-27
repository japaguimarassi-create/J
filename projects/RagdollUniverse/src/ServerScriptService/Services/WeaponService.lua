local Players = game:GetService("Players")
local ReplicatedStorage = game:GetService("ReplicatedStorage")
local ServerStorage = game:GetService("ServerStorage")
local Workspace = game:GetService("Workspace")
local Debris = game:GetService("Debris")
local TweenService = game:GetService("TweenService")

local WeaponService = {}
local definitions = {
    {
        name = "Pulse Blaster",
        damage = 20,
        range = 180,
        cooldown = 0.38,
        radius = 0,
        unlock = 0,
        color = Color3.fromRGB(70, 190, 255),
    },
    {
        name = "Void Repeater",
        damage = 14,
        range = 165,
        cooldown = 0.14,
        radius = 0,
        unlock = 45,
        color = Color3.fromRGB(170, 80, 255),
    },
    {
        name = "Gravity Burst",
        damage = 38,
        range = 125,
        cooldown = 1.1,
        radius = 13,
        unlock = 45,
        color = Color3.fromRGB(190, 75, 255),
    },
    {
        name = "Nova Lance",
        damage = 66,
        range = 220,
        cooldown = 1.9,
        radius = 6,
        unlock = 45,
        color = Color3.fromRGB(225, 120, 255),
    },
}

local templates
local progression
local ragdollService
local lastShot = {}
local started = false
local weaponFireRemote

local function findDefinition(name)
    for _, definition in ipairs(definitions) do
        if definition.name == name then
            return definition
        end
    end
    return nil
end

local function createEffect(position, color, size)
    local orb = Instance.new("Part")
    orb.Name = "RU_PurpleImpact"
    orb.Shape = Enum.PartType.Ball
    orb.Size = Vector3.new(size, size, size)
    orb.CFrame = CFrame.new(position)
    orb.Anchored = true
    orb.CanCollide = false
    orb.CanTouch = false
    orb.CanQuery = false
    orb.Material = Enum.Material.Neon
    orb.Color = color
    orb.Transparency = 0.15
    orb.Parent = Workspace
    local tween = TweenService:Create(orb, TweenInfo.new(0.28, Enum.EasingStyle.Quad, Enum.EasingDirection.Out), {
        Size = Vector3.new(size * 2.8, size * 2.8, size * 2.8),
        Transparency = 1,
    })
    tween:Play()
    Debris:AddItem(orb, 0.35)
end

local function createTracer(origin, finish, color)
    local distance = (finish - origin).Magnitude
    if distance < 0.1 then
        return
    end
    local beam = Instance.new("Part")
    beam.Name = "RU_WeaponTrace"
    beam.Anchored = true
    beam.CanCollide = false
    beam.CanTouch = false
    beam.CanQuery = false
    beam.Material = Enum.Material.Neon
    beam.Color = color
    beam.Transparency = 0.18
    beam.Size = Vector3.new(0.11, 0.11, distance)
    beam.CFrame = CFrame.lookAt((origin + finish) * 0.5, finish)
    beam.Parent = Workspace
    Debris:AddItem(beam, 0.08)
end

local function createPurpleSplatter(position)
    local offsets = {
        Vector3.new(0.55, 0.15, 0),
        Vector3.new(-0.45, 0.22, 0.18),
        Vector3.new(0.1, -0.28, 0.48),
        Vector3.new(-0.12, 0.32, -0.42),
        Vector3.new(0.38, -0.12, -0.3),
    }
    for _, offset in ipairs(offsets) do
        local droplet = Instance.new("Part")
        droplet.Name = "RU_StylizedPurpleSplatter"
        droplet.Shape = Enum.PartType.Ball
        droplet.Size = Vector3.new(0.18, 0.18, 0.18)
        droplet.Position = position + offset * 0.35
        droplet.Anchored = true
        droplet.CanCollide = false
        droplet.CanTouch = false
        droplet.CanQuery = false
        droplet.Material = Enum.Material.Neon
        droplet.Color = Color3.fromRGB(154, 55, 225)
        droplet.Parent = Workspace
        local tween = TweenService:Create(droplet, TweenInfo.new(0.32, Enum.EasingStyle.Quad, Enum.EasingDirection.Out), {
            Position = position + offset * 1.5,
            Size = Vector3.new(0.06, 0.06, 0.06),
            Transparency = 1,
        })
        tween:Play()
        Debris:AddItem(droplet, 0.38)
    end
end

local function findHumanoid(part)
    local current = part
    while current and current ~= Workspace do
        if current:IsA("Model") then
            local humanoid = current:FindFirstChildOfClass("Humanoid")
            if humanoid then
                return current, humanoid
            end
        end
        current = current.Parent
    end
    return nil, nil
end

local function tagHumanoid(humanoid, player)
    local old = humanoid:FindFirstChild("creator")
    if old then
        old:Destroy()
    end
    humanoid:SetAttribute("RU_LastAttackerUserId", player.UserId)
    humanoid:SetAttribute("RU_LastHitAt", os.clock())
    local tag = Instance.new("ObjectValue")
    tag.Name = "creator"
    tag.Value = player
    tag.Parent = humanoid
    Debris:AddItem(tag, 10)
end

local function damageModel(player, model, humanoid, amount)
    if not model or not humanoid or humanoid.Health <= 0 then
        return
    end
    if player.Character == model or Players:GetPlayerFromCharacter(model) then
        return
    end
    if not model:IsDescendantOf(Workspace) then
        return
    end
    tagHumanoid(humanoid, player)
    createPurpleSplatter(model:GetPivot().Position)
    local before = humanoid.Health
    humanoid:TakeDamage(amount)
    if before > amount and amount >= 35 and ragdollService then
        task.defer(function()
            if model.Parent and humanoid.Health > 0 and model:GetAttribute("IsRagdolled") == false then
                ragdollService.SetRagdoll(model, true)
                task.delay(2.2, function()
                    if model.Parent and humanoid.Health > 0 then
                        ragdollService.SetRagdoll(model, false)
                    end
                end)
            end
        end)
    end
end

local function damageCrate(part, amount)
    if not part or not part:IsA("BasePart") or part:GetAttribute("Destructible") ~= true then
        return false
    end
    local health = math.max(0, (part:GetAttribute("Durability") or 100) - amount)
    part:SetAttribute("Durability", health)
    if health <= 0 then
        createEffect(part.Position, Color3.fromRGB(175, 125, 80), 2)
        part:Destroy()
    end
    return true
end

local function fireWeapon(player, tool, aimDirection)
    if typeof(tool) ~= "Instance" or not tool:IsA("Tool") or tool:GetAttribute("RUWeapon") ~= true then
        return
    end
    if typeof(aimDirection) ~= "Vector3" then
        return
    end
    local magnitude = aimDirection.Magnitude
    if magnitude < 0.9 or magnitude > 1.1 then
        return
    end

    local character = player.Character
    if not character or tool.Parent ~= character then
        return
    end
    local humanoid = character:FindFirstChildOfClass("Humanoid")
    local head = character:FindFirstChild("Head")
    if not humanoid or humanoid.Health <= 0 or not head then
        return
    end

    local definition = findDefinition(tool:GetAttribute("WeaponName"))
    if not definition then
        return
    end

    lastShot[player] = lastShot[player] or {}
    local now = os.clock()
    local previous = lastShot[player][definition.name] or 0
    if now - previous < definition.cooldown then
        return
    end
    lastShot[player][definition.name] = now

    local direction = aimDirection.Unit
    local origin = head.Position + direction * 1.5
    local rayDirection = direction * definition.range
    local params = RaycastParams.new()
    params.FilterType = Enum.RaycastFilterType.Exclude
    params.FilterDescendantsInstances = { character }
    params.IgnoreWater = true
    local hit = Workspace:Raycast(origin, rayDirection, params)
    local finish = hit and hit.Position or (origin + rayDirection)
    createTracer(origin, finish, definition.color)

    if not hit then
        return
    end

    createEffect(finish, Color3.fromRGB(175, 65, 255), definition.radius > 0 and 2.5 or 1.1)
    damageCrate(hit.Instance, definition.damage)
    local targetModel, targetHumanoid = findHumanoid(hit.Instance)
    if definition.radius > 0 then
        local overlap = OverlapParams.new()
        overlap.FilterType = Enum.RaycastFilterType.Exclude
        overlap.FilterDescendantsInstances = { character }
        local parts = Workspace:GetPartBoundsInRadius(finish, definition.radius, overlap)
        local seen = {}
        for _, part in ipairs(parts) do
            local model, target = findHumanoid(part)
            if model and target and not seen[model] then
                seen[model] = true
                local distance = (model:GetPivot().Position - finish).Magnitude
                local falloff = math.clamp(1 - distance / definition.radius, 0.25, 1)
                damageModel(player, model, target, definition.damage * falloff)
            end
            damageCrate(part, definition.damage * 0.5)
        end
    elseif targetModel and targetHumanoid then
        damageModel(player, targetModel, targetHumanoid, definition.damage)
    end
end

local function grantTool(player, definition)
    local backpack = player:FindFirstChildOfClass("Backpack")
    if not backpack then
        return
    end
    local character = player.Character
    if backpack:FindFirstChild(definition.name) or (character and character:FindFirstChild(definition.name)) then
        return
    end

    local tool = Instance.new("Tool")
    tool.Name = definition.name
    tool.ToolTip = definition.unlock > 0 and ("Desbloqueada com " .. definition.unlock .. " eliminações") or "Arma inicial"
    tool.RequiresHandle = true
    tool.CanBeDropped = false
    tool:SetAttribute("RUWeapon", true)
    tool:SetAttribute("WeaponName", definition.name)

    local handle = Instance.new("Part")
    handle.Name = "Handle"
    handle.Size = Vector3.new(0.45, 0.45, 1.8)
    handle.Color = definition.color
    handle.Material = Enum.Material.Neon
    handle.CanCollide = false
    handle.Massless = true
    handle.Parent = tool
    tool.Parent = backpack
end

local function grantLoadout(player)
    grantTool(player, definitions[1])
    local kills = progression.GetKills(player)
    if kills >= 45 then
        for index = 2, #definitions do
            grantTool(player, definitions[index])
        end
        player:SetAttribute("RU_SpecialWeaponsUnlocked", true)
    end
end

local function hookNPC(model)
    if model:GetAttribute("RU_RewardHooked") then
        return
    end
    local humanoid = model:FindFirstChildOfClass("Humanoid")
    if not humanoid then
        return
    end
    model:SetAttribute("RU_RewardHooked", true)
    humanoid.Died:Connect(function()
        if model:GetAttribute("RU_Rewarded") then
            return
        end
        model:SetAttribute("RU_Rewarded", true)
        local tag = humanoid:FindFirstChild("creator")
        local player = tag and tag.Value
        if not player or not player:IsA("Player") or player.Parent ~= Players then
            local userId = humanoid:GetAttribute("RU_LastAttackerUserId")
            local lastHitAt = humanoid:GetAttribute("RU_LastHitAt")
            if typeof(userId) == "number" and typeof(lastHitAt) == "number"
                and os.clock() - lastHitAt <= 15 then
                player = Players:GetPlayerByUserId(userId)
            end
        end
        if player and player:IsA("Player") and player.Parent == Players then
            local kills = progression.AddKill(player)
            if kills >= 45 then
                for index = 2, #definitions do
                    grantTool(player, definitions[index])
                end
                player:SetAttribute("RU_SpecialWeaponsUnlocked", true)
            end
        end
    end)
end

function WeaponService.Start(ragdoll, progressionService)
    if started then
        return
    end
    started = true
    ragdollService = ragdoll
    progression = progressionService

    local remotes = ReplicatedStorage:FindFirstChild("Remotes") or Instance.new("Folder")
    remotes.Name = "Remotes"
    remotes.Parent = ReplicatedStorage

    local toggle = remotes:FindFirstChild("RagdollToggle") or Instance.new("RemoteEvent")
    toggle.Name = "RagdollToggle"
    toggle.Parent = remotes
    local toggleCooldown = {}
    toggle.OnServerEvent:Connect(function(player)
        local now = os.clock()
        if toggleCooldown[player] and now - toggleCooldown[player] < 0.8 then
            return
        end
        toggleCooldown[player] = now
        local character = player.Character
        local humanoid = character and character:FindFirstChildOfClass("Humanoid")
        if not character or not humanoid or humanoid.Health <= 0 then
            return
        end
        ragdollService.SetRagdoll(character, character:GetAttribute("IsRagdolled") ~= true)
    end)

    weaponFireRemote = remotes:FindFirstChild("WeaponFire") or Instance.new("RemoteEvent")
    weaponFireRemote.Name = "WeaponFire"
    weaponFireRemote.Parent = remotes
    weaponFireRemote.OnServerEvent:Connect(fireWeapon)

    local previousTemplates = ServerStorage:FindFirstChild("RagdollWeaponTemplates")
    if previousTemplates then
        previousTemplates:Destroy()
    end
    templates = Instance.new("Folder")
    templates.Name = "RagdollWeaponTemplates"
    templates.Parent = ServerStorage
    for _, definition in ipairs(definitions) do
        local marker = Instance.new("StringValue")
        marker.Name = definition.name
        marker.Value = string.format("damage=%d;range=%d;cooldown=%.2f;unlock=%d", definition.damage, definition.range, definition.cooldown, definition.unlock)
        marker.Parent = templates
    end

    local npcFolder = Workspace:WaitForChild("RagdollNPCs")
    for _, npc in ipairs(npcFolder:GetChildren()) do
        hookNPC(npc)
    end
    npcFolder.ChildAdded:Connect(function(npc)
        task.defer(hookNPC, npc)
    end)

    Players.PlayerAdded:Connect(function(player)
        player.CharacterAdded:Connect(function(character)
            task.wait(0.5)
            if character.Parent then
                ragdollService.Prepare(character)
                grantLoadout(player)
            end
        end)
        player:GetAttributeChangedSignal("RU_DataLoaded"):Connect(function()
            if player:GetAttribute("RU_DataLoaded") == true then
                grantLoadout(player)
            end
        end)
        task.defer(grantLoadout, player)
    end)
    Players.PlayerRemoving:Connect(function(player)
        lastShot[player] = nil
        toggleCooldown[player] = nil
    end)
    for _, player in ipairs(Players:GetPlayers()) do
        if player.Character then
            task.defer(function()
                ragdollService.Prepare(player.Character)
                grantLoadout(player)
            end)
        end
        player.CharacterAdded:Connect(function(character)
            task.wait(0.5)
            if character.Parent then
                ragdollService.Prepare(character)
                grantLoadout(player)
            end
        end)
        player:GetAttributeChangedSignal("RU_DataLoaded"):Connect(function()
            if player:GetAttribute("RU_DataLoaded") == true then
                grantLoadout(player)
            end
        end)
    end
end

function WeaponService.IsReady()
    return started and templates ~= nil and templates.Parent == ServerStorage
        and weaponFireRemote ~= nil and weaponFireRemote.Parent ~= nil
end

function WeaponService.GetUnlockableCount()
    return #definitions - 1
end

function WeaponService.GetUnlockThreshold()
    return 45
end

function WeaponService.GetDiagnostics()
    return {
        ready = WeaponService.IsReady(),
        weaponCount = #definitions,
        unlockableCount = #definitions - 1,
        unlockThreshold = 45,
        purpleImpact = true,
        stylizedHitFX = true,
        serverAuthoritative = true,
    }
end

return WeaponService
