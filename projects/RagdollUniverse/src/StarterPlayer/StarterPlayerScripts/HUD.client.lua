local Players = game:GetService("Players")
local ReplicatedStorage = game:GetService("ReplicatedStorage")

local player = Players.LocalPlayer
local playerGui = player:WaitForChild("PlayerGui")

local screen = Instance.new("ScreenGui")
screen.Name = "RagdollUniverseHUD"
screen.ResetOnSpawn = false
screen.DisplayOrder = 10
screen.Parent = playerGui

local function makeLabel(parent, name, position, size, text, fontSize, font)
    local label = Instance.new("TextLabel")
    label.Name = name
    label.BackgroundTransparency = 1
    label.Position = position
    label.Size = size
    label.Font = font or Enum.Font.Gotham
    label.Text = text
    label.TextColor3 = Color3.fromRGB(235, 242, 250)
    label.TextSize = fontSize
    label.TextXAlignment = Enum.TextXAlignment.Left
    label.TextWrapped = true
    label.Parent = parent
    return label
end

local panel = Instance.new("Frame")
panel.Name = "Header"
panel.Position = UDim2.fromOffset(14, 14)
panel.Size = UDim2.fromOffset(300, 72)
panel.BackgroundColor3 = Color3.fromRGB(20, 25, 34)
panel.BackgroundTransparency = 0.08
panel.BorderSizePixel = 0
panel.Parent = screen
Instance.new("UICorner", panel).CornerRadius = UDim.new(0, 10)
local stroke = Instance.new("UIStroke")
stroke.Color = Color3.fromRGB(75, 145, 205)
stroke.Transparency = 0.25
stroke.Parent = panel
makeLabel(panel, "Title", UDim2.fromOffset(12, 7), UDim2.new(1, -24, 0, 26), "RAGDOLL UNIVERSE", 18, Enum.Font.GothamBold)
makeLabel(panel, "Subtitle", UDim2.fromOffset(12, 36), UDim2.new(1, -24, 0, 24), "ALPHA 0.2 | AGENTE DE TESTES ATIVO", 11)

local status = Instance.new("TextLabel")
status.Name = "TestStatus"
status.AnchorPoint = Vector2.new(0.5, 1)
status.Position = UDim2.new(0.5, 0, 1, -16)
status.Size = UDim2.new(1, -28, 0, 42)
status.BackgroundColor3 = Color3.fromRGB(20, 25, 34)
status.BackgroundTransparency = 0.08
status.BorderSizePixel = 0
status.Font = Enum.Font.GothamBold
status.Text = "AGENTE DE TESTES: EXECUTANDO..."
status.TextColor3 = Color3.fromRGB(245, 210, 120)
status.TextSize = 14
status.TextWrapped = true
status.Parent = screen
Instance.new("UICorner", status).CornerRadius = UDim.new(0, 9)

local reportPanel = Instance.new("Frame")
reportPanel.Name = "TestReportPanel"
reportPanel.AnchorPoint = Vector2.new(1, 0)
reportPanel.Position = UDim2.new(1, -14, 0, 96)
reportPanel.Size = UDim2.new(0, 310, 0, 260)
reportPanel.BackgroundColor3 = Color3.fromRGB(15, 20, 28)
reportPanel.BackgroundTransparency = 0.04
reportPanel.BorderSizePixel = 0
reportPanel.Visible = false
reportPanel.Parent = screen
Instance.new("UICorner", reportPanel).CornerRadius = UDim.new(0, 10)
makeLabel(reportPanel, "ReportTitle", UDim2.fromOffset(12, 8), UDim2.new(1, -24, 0, 24), "RELATÓRIO DO AGENTE", 13, Enum.Font.GothamBold)

local reportBox = Instance.new("TextBox")
reportBox.Name = "ReportContents"
reportBox.Position = UDim2.fromOffset(10, 38)
reportBox.Size = UDim2.new(1, -20, 1, -48)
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
reportBox.Text = "Aguardando resultados..."
reportBox.Parent = reportPanel
Instance.new("UICorner", reportBox).CornerRadius = UDim.new(0, 6)

local remotes = ReplicatedStorage:WaitForChild("Remotes", 45)
local event = remotes and remotes:WaitForChild("TestReport", 45)
local fetch = remotes and remotes:WaitForChild("GetTestReport", 45)

local function renderReport(summary, rows)
    local lines = {summary, ""}
    for _, row in ipairs(rows or {}) do
        table.insert(lines, string.format("[%s] %s — %s", row.status, row.name, row.detail))
    end
    reportBox.Text = table.concat(lines, "\n")
    reportPanel.Visible = true
end

if event then
    event.OnClientEvent:Connect(function(kind, payload)
        if kind == "RESULT" then
            status.Text = "TESTANDO: " .. payload.name
        elseif kind == "COMPLETE" then
            status.Text = "CONCLUÍDO O TESTE"
            status.TextColor3 = Color3.fromRGB(135, 235, 165)
            renderReport(payload.summary, payload.results)
        end
    end)
end

if fetch then
    task.spawn(function()
        task.wait(3)
        local ok, summary, rows = pcall(function()
            return fetch:InvokeServer()
        end)
        if ok and summary and summary ~= "TEST_NOT_STARTED" then
            status.Text = summary
            renderReport(summary, rows)
        end
    end)
end
