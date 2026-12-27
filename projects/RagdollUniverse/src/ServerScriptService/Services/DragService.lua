local Players = game:GetService("Players")
local Workspace = game:GetService("Workspace")

local DragService = {}
local draggingByPlayer = {}
local draggedByModel = {}
local boundPrompts = setmetatable({}, { __mode = "k" })
local boundCount = 0
local started = false

local function stopDrag(player)
    local state = draggingByPlayer[player]
    if not state then
        return
    end
    draggingByPlayer[player] = nil
    draggedByModel[state.model] = nil

    for _, connection in ipairs(state.connections) do
        connection:Disconnect()
    end
    for _, instance in ipairs(state.instances) do
        if instance and instance.Parent then
            instance:Destroy()
        end
    end

    if state.model and state.model.Parent then
        state.model:SetAttribute("IsBeingDragged", false)
    end
    if state.root and state.root.Parent then
        pcall(function()
            state.root:SetNetworkOwnershipAuto()
        end)
    end
end

local function startDrag(player, model)
    if not player or not model or not model.Parent then
        return false
    end
    if draggingByPlayer[player] then
        if draggingByPlayer[player].model == model then
            stopDrag(player)
            return true
        end
        stopDrag(player)
    end
    if draggedByModel[model] or model:GetAttribute("IsRagdolled") ~= true then
        return false
    end

    local character = player.Character
    local playerHumanoid = character and character:FindFirstChildOfClass("Humanoid")
    local playerRoot = character and character:FindFirstChild("HumanoidRootPart")
    local npcHumanoid = model:FindFirstChildOfClass("Humanoid")
    local npcRoot = model:FindFirstChild("HumanoidRootPart")
    if not playerHumanoid or playerHumanoid.Health <= 0
        or not playerRoot or not npcHumanoid or npcHumanoid.Health <= 0 or not npcRoot then
        return false
    end
    if (playerRoot.Position - npcRoot.Position).Magnitude > 14 then
        return false
    end

    local targetAttachment = Instance.new("Attachment")
    targetAttachment.Name = "RU_DragTarget"
    targetAttachment.CFrame = CFrame.new(0, -1.2, -2.5)
    targetAttachment.Parent = playerRoot

    local draggedAttachment = Instance.new("Attachment")
    draggedAttachment.Name = "RU_DraggedRoot"
    draggedAttachment.Parent = npcRoot

    local alignPosition = Instance.new("AlignPosition")
    alignPosition.Name = "RU_DragPosition"
    alignPosition.Attachment0 = draggedAttachment
    alignPosition.Attachment1 = targetAttachment
    alignPosition.ApplyAtCenterOfMass = true
    alignPosition.MaxForce = 80000
    alignPosition.MaxVelocity = 28
    alignPosition.Responsiveness = 16
    alignPosition.RigidityEnabled = false
    alignPosition.Parent = npcRoot

    local alignOrientation = Instance.new("AlignOrientation")
    alignOrientation.Name = "RU_DragOrientation"
    alignOrientation.Attachment0 = draggedAttachment
    alignOrientation.Attachment1 = targetAttachment
    alignOrientation.MaxTorque = 80000
    alignOrientation.Responsiveness = 10
    alignOrientation.RigidityEnabled = false
    alignOrientation.Parent = npcRoot

    pcall(function()
        npcRoot:SetNetworkOwner(nil)
    end)

    local state = {
        model = model,
        root = npcRoot,
        instances = { targetAttachment, draggedAttachment, alignPosition, alignOrientation },
        connections = {},
    }
    draggingByPlayer[player] = state
    draggedByModel[model] = player
    model:SetAttribute("IsBeingDragged", true)

    local function releaseIfInvalid()
        if model.Parent and model:GetAttribute("IsRagdolled") ~= true then
            stopDrag(player)
        end
    end
    table.insert(state.connections, model:GetAttributeChangedSignal("IsRagdolled"):Connect(releaseIfInvalid))
    table.insert(state.connections, npcHumanoid.Died:Connect(function()
        stopDrag(player)
    end))
    table.insert(state.connections, playerHumanoid.Died:Connect(function()
        stopDrag(player)
    end))
    return true
end

local function bindNPC(model, config)
    if boundPrompts[model] then
        return
    end
    local humanoid = model:FindFirstChildOfClass("Humanoid")
    local root = model:FindFirstChild("HumanoidRootPart")
    if not humanoid or not root then
        return
    end

    local prompt = Instance.new("ProximityPrompt")
    prompt.Name = "DragInteraction"
    prompt.ActionText = "Arrastar"
    prompt.ObjectText = model.Name
    prompt.KeyboardKeyCode = Enum.KeyCode.F
    prompt.GamepadKeyCode = Enum.KeyCode.ButtonB
    prompt.HoldDuration = 0.2
    prompt.MaxActivationDistance = config.INTERACTION_DISTANCE
    prompt.RequiresLineOfSight = false
    prompt.ClickablePrompt = true
    prompt.Enabled = model:GetAttribute("IsRagdolled") == true
    prompt.Parent = root

    local function updatePrompt()
        prompt.Enabled = model.Parent ~= nil
            and humanoid.Health > 0
            and model:GetAttribute("IsRagdolled") == true
        prompt.ActionText = model:GetAttribute("IsBeingDragged") and "Soltar" or "Arrastar"
    end
    model:GetAttributeChangedSignal("IsRagdolled"):Connect(updatePrompt)
    model:GetAttributeChangedSignal("IsBeingDragged"):Connect(updatePrompt)

    prompt.Triggered:Connect(function(player)
        if draggingByPlayer[player] and draggingByPlayer[player].model == model then
            stopDrag(player)
            updatePrompt()
            return
        end
        startDrag(player, model)
        updatePrompt()
    end)

    boundPrompts[model] = prompt
    boundCount += 1
end

function DragService.Start(npcFolder, config)
    if started then
        return
    end
    started = true
    for _, model in ipairs(npcFolder:GetChildren()) do
        bindNPC(model, config)
    end
    npcFolder.ChildAdded:Connect(function(model)
        task.defer(bindNPC, model, config)
    end)
    Players.PlayerRemoving:Connect(stopDrag)
    Players.PlayerAdded:Connect(function(player)
        player.CharacterAdded:Connect(function()
            stopDrag(player)
        end)
    end)
    for _, player in ipairs(Players:GetPlayers()) do
        player.CharacterAdded:Connect(function()
            stopDrag(player)
        end)
    end
    print("[RU DRAG] Drag service initialized.")
end

function DragService.IsReady()
    return started
end

function DragService.GetBoundNPCCount()
    return boundCount
end

return DragService
