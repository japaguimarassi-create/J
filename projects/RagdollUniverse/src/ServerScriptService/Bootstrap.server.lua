local ReplicatedStorage = game:GetService("ReplicatedStorage")

local shared = ReplicatedStorage:WaitForChild("Shared")
local config = require(shared:WaitForChild("GameConfig"))

local services = script.Parent:WaitForChild("Services")
local WorldService = require(services:WaitForChild("WorldService"))
local RagdollService = require(services:WaitForChild("RagdollService"))
local NPCService = require(services:WaitForChild("NPCService"))
local NpcBehaviorService = require(services:WaitForChild("NpcBehaviorService"))
local TestAgentService = require(services:WaitForChild("TestAgentService"))

WorldService.Build(config)

local npcFolder = NPCService.Start(RagdollService, config)
NpcBehaviorService.Start(npcFolder, config)
TestAgentService.Start(RagdollService, npcFolder)

print(string.format("%s %s initialized in TEST MODE", config.GameName, config.Version))
