local Players = game:GetService("Players")

local player = Players.LocalPlayer
local playerGui = player:WaitForChild("PlayerGui")

local screen = Instance.new("ScreenGui")
screen.Name = "RagdollUniverseHUD"
screen.ResetOnSpawn = false
screen.IgnoreGuiInset = false
screen.DisplayOrder = 10
screen.Parent = playerGui

local panel = Instance.new("Frame")
panel.Name = "Header"
panel.AnchorPoint = Vector2.new(0, 0)
panel.Position = UDim2.fromOffset(16, 16)
panel.Size = UDim2.fromOffset(310, 76)
panel.BackgroundColor3 = Color3.fromRGB(20, 25, 34)
panel.BackgroundTransparency = 0.12
panel.BorderSizePixel = 0
panel.Parent = screen

local corner = Instance.new("UICorner")
corner.CornerRadius = UDim.new(0, 10)
corner.Parent = panel

local stroke = Instance.new("UIStroke")
stroke.Color = Color3.fromRGB(75, 145, 205)
stroke.Transparency = 0.25
stroke.Thickness = 1
stroke.Parent = panel

local title = Instance.new("TextLabel")
title.Name = "Title"
title.BackgroundTransparency = 1
title.Position = UDim2.fromOffset(12, 8)
title.Size = UDim2.new(1, -24, 0, 26)
title.Font = Enum.Font.GothamBold
title.Text = "RAGDOLL UNIVERSE"
title.TextColor3 = Color3.fromRGB(235, 242, 250)
title.TextSize = 18
title.TextXAlignment = Enum.TextXAlignment.Left
title.Parent = panel

local subtitle = Instance.new("TextLabel")
subtitle.Name = "Subtitle"
subtitle.BackgroundTransparency = 1
subtitle.Position = UDim2.fromOffset(12, 37)
subtitle.Size = UDim2.new(1, -24, 0, 25)
subtitle.Font = Enum.Font.Gotham
subtitle.Text = "ALPHA 0.1  |  SANDBOX FÍSICO"
subtitle.TextColor3 = Color3.fromRGB(153, 184, 211)
subtitle.TextSize = 12
subtitle.TextXAlignment = Enum.TextXAlignment.Left
subtitle.Parent = panel

local hint = Instance.new("TextLabel")
hint.Name = "InteractionHint"
hint.AnchorPoint = Vector2.new(0.5, 1)
hint.Position = UDim2.new(0.5, 0, 1, -18)
hint.Size = UDim2.new(1, -32, 0, 34)
hint.BackgroundColor3 = Color3.fromRGB(20, 25, 34)
hint.BackgroundTransparency = 0.18
hint.BorderSizePixel = 0
hint.Font = Enum.Font.GothamMedium
hint.Text = "Aproxime-se de um boneco e use o botão de interação."
hint.TextColor3 = Color3.fromRGB(235, 242, 250)
hint.TextSize = 13
hint.TextWrapped = true
hint.Parent = screen

local hintCorner = Instance.new("UICorner")
hintCorner.CornerRadius = UDim.new(0, 8)
hintCorner.Parent = hint
