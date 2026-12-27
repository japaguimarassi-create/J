local Players = game:GetService("Players")
local ReplicatedStorage = game:GetService("ReplicatedStorage")
local UserInputService = game:GetService("UserInputService")

local player = Players.LocalPlayer
local playerGui = player:WaitForChild("PlayerGui")

local screen = Instance.new("ScreenGui")
screen.Name = "RagdollUniverseHUD"
screen.ResetOnSpawn = false
screen.DisplayOrder = 10
screen.IgnoreGuiInset = false
screen.Parent = playerGui

local function corner(instance, radius)
    local item = Instance.new("UICorner")
    item.CornerRadius = UDim.new(0, radius)
    item.Parent = instance
end

local function label(parent, name, position, size, value, fontSize, bold)
    local item = Instance.new("TextLabel")
    item.Name = name
    item.Position = position
    item.Size = size
    item.BackgroundTransparency = 1
    item.Font = bold and Enum.Font.GothamBold or Enum.Font.Gotham
    item.Text = value
    item.TextColor3 = Color3.fromRGB(238, 243, 252)
    item.TextSize = fontSize
    item.TextWrapped = true
    item.TextXAlignment = Enum.TextXAlignment.Left
    item.Parent = parent
    return item
end

local header = Instance.new("Frame")
header.Name = "PlayerHUD"
header.Position = UDim2.fromOffset(12, 12)
header.Size = UDim2.fromOffset(224, 82)
header.BackgroundColor3 = Color3.fromRGB(18, 23, 34)
header.BackgroundTransparency = 0.06
header.BorderSizePixel = 0
header.Parent = screen
corner(header, 12)

local outline = Instance.new("UIStroke")
outline.Color = Color3.fromRGB(117, 89, 204)
outline.Transparency = 0.25
outline.Parent = header

label(header, "Title", UDim2.fromOffset(12, 7), UDim2.new(1, -24, 0, 25), "RAGDOLL UNIVERSE", 16, true)
local killsLabel = label(header, "Kills", UDim2.fromOffset(12, 35), UDim2.new(1, -24, 0, 20), "ELIMINAÇÕES: 0 / 45", 12, true)
local weaponLabel = label(header, "Loadout", UDim2.fromOffset(12, 57), UDim2.new(1, -24, 0, 17), "PULSE BLASTER", 10, false)

local reticle = Instance.new("Frame")
reticle.Name = "AimReticle"
reticle.AnchorPoint = Vector2.new(0.5, 0.5)
reticle.Position = UDim2.fromScale(0.5, 0.5)
reticle.Size = UDim2.fromOffset(18, 18)
reticle.BackgroundTransparency = 1
reticle.Parent = screen
local reticleStroke = Instance.new("UIStroke")
reticleStroke.Color = Color3.fromRGB(205, 180, 255)
reticleStroke.Thickness = 1.5
reticleStroke.Transparency = 0.12
reticleStroke.Parent = reticle
corner(reticle, 9)
local reticleDot = Instance.new("Frame")
reticleDot.Name = "CenterDot"
reticleDot.AnchorPoint = Vector2.new(0.5, 0.5)
reticleDot.Position = UDim2.fromScale(0.5, 0.5)
reticleDot.Size = UDim2.fromOffset(3, 3)
reticleDot.BackgroundColor3 = Color3.fromRGB(255, 255, 255)
reticleDot.BorderSizePixel = 0
reticleDot.Parent = reticle
corner(reticleDot, 2)

local ragdollButton = Instance.new("TextButton")
ragdollButton.Name = "RagdollButton"
ragdollButton.AnchorPoint = Vector2.new(0.5, 1)
ragdollButton.Position = UDim2.new(0.5, 0, 1, -18)
ragdollButton.Size = UDim2.fromOffset(190, 48)
ragdollButton.BackgroundColor3 = Color3.fromRGB(101, 67, 171)
ragdollButton.TextColor3 = Color3.new(1, 1, 1)
ragdollButton.Font = Enum.Font.GothamBold
ragdollButton.TextSize = 14
ragdollButton.Text = "ATIVAR RAGDOLL  [R]"
ragdollButton.AutoButtonColor = true
ragdollButton.Parent = screen
corner(ragdollButton, 12)

local reportButton = Instance.new("TextButton")
reportButton.Name = "ReportButton"
reportButton.AnchorPoint = Vector2.new(1, 0)
reportButton.Position = UDim2.new(1, -12, 0, 12)
reportButton.Size = UDim2.fromOffset(112, 38)
reportButton.BackgroundColor3 = Color3.fromRGB(37, 43, 59)
reportButton.TextColor3 = Color3.fromRGB(235, 240, 250)
reportButton.Font = Enum.Font.GothamBold
reportButton.TextSize = 11
reportButton.Text = "RELATÓRIO QA"
reportButton.Parent = screen
corner(reportButton, 9)

local reportPanel = Instance.new("Frame")
reportPanel.Name = "TestReportPanel"
reportPanel.AnchorPoint = Vector2.new(1, 0)
reportPanel.Position = UDim2.new(1, -12, 0, 58)
reportPanel.Size = UDim2.new(0, 290, 0, 260)
reportPanel.BackgroundColor3 = Color3.fromRGB(15, 20, 29)
reportPanel.BorderSizePixel = 0
reportPanel.Visible = false
reportPanel.Parent = screen
corner(reportPanel, 10)

label(reportPanel, "ReportTitle", UDim2.fromOffset(10, 8), UDim2.new(1, -20, 0, 22), "RELATÓRIO DO AGENTE", 12, true)
local reportBox = Instance.new("TextBox")
reportBox.Name = "ReportContents"
reportBox.Position = UDim2.fromOffset(9, 34)
reportBox.Size = UDim2.new(1, -18, 1, -43)
reportBox.BackgroundColor3 = Color3.fromRGB(25, 32, 43)
reportBox.TextColor3 = Color3.fromRGB(215, 225, 238)
reportBox.Font = Enum.Font.Code
reportBox.TextSize = 10
reportBox.TextXAlignment = Enum.TextXAlignment.Left
reportBox.TextYAlignment = Enum.TextYAlignment.Top
reportBox.TextWrapped = true
reportBox.MultiLine = true
reportBox.ClearTextOnFocus = false
reportBox.TextEditable = false
reportBox.Text = "Aguardando testes..."
reportBox.Parent = reportPanel
corner(reportBox, 6)

local testStatus = Instance.new("TextLabel")
testStatus.Name = "TestStatus"
testStatus.AnchorPoint = Vector2.new(0.5, 1)
testStatus.Position = UDim2.new(0.5, 0, 1, -72)
testStatus.Size = UDim2.new(1, -24, 0, 28)
testStatus.BackgroundTransparency = 1
testStatus.Font = Enum.Font.GothamBold
testStatus.TextColor3 = Color3.fromRGB(242, 202, 116)
testStatus.TextSize = 12
testStatus.Text = "AMBIENTE DE TESTE"
testStatus.Parent = screen

local remotes = ReplicatedStorage:WaitForChild("Remotes", 45)
local reportEvent = remotes and remotes:WaitForChild("TestReport", 45)
local reportFetch = remotes and remotes:WaitForChild("GetTestReport", 45)
local ragdollRemote = remotes and remotes:WaitForChild("RagdollToggle", 45)

local function toggleRagdoll()
    if ragdollRemote then
        ragdollRemote:FireServer()
    end
end

ragdollButton.Activated:Connect(toggleRagdoll)
reportButton.Activated:Connect(function()
    reportPanel.Visible = not reportPanel.Visible
end)

UserInputService.InputBegan:Connect(function(input, processed)
    if processed then
        return
    end
    if input.KeyCode == Enum.KeyCode.R or input.KeyCode == Enum.KeyCode.ButtonY then
        toggleRagdoll()
    end
end)

local function refreshStats()
    local kills = player:GetAttribute("RU_Kills") or 0
    killsLabel.Text = string.format("ELIMINAÇÕES: %d / 45", kills)
    weaponLabel.Text = kills >= 45 and "ARSENAL ESPECIAL DESBLOQUEADO" or "PULSE BLASTER"
end
player:GetAttributeChangedSignal("RU_Kills"):Connect(refreshStats)
refreshStats()

local function renderReport(summary, rows)
    local lines = {summary or "Relatório disponível", ""}
    for _, row in ipairs(rows or {}) do
        table.insert(lines, string.format("[%s] %s — %s", row.status, row.name, row.detail))
    end
    reportBox.Text = table.concat(lines, "\n")
    reportPanel.Visible = true
end

if reportEvent then
    reportEvent.OnClientEvent:Connect(function(kind, payload)
        if kind == "RESULT" then
            testStatus.Text = "QA: " .. payload.name
        elseif kind == "COMPLETE" then
            testStatus.Text = "CONCLUÍDO O TESTE"
            testStatus.TextColor3 = Color3.fromRGB(125, 235, 165)
            renderReport(payload.summary, payload.results)
        end
    end)
end

if reportFetch then
    task.spawn(function()
        task.wait(3)
        local ok, summary, rows = pcall(function()
            return reportFetch:InvokeServer()
        end)
        if ok and summary and summary ~= "TEST_NOT_STARTED" then
            testStatus.Text = "CONCLUÍDO O TESTE"
            testStatus.TextColor3 = Color3.fromRGB(125, 235, 165)
            renderReport(summary, rows)
        end
    end)
end
