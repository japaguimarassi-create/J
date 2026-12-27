local Players = game:GetService("Players")
local ReplicatedStorage = game:GetService("ReplicatedStorage")
local Workspace = game:GetService("Workspace")

local player = Players.LocalPlayer
local remotes = ReplicatedStorage:WaitForChild("Remotes")
local fireRemote = remotes:WaitForChild("WeaponFire")
local connectedTools = setmetatable({}, { __mode = "k" })

local function bindTool(tool)
    if not tool:IsA("Tool") then
        return
    end

    local function bindIfReady()
        if connectedTools[tool] or tool:GetAttribute("RUWeapon") ~= true then
            return
        end
        connectedTools[tool] = true
        tool.Activated:Connect(function()
            local camera = Workspace.CurrentCamera
            if camera and tool.Parent == player.Character then
                fireRemote:FireServer(tool, camera.CFrame.LookVector)
            end
        end)
    end

    bindIfReady()
    tool:GetAttributeChangedSignal("RUWeapon"):Connect(bindIfReady)
end

local backpack = player:WaitForChild("Backpack")
backpack.ChildAdded:Connect(bindTool)
for _, child in ipairs(backpack:GetChildren()) do
    bindTool(child)
end

local function bindCharacter(character)
    character.ChildAdded:Connect(bindTool)
    for _, child in ipairs(character:GetChildren()) do
        bindTool(child)
    end
end

player.CharacterAdded:Connect(bindCharacter)
if player.Character then
    bindCharacter(player.Character)
end
