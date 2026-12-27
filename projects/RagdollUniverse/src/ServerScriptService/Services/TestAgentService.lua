local DataStoreService = game:GetService("DataStoreService")
local HttpService = game:GetService("HttpService")
local Players = game:GetService("Players")
local RunService = game:GetService("RunService")
local RunService = game:GetService("RunService")
local ReplicatedStorage = game:GetService("ReplicatedStorage")
local ServerStorage = game:GetService("ServerStorage")
local Workspace = game:GetService("Workspace")

local TestAgentService = {}
local REPORT_STORE = DataStoreService:GetDataStore("RagdollUniverse_TestReports_v1")
local results = {}
local reportText = "TEST_NOT_STARTED"
local reportRemote
local reportFunction

local function addResult(name, status, detail)
    local row = {
        name = name,
        status = status,
        detail = tostring(detail or ""),
        timestamp = DateTime.now():ToIsoDate(),
    }
    table.insert(results, row)
    local line = string.format("[RU TEST] %-5s | %s | %s", status, name, row.detail)
    if status == "FAIL" then
        warn(line)
    else
        print(line)
    end
    if reportRemote then
        reportRemote:FireAllClients("RESULT", row)
    end
    return row
end

local function runCheck(name, callback)
    local ok, passed, detail = pcall(callback)
    if not ok then
        addResult(name, "FAIL", passed)
        return false
    end
    addResult(name, passed and "PASS" or "FAIL", detail)
    return passed == true
end

local function createTestAgent(folder)
    local description = Instance.new("HumanoidDescription")
    local tint = Color3.fromRGB(112, 190, 220)
    description.HeadColor = tint
    description.LeftArmColor = tint
    description.RightArmColor = tint
    description.LeftLegColor = tint
    description.RightLegColor = tint
    description.TorsoColor = tint
    local ok, model = pcall(function()
        return Players:CreateHumanoidModelFromDescriptionAsync(description, Enum.HumanoidRigType.R15)
    end)
    description:Destroy()
    if not ok then
        return nil, tostring(model)
    end

    model.Name = "RU_AUTOMATED_TEST_AGENT"
    model:SetAttribute("IsTestAgent", true)
    model.Parent = folder
    model:PivotTo(CFrame.new(-50, 4, -45))
    local humanoid = model:FindFirstChildOfClass("Humanoid")
    if humanoid then
        humanoid.DisplayName = "TEST AGENT"
        humanoid.WalkSpeed = 12
        humanoid.BreakJointsOnDeath = false
    end

    local scanner = Instance.new("Tool")
    scanner.Name = "Diagnostic Scanner"
    scanner.RequiresHandle = true
    scanner.CanBeDropped = false
    local handle = Instance.new("Part")
    handle.Name = "Handle"
    handle.Size = Vector3.new(0.35, 1.1, 0.35)
    handle.Color = Color3.fromRGB(55, 210, 225)
    handle.Material = Enum.Material.Neon
    handle.CanCollide = false
    handle.Massless = true
    handle.Parent = scanner
    scanner.Parent = model
    return model
end

local function buildReportPayload()
    return {
        game = "Ragdoll Universe",
        version = "0.4.0-alpha",
        placeId = game.PlaceId,
        jobId = game.JobId,
        createdAt = DateTime.now():ToIsoDate(),
        summary = reportText,
        results = results,
    }
end

local function writeServerReport(encoded, payload)
    local projectFolder = ServerStorage:FindFirstChild("RagdollUniverse")
    if not projectFolder then
        projectFolder = Instance.new("Folder")
        projectFolder.Name = "RagdollUniverse"
        projectFolder.Parent = ServerStorage
    end

    local reportsFolder = projectFolder:FindFirstChild("Reports")
    if not reportsFolder then
        reportsFolder = Instance.new("Folder")
        reportsFolder.Name = "Reports"
        reportsFolder.Parent = projectFolder
    end

    local latest = reportsFolder:FindFirstChild("latest.json")
    if not latest then
        latest = Instance.new("StringValue")
        latest.Name = "latest.json"
        latest.Parent = reportsFolder
    end
    latest.Value = encoded

    local summary = reportsFolder:FindFirstChild("Summary")
    if not summary then
        summary = Instance.new("StringValue")
        summary.Name = "Summary"
        summary.Parent = reportsFolder
    end
    summary.Value = payload.summary

    local resultsFolder = reportsFolder:FindFirstChild("Results")
    if not resultsFolder then
        resultsFolder = Instance.new("Folder")
        resultsFolder.Name = "Results"
        resultsFolder.Parent = reportsFolder
    end

    for _, child in ipairs(resultsFolder:GetChildren()) do
        child:Destroy()
    end
    for index, row in ipairs(payload.results) do
        local entry = Instance.new("StringValue")
        entry.Name = string.format("%03d_%s", index, string.gsub(row.name, "[^%w_%-]", "_"))
        entry.Value = HttpService:JSONEncode(row)
        entry.Parent = resultsFolder
    end

    local legacyReport = ServerStorage:FindFirstChild("RagdollUniverseTestReport")
    if not legacyReport then
        legacyReport = Instance.new("StringValue")
        legacyReport.Name = "RagdollUniverseTestReport"
        legacyReport.Parent = ServerStorage
    end
    legacyReport.Value = encoded
end

local function persistReport()
    local payload = buildReportPayload()
    local encoded = HttpService:JSONEncode(payload)
    local folderOk, folderError = pcall(writeServerReport, encoded, payload)
    if not folderOk then
        warn("[RU TEST] Server report folder write failed: " .. tostring(folderError))
        return false, false, tostring(folderError)
    end

    local dataStoreOk, dataStoreError = pcall(function()
        REPORT_STORE:SetAsync("latest", encoded)
    end)
    if not dataStoreOk then
        warn("[RU TEST] DataStore persistence failed. Enable Studio Access to API Services and publish a test place: " .. tostring(dataStoreError))
        return true, false, "Pasta do servidor salva; DataStore indisponível: " .. tostring(dataStoreError)
    end
    return true, true, "Pasta do servidor e DataStore salvos."
end

function TestAgentService.Start(ragdollService, npcFolder, weaponService, progressionService, dragService)
    local remotes = ReplicatedStorage:FindFirstChild("Remotes") or Instance.new("Folder")
    remotes.Name = "Remotes"
    remotes.Parent = ReplicatedStorage

    reportRemote = remotes:FindFirstChild("TestReport") or Instance.new("RemoteEvent")
    reportRemote.Name = "TestReport"
    reportRemote.Parent = remotes

    reportFunction = remotes:FindFirstChild("GetTestReport") or Instance.new("RemoteFunction")
    reportFunction.Name = "GetTestReport"
    reportFunction.Parent = remotes
    reportFunction.OnServerInvoke = function(_player)
        return reportText, results
    end

    local agentFolder = Workspace:FindFirstChild("RagdollTestAgent") or Instance.new("Folder")
    agentFolder.Name = "RagdollTestAgent"
    agentFolder.Parent = Workspace

    task.spawn(function()
        local agent, agentError = createTestAgent(agentFolder)
        runCheck("TEST_AGENT_SPAWN", function()
            return agent ~= nil, agent and "NPC agente criado no servidor." or agentError
        end)
        task.wait(1)
        local agentHumanoid = agent and agent:FindFirstChildOfClass("Humanoid")
        local agentRoot = agent and agent:FindFirstChild("HumanoidRootPart")
        runCheck("AGENT_DIAGNOSTIC_TOOL", function()
            return agent ~= nil and agent:FindFirstChild("Diagnostic Scanner") ~= nil,
                "Ferramenta visual de diagnóstico do NPC."
        end)
        if agentHumanoid and agentRoot then
            local startPosition = agentRoot.Position
            agentHumanoid:MoveTo(startPosition + Vector3.new(0, 0, 9))
            task.wait(1.5)
            local moved = (agentRoot.Position - startPosition).Magnitude > 3
            runCheck("AGENT_AUTONOMOUS_MOVEMENT", function()
                return moved, "Movimento autônomo curto do agente."
            end)
            agentHumanoid:MoveTo(startPosition)
            task.wait(1)
        else
            addResult("AGENT_AUTONOMOUS_MOVEMENT", "FAIL", "Humanoid ou RootPart do agente ausente.")
        end

        local world = Workspace:FindFirstChild("RagdollWorld")
        runCheck("WORLD_FOLDER", function() return world ~= nil, "RagdollWorld presente." end)
        runCheck("ARENA_FLOOR", function() return world and world:FindFirstChild("ArenaFloor") ~= nil, "Piso da arena." end)
        runCheck("PLAYER_SPAWN", function() return world and world:FindFirstChild("MainSpawn") ~= nil, "Spawn principal." end)

        local crateCount = 0
        if world then
            for _, item in ipairs(world:GetChildren()) do
                if item:IsA("BasePart") and item:GetAttribute("Interactable") == true then
                    crateCount += 1
                end
            end
        end
        runCheck("PHYSICS_CRATES", function()
            return crateCount >= 8, "Caixas físicas encontradas: " .. crateCount .. " / 8 esperadas."
        end)

        local npcs = npcFolder and npcFolder:GetChildren() or {}
        runCheck("NPC_POPULATION", function()
            return #npcs >= 8, "NPCs encontrados: " .. #npcs .. " / 8 esperados."
        end)
        local target = npcs[1]
        local humanoid = target and target:FindFirstChildOfClass("Humanoid")
        local root = target and target:FindFirstChild("HumanoidRootPart")
        runCheck("NPC_RIG", function() return humanoid ~= nil and root ~= nil, "Humanoid e HumanoidRootPart." end)

        local prompt = root and root:FindFirstChild("RagdollInteraction")
        runCheck("MOBILE_PROMPT", function()
            return prompt ~= nil and prompt:IsA("ProximityPrompt") and prompt.ClickablePrompt == true,
                "ProximityPrompt clicável para toque."
        end)

        if target and humanoid and humanoid.Health > 0 then
            local startingHealth = humanoid.Health
            local humanoidBefore = {
                requiresNeck = humanoid.RequiresNeck,
                autoRotate = humanoid.AutoRotate,
                platformStand = humanoid.PlatformStand,
            }
            local collisionBefore = {}
            for _, part in ipairs(target:GetDescendants()) do
                if part:IsA("BasePart") then
                    collisionBefore[part] = {
                        canCollide = part.CanCollide,
                        collisionGroup = part.CollisionGroup,
                    }
                end
            end
            local entered = ragdollService.SetRagdoll(target, true)
            task.wait(0.35)
            runCheck("RAGDOLL_ENABLE", function()
                return entered and target:GetAttribute("IsRagdolled") == true,
                    "Estado IsRagdolled ativado."
            end)
            local recovered = ragdollService.SetRagdoll(target, false)
            task.wait(0.35)
            runCheck("RAGDOLL_RECOVERY", function()
                return recovered and target:GetAttribute("IsRagdolled") == false,
                    "Estado de recuperação restaurado."
            end)
            runCheck("RAGDOLL_HEALTH", function()
                return humanoid.Health == startingHealth,
                    "Vida preservada durante alternância de ragdoll."
            end)
            runCheck("RAGDOLL_HUMANOID_FLAGS", function()
                return humanoid.RequiresNeck == humanoidBefore.requiresNeck
                    and humanoid.AutoRotate == humanoidBefore.autoRotate
                    and humanoid.PlatformStand == humanoidBefore.platformStand,
                    "RequiresNeck, AutoRotate e PlatformStand restaurados."
            end)
            local collisionsRestored = true
            for part, value in pairs(collisionBefore) do
                if part.Parent and (part.CanCollide ~= value.canCollide or part.CollisionGroup ~= value.collisionGroup) then
                    collisionsRestored = false
                    break
                end
            end
            runCheck("COLLISION_RESTORE", function()
                return collisionsRestored, "Propriedades CanCollide restauradas ao estado original."
            end)
        else
            addResult("RAGDOLL_ENABLE", "FAIL", "Sem NPC vivo para teste.")
            addResult("RAGDOLL_RECOVERY", "FAIL", "Sem NPC vivo para teste.")
            addResult("RAGDOLL_HEALTH", "FAIL", "Sem NPC vivo para teste.")
            addResult("RAGDOLL_HUMANOID_FLAGS", "FAIL", "Sem NPC vivo para teste.")
            addResult("COLLISION_RESTORE", "FAIL", "Sem NPC vivo para teste.")
        end

        runCheck("NPC_AI_STATE", function()
            return target ~= nil and target:GetAttribute("NpcState") ~= nil,
                "Atributo de estado da IA disponível."
        end)
        runCheck("SERVER_CONTEXT", function()
            return RunService:IsServer(),
                "Execução no servidor confirmada; jogadores conectados: " .. #Players:GetPlayers()
        end)

        runCheck("WEAPON_SYSTEM", function()
            local diagnostics = weaponService and weaponService.GetDiagnostics()
            return diagnostics ~= nil and diagnostics.ready == true and diagnostics.weaponCount == 4,
                "Quatro armas e canal de disparo validados no servidor."
        end)
        runCheck("PURPLE_HIT_FX", function()
            local diagnostics = weaponService and weaponService.GetDiagnostics()
            return diagnostics ~= nil and diagnostics.purpleImpact == true,
                "Efeito de impacto roxo configurado."
        end)
        runCheck("ELIMINATION_COUNTER", function()
            return progressionService ~= nil and progressionService.IsReady(),
                "Serviço de progressão e contador inicializados."
        end)
        runCheck("UNLOCK_AT_45", function()
            return weaponService ~= nil
                and weaponService.GetUnlockThreshold() == 45
                and weaponService.GetUnlockableCount() == 3,
                "Três armas especiais configuradas para 45 eliminações."
        end)
        runCheck("DESTRUCTIBLE_CRATES", function()
            local destructible = 0
            if world then
                for _, item in ipairs(world:GetChildren()) do
                    if item:IsA("BasePart") and item:GetAttribute("Destructible") == true then
                        destructible += 1
                    end
                end
            end
            return destructible >= 8, "Objetos destrutíveis encontrados: " .. destructible .. " / 8 esperados."
        end)
        runCheck("PLAYER_RAGDOLL_REMOTE", function()
            local remotes = ReplicatedStorage:FindFirstChild("Remotes")
            local remote = remotes and remotes:FindFirstChild("RagdollToggle")
            return remote ~= nil and remote:IsA("RemoteEvent"),
                "Canal de ragdoll do jogador disponível."
        end)
        runCheck("STYLIZED_PURPLE_HIT_FX", function()
            local diagnostics = weaponService and weaponService.GetDiagnostics()
            return diagnostics ~= nil and diagnostics.stylizedHitFX == true,
                "Partículas geométricas roxas, sem gore gráfico."
        end)
        runCheck("DRAG_SYSTEM_WIRING", function()
            return dragService ~= nil and dragService.IsReady()
                and dragService.GetBoundNPCCount() >= 8,
                "Prompts de arrastar vinculados a pelo menos 8 NPCs."
        end)
        addResult("DRAG_INTERACTION_RUNTIME", "NOT_IMPLEMENTED", "Arrastar exige validação física com cliente Roblox real.")
        addResult("MULTIPLAYER_LOAD", "NOT_IMPLEMENTED", "Teste de carga requer clientes simultâneos reais.")

        local function updateSummary()
            local passCount, failCount, missingCount = 0, 0, 0
            for _, row in ipairs(results) do
                if row.status == "PASS" then
                    passCount += 1
                elseif row.status == "FAIL" then
                    failCount += 1
                else
                    missingCount += 1
                end
            end
            local state = failCount > 0 and "CONCLUÍDO COM FALHAS" or
                (missingCount > 0 and "CONCLUÍDO COM SISTEMAS AUSENTES" or "CONCLUÍDO")
            reportText = string.format("%s | PASS=%d | FAIL=%d | AUSENTES=%d", state, passCount, failCount, missingCount)
        end

        updateSummary()
        local serverSaved, dataStoreSaved, saveDetail = persistReport()
        local folderRow = addResult("SERVER_REPORT_FOLDER", serverSaved and "PASS" or "FAIL",
            serverSaved and "Relatório criado em ServerStorage/RagdollUniverse/Reports." or saveDetail)
        local dataStoreRow = addResult("DATASTORE_PERSISTENCE", dataStoreSaved and "PASS" or "FAIL",
            dataStoreSaved and "Relatório persistido no DataStore." or saveDetail)
        updateSummary()

        local finalPayload = buildReportPayload()
        local finalEncoded = HttpService:JSONEncode(finalPayload)
        local finalFolderOk, finalFolderError = pcall(writeServerReport, finalEncoded, finalPayload)
        if not finalFolderOk then
            folderRow.status = "FAIL"
            folderRow.detail = "Falha ao atualizar relatório final: " .. tostring(finalFolderError)
            serverSaved = false
            updateSummary()
            finalPayload = buildReportPayload()
            finalEncoded = HttpService:JSONEncode(finalPayload)
        end

        if dataStoreSaved then
            local finalSaveOk, finalSaveError = pcall(function()
                REPORT_STORE:SetAsync("latest", finalEncoded)
            end)
            if not finalSaveOk then
                dataStoreRow.status = "FAIL"
                dataStoreRow.detail = "Falha na atualização final do DataStore: " .. tostring(finalSaveError)
                dataStoreSaved = false
                updateSummary()
                finalPayload = buildReportPayload()
                finalEncoded = HttpService:JSONEncode(finalPayload)
                pcall(writeServerReport, finalEncoded, finalPayload)
            end
        end

        reportRemote:FireAllClients("COMPLETE", {
            summary = reportText,
            results = results,
            saved = serverSaved,
            dataStoreSaved = dataStoreSaved,
        })
        print("[RU TEST] " .. reportText)
        print("[RU TEST] Relatório completo armazenado em ServerStorage/RagdollUniverse/Reports/latest.json.")
        if dataStoreSaved then
            print("[RU TEST] Relatório persistido em DataStore RagdollUniverse_TestReports_v1 / latest.")
        end
    end)
end

return TestAgentService
