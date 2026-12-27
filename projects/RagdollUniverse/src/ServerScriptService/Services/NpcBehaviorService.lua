local Players = game:GetService("Players")

local NpcBehaviorService = {}

local function findNearestPlayer(position, maxDistance)
    local nearestRoot = nil
    local nearestDistance = maxDistance

    for _, player in ipairs(Players:GetPlayers()) do
        local character = player.Character
        local root = character and character:FindFirstChild("HumanoidRootPart")
        local humanoid = character and character:FindFirstChildOfClass("Humanoid")

        if root and humanoid and humanoid.Health > 0 then
            local distance = (root.Position - position).Magnitude
            if distance < nearestDistance then
                nearestDistance = distance
                nearestRoot = root
            end
        end
    end

    return nearestRoot, nearestDistance
end

function NpcBehaviorService.Start(npcFolder, config)
    task.spawn(function()
        while npcFolder.Parent do
            for _, npc in ipairs(npcFolder:GetChildren()) do
                local humanoid = npc:FindFirstChildOfClass("Humanoid")
                local root = npc:FindFirstChild("HumanoidRootPart")

                if humanoid and root and humanoid.Health > 0 then
                    if npc:GetAttribute("IsRagdolled") == true then
                        npc:SetAttribute("NpcState", "Ragdolled")
                    else
                        local targetRoot, distance = findNearestPlayer(root.Position, config.NPC_NOTICE_DISTANCE)

                        if targetRoot then
                            if distance > config.NPC_KEEP_DISTANCE then
                                local direction = (targetRoot.Position - root.Position).Unit
                                local destination = targetRoot.Position - direction * config.NPC_KEEP_DISTANCE
                                humanoid:MoveTo(destination)
                                npc:SetAttribute("NpcState", "Approaching")
                            else
                                humanoid:MoveTo(root.Position)
                                npc:SetAttribute("NpcState", "Observing")
                            end
                        else
                            humanoid:MoveTo(root.Position)
                            npc:SetAttribute("NpcState", "Idle")
                        end
                    end
                end
            end

            task.wait(config.AI_UPDATE_INTERVAL)
        end
    end)
end

return NpcBehaviorService
