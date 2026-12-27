local Players = game:GetService("Players")
local Workspace = game:GetService("Workspace")

local NPCService = {}

local function setGreyAppearance(model)
    for _, descendant in ipairs(model:GetDescendants()) do
        if descendant:IsA("BasePart") then
            descendant.Color = Color3.fromRGB(166, 169, 174)
            descendant.Material = Enum.Material.SmoothPlastic
            descendant.CastShadow = true
        elseif descendant:IsA("Accessory")
            or descendant:IsA("Shirt")
            or descendant:IsA("Pants")
            or descendant:IsA("ShirtGraphic") then
            descendant:Destroy()
        end
    end
end

local function createNPC(index, position, ragdollService, folder, config)
    local description = Instance.new("HumanoidDescription")
    description.BodyTypeScale = 0
    description.ProportionScale = 0
    description.HeightScale = 1
    description.WidthScale = 1
    description.DepthScale = 1
    description.HeadScale = 1

    local grey = Color3.fromRGB(166, 169, 174)
    description.HeadColor = grey
    description.LeftArmColor = grey
    description.RightArmColor = grey
    description.LeftLegColor = grey
    description.RightLegColor = grey
    description.TorsoColor = grey

    local success, modelOrError = pcall(function()
        return Players:CreateHumanoidModelFromDescriptionAsync(description, Enum.HumanoidRigType.R15)
    end)
    description:Destroy()
    if not success then
        warn("Ragdoll Universe: NPC creation failed: " .. tostring(modelOrError))
        return nil
    end

    local model = modelOrError
    local npcName = string.format("Dummy %02d", index)
    model.Name = npcName
    model.Parent = folder
    model:PivotTo(CFrame.new(position))

    local humanoid = model:FindFirstChildOfClass("Humanoid")
    local root = model:FindFirstChild("HumanoidRootPart")
    if not humanoid or not root then
        model:Destroy()
        return nil
    end

    model.PrimaryPart = root
    humanoid.DisplayName = npcName
    humanoid.MaxHealth = 120
    humanoid.Health = 120
    humanoid.BreakJointsOnDeath = false
    setGreyAppearance(model)

    model:SetAttribute("NpcId", "dummy-" .. index)
    model:SetAttribute("NpcState", "Idle")
    ragdollService.Prepare(model)

    local prompt = Instance.new("ProximityPrompt")
    prompt.Name = "RagdollInteraction"
    prompt.ActionText = "Derrubar"
    prompt.ObjectText = npcName
    prompt.KeyboardKeyCode = Enum.KeyCode.E
    prompt.GamepadKeyCode = Enum.KeyCode.ButtonX
    prompt.HoldDuration = 0.25
    prompt.MaxActivationDistance = config.INTERACTION_DISTANCE
    prompt.RequiresLineOfSight = false
    prompt.ClickablePrompt = true
    prompt.Parent = root

    prompt.Triggered:Connect(function(player)
        local character = player.Character
        local playerHumanoid = character and character:FindFirstChildOfClass("Humanoid")
        local playerRoot = character and character:FindFirstChild("HumanoidRootPart")
        if not model.Parent or humanoid.Health <= 0
            or not playerHumanoid or playerHumanoid.Health <= 0 or not playerRoot then
            return
        end
        if (playerRoot.Position - root.Position).Magnitude > config.INTERACTION_DISTANCE + 2 then
            return
        end
        local nextRagdoll = model:GetAttribute("IsRagdolled") ~= true
        if ragdollService.SetRagdoll(model, nextRagdoll) then
            prompt.ActionText = nextRagdoll and "Levantar" or "Derrubar"
            model:SetAttribute("NpcState", nextRagdoll and "Ragdolled" or "Recovering")
        end
    end)

    humanoid.Died:Connect(function()
        prompt.Enabled = false
        task.delay(config.NPC_RESPAWN_TIME, function()
            if folder.Parent and folder:IsDescendantOf(Workspace) then
                if model.Parent then
                    model:Destroy()
                end
                createNPC(index, position, ragdollService, folder, config)
            end
        end)
    end)

    return model
end

function NPCService.Start(ragdollService, config)
    local previous = Workspace:FindFirstChild("RagdollNPCs")
    if previous then
        previous:Destroy()
    end

    local folder = Instance.new("Folder")
    folder.Name = "RagdollNPCs"
    folder.Parent = Workspace

    for index = 1, config.NPC_COUNT do
        local position = config.NPC_SPAWN_POSITIONS[index]
        if position then
            createNPC(index, position, ragdollService, folder, config)
        end
    end

    return folder
end

return NPCService
