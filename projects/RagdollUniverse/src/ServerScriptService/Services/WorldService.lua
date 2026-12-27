local Workspace = game:GetService("Workspace")

local WorldService = {}

local function createPart(parent, name, size, cframe, color, material, anchored)
    local part = Instance.new("Part")
    part.Name = name
    part.Size = size
    part.CFrame = cframe
    part.Color = color
    part.Material = material
    part.Anchored = anchored
    part.TopSurface = Enum.SurfaceType.Smooth
    part.BottomSurface = Enum.SurfaceType.Smooth
    part.Parent = parent
    return part
end

function WorldService.Build(config)
    local previous = Workspace:FindFirstChild("RagdollWorld")
    if previous then
        previous:Destroy()
    end

    local world = Instance.new("Folder")
    world.Name = "RagdollWorld"
    world.Parent = Workspace

    local half = config.ARENA_HALF_SIZE
    createPart(world, "ArenaFloor", Vector3.new(half * 2, 2, half * 2), CFrame.new(0, -1, 0),
        Color3.fromRGB(48, 53, 63), Enum.Material.Concrete, true)

    local wallColor = Color3.fromRGB(35, 42, 55)
    createPart(world, "NorthWall", Vector3.new(half * 2, 22, 2), CFrame.new(0, 10, -half), wallColor, Enum.Material.Concrete, true)
    createPart(world, "SouthWall", Vector3.new(half * 2, 22, 2), CFrame.new(0, 10, half), wallColor, Enum.Material.Concrete, true)
    createPart(world, "EastWall", Vector3.new(2, 22, half * 2), CFrame.new(half, 10, 0), wallColor, Enum.Material.Concrete, true)
    createPart(world, "WestWall", Vector3.new(2, 22, half * 2), CFrame.new(-half, 10, 0), wallColor, Enum.Material.Concrete, true)

    local spawn = Instance.new("SpawnLocation")
    spawn.Name = "MainSpawn"
    spawn.Size = Vector3.new(9, 1, 9)
    spawn.CFrame = CFrame.new(0, 0.1, 0)
    spawn.Anchored = true
    spawn.Neutral = true
    spawn.Duration = 0
    spawn.Transparency = 0.15
    spawn.Color = Color3.fromRGB(75, 165, 235)
    spawn.Material = Enum.Material.Neon
    spawn.Parent = world

    local accent = Color3.fromRGB(90, 70, 150)
    for index = 1, 4 do
        local angle = math.rad((index - 1) * 90)
        local x = math.cos(angle) * 62
        local z = math.sin(angle) * 62
        createPart(world, "ArenaPillar" .. index, Vector3.new(5, 18, 5), CFrame.new(x, 8, z),
            accent, Enum.Material.Slate, true)
    end

    createPart(world, "CentralPlatform", Vector3.new(26, 2, 22), CFrame.new(0, 4, 34),
        Color3.fromRGB(74, 83, 100), Enum.Material.Metal, true)
    createPart(world, "NorthCover", Vector3.new(22, 5, 3), CFrame.new(0, 2, -32),
        Color3.fromRGB(70, 78, 91), Enum.Material.Metal, true)
    createPart(world, "SouthCover", Vector3.new(22, 5, 3), CFrame.new(0, 2, 32),
        Color3.fromRGB(70, 78, 91), Enum.Material.Metal, true)
    createPart(world, "EastCover", Vector3.new(3, 5, 22), CFrame.new(32, 2, 0),
        Color3.fromRGB(70, 78, 91), Enum.Material.Metal, true)
    createPart(world, "WestCover", Vector3.new(3, 5, 22), CFrame.new(-32, 2, 0),
        Color3.fromRGB(70, 78, 91), Enum.Material.Metal, true)

    local cratePositions = {
        Vector3.new(-30, 3, -20), Vector3.new(-23, 3, -20),
        Vector3.new(30, 3, -20), Vector3.new(23, 3, -20),
        Vector3.new(-30, 3, 25), Vector3.new(30, 3, 25),
        Vector3.new(-48, 3, 30), Vector3.new(48, 3, -30),
    }
    for index, position in ipairs(cratePositions) do
        local crate = createPart(world, "PhysicsCrate" .. index, Vector3.new(5, 5, 5),
            CFrame.new(position), Color3.fromRGB(145, 112, 76), Enum.Material.Wood, false)
        crate:SetAttribute("Interactable", true)
        crate:SetAttribute("Destructible", true)
        crate:SetAttribute("Durability", 100)
        pcall(function()
            crate:SetNetworkOwner(nil)
        end)
    end

    return world
end

return WorldService
