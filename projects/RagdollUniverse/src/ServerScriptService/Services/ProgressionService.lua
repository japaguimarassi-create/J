local DataStoreService = game:GetService("DataStoreService")
local Players = game:GetService("Players")

local ProgressionService = {}
local STORE = DataStoreService:GetDataStore("RagdollUniverse_PlayerData_v1")
local sessions = {}
local started = false

local function retry(callback)
    local lastError
    for attempt = 1, 3 do
        local ok, result = pcall(callback)
        if ok then
            return true, result
        end
        lastError = result
        task.wait(attempt * 1.5)
    end
    return false, lastError
end

local function setKills(player, amount)
    amount = math.max(0, math.floor(tonumber(amount) or 0))
    player:SetAttribute("RU_Kills", amount)
    local stats = player:FindFirstChild("leaderstats")
    local kills = stats and stats:FindFirstChild("Kills")
    if kills then
        kills.Value = amount
    end
end

local function ensureStats(player)
    local stats = player:FindFirstChild("leaderstats")
    if not stats then
        stats = Instance.new("Folder")
        stats.Name = "leaderstats"
        stats.Parent = player
    end
    local kills = stats:FindFirstChild("Kills")
    if not kills then
        kills = Instance.new("IntValue")
        kills.Name = "Kills"
        kills.Parent = stats
    end
    return kills
end

local function loadPlayer(player)
    if sessions[player] then
        return
    end
    sessions[player] = { loaded = false, dirty = false, kills = 0 }
    ensureStats(player)
    player:SetAttribute("RU_DataLoaded", false)

    local ok, data = retry(function()
        return STORE:GetAsync(tostring(player.UserId))
    end)
    if not player.Parent then
        sessions[player] = nil
        return
    end
    local session = sessions[player]
    if not session then
        return
    end

    if ok then
        local storedKills = type(data) == "table" and math.max(0, math.floor(tonumber(data.kills) or 0)) or 0
        session.kills = math.max(storedKills, session.kills)
        session.loaded = true
        session.dirty = session.kills > storedKills
        setKills(player, session.kills)
        player:SetAttribute("RU_DataLoaded", true)
    else
        warn("[RU DATA] Load failed for " .. player.UserId .. ": " .. tostring(data))
        player:SetAttribute("RU_DataLoadFailed", true)
        setKills(player, session.kills)
    end
end

function ProgressionService.SavePlayer(player)
    local session = sessions[player]
    if not session or not session.loaded or not session.dirty then
        return true
    end
    local amount = session.kills
    local ok, result = retry(function()
        return STORE:UpdateAsync(tostring(player.UserId), function(previous)
            local data = type(previous) == "table" and previous or {}
            data.kills = math.max(0, math.floor(tonumber(data.kills) or 0), amount)
            data.updatedAt = os.time()
            return data
        end)
    end)
    if not ok then
        warn("[RU DATA] Save failed for " .. player.UserId .. ": " .. tostring(result))
        return false
    end
    session.dirty = session.kills ~= amount
    return true
end

function ProgressionService.Start()
    if started then
        return
    end
    started = true
    Players.PlayerAdded:Connect(loadPlayer)
    Players.PlayerRemoving:Connect(function(player)
        ProgressionService.SavePlayer(player)
        sessions[player] = nil
    end)
    for _, player in ipairs(Players:GetPlayers()) do
        task.spawn(loadPlayer, player)
    end
    task.spawn(function()
        while started do
            task.wait(90)
            for player in pairs(sessions) do
                ProgressionService.SavePlayer(player)
            end
        end
    end)
    game:BindToClose(function()
        local pending = 0
        for player in pairs(sessions) do
            pending += 1
            task.spawn(function()
                ProgressionService.SavePlayer(player)
                pending -= 1
            end)
        end
        local deadline = os.clock() + 20
        while pending > 0 and os.clock() < deadline do
            task.wait(0.1)
        end
    end)
end

function ProgressionService.AddKill(player)
    local session = sessions[player]
    if not session then
        return 0
    end
    session.kills += 1
    session.dirty = session.loaded
    setKills(player, session.kills)
    return session.kills
end

function ProgressionService.GetKills(player)
    local session = sessions[player]
    return session and session.kills or 0
end

function ProgressionService.IsReady()
    return started
end

function ProgressionService.GetUnlockThreshold()
    return 45
end

return ProgressionService
