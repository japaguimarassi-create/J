local Players = game:GetService("Players")
local ReplicatedStorage = game:GetService("ReplicatedStorage")

local shared = ReplicatedStorage:WaitForChild("Shared")
local config = require(shared:WaitForChild("GameConfig"))

local services = script.Parent:WaitForChild("Services")
local WorldService = require(services:WaitForChild("WorldService"))
local RagdollService = require(services:WaitForChild("RagdollService"))
local NPCService = require(services:WaitForChild("NPCService"))
local NpcBehaviorService = require(services:WaitForChild("NpcBehaviorService"))
local ProgressionService = require(services:WaitForChild("ProgressionService"))
local WeaponService = require(services:WaitForChild("WeaponService"))
local DragService = require(services:WaitForChild("DragService"))
local TestAgentService = require(services:WaitForChild("TestAgentService"))

WorldService.Build(config)
ProgressionService.Start()

local npcFolder = NPCService.Start(RagdollService, config)
NpcBehaviorService.Start(npcFolder, config)
DragService.Start(npcFolder, config)
WeaponService.Start(RagdollService, ProgressionService)

Players.PlayerAdded:Connect(function(player)
    player.CharacterAdded:Connect(function(character)
        task.wait(0.5)
        if character.Parent then
            RagdollService.Prepare(character)
        end
    end)
end)
for _, player in ipairs(Players:GetPlayers()) do
    if player.Character then
        task.defer(RagdollService.Prepare, player.Character)
    end
    player.CharacterAdded:Connect(function(character)
        task.wait(0.5)
        if character.Parent then
            RagdollService.Prepare(character)
        end
    end)
end

TestAgentService.Start(RagdollService, npcFolder, WeaponService, ProgressionService, DragService)
print(string.format("%s %s initialized", config.GameName, config.Version))
