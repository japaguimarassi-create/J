local Players = game:GetService("Players")
local ReplicatedStorage = game:GetService("ReplicatedStorage")
local ContextActionService = game:GetService("ContextActionService")

local player = Players.LocalPlayer
local remote = ReplicatedStorage:WaitForChild("EclipseUpgradeRemotes"):WaitForChild("CombatRequest")

local function send(action)
    remote:FireServer(action)
end

local function bind(name, action, title, ...)
    ContextActionService:BindAction(name, function(_, state)
        if state == Enum.UserInputState.Begin then send(action) end
        return Enum.ContextActionResult.Sink
    end, true, ...)
    ContextActionService:SetTitle(name, title)
end

bind("EclipseLight", "Light", "Ataque", Enum.UserInputType.MouseButton1, Enum.KeyCode.ButtonR2, Enum.KeyCode.Z)
bind("EclipseHeavy", "Heavy", "Forte", Enum.KeyCode.R, Enum.KeyCode.ButtonX, Enum.KeyCode.X)
bind("EclipseDodge", "Dodge", "Esquiva", Enum.KeyCode.Q, Enum.KeyCode.ButtonB, Enum.KeyCode.C)
bind("EclipseSkill", "Skill", "Técnica", Enum.KeyCode.E, Enum.KeyCode.ButtonY, Enum.KeyCode.V)

ContextActionService:BindAction("EclipseBlock", function(_, state)
    if state == Enum.UserInputState.Begin then
        send("BlockStart")
    elseif state == Enum.UserInputState.End or state == Enum.UserInputState.Cancel then
        send("BlockEnd")
    end
    return Enum.ContextActionResult.Sink
end, true, Enum.KeyCode.F, Enum.KeyCode.ButtonL2)
ContextActionService:SetTitle("EclipseBlock", "Defesa")

player.CharacterAdded:Connect(function()
    send("BlockEnd")
end)
