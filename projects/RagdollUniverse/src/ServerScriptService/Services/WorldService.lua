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
    createPart(
        world,
        "ArenaFloor",
        Vector3.new(half * 2, 2, half * 2),
        CFrame.new(0, -1, 0),
        Color3.fromRGB(82, 88, 96),
        Enum.Material.Concrete,
        true
    )

    local wallColor = Color3.fromRGB(54, 61, 72)
    createPart(world, "NorthWall", Vector3.new(half * 2, 18, 2), CFrame.new(0, 8, -half), wallColor, Enum.Material.Concrete, true)
    createPart(world, "SouthWall", Vector3.new(half * 2, 18, 2), CFrame.new(0, 8, half), wallColor, Enum.Material.Concrete, true)
    createPart(world, "EastWall", Vector3.new(2, 18, half * 2), CFrame.new(half, 8, 0), wallColor, Enum.Material.Concrete, true)
    createPart(world, "WestWall", Vector3.new(2, 18, half * 2), CFrame.new(-half, 8, 0), wallColor, Enum.Material.Concrete, true)

    local spawn = Instance.new("SpawnLocation")
    spawn.Name = "MainSpawn"
    spawn.Size = Vector3.new(8, 1, 8)
    spawn.CFrame = CFrame.new(0, 0.1, 0)
    spawn.Anchored = true
    spawn.Neutral = true
    spawn.Duration = 0
    spawn.Transparency = 0.25
    spawn.Color = Color3.fromRGB(65, 145, 210)
    spawn.Material = Enum.Material.Neon
    spawn.Parent = world

    createPart(world, "TestPlatform", Vector3.new(28, 2, 20), CFrame.new(0, 5, 38), Color3.fromRGB(105, 112, 122), Enum.Material.Metal, true)

    local cratePositions = {
        Vector3.new(-30, 3, -20),
        Vector3.new(-23, 3, -20),
        Vector3.new(30, 3, -20),
        Vector3.new(23, 3, -20),
        Vector3.new(-30, 3, 25),
        Vector3.new(30, 3, 25),
    }

    for index, position in ipairs(cratePositions) do
        local crate = createPart(
            world,
            "PhysicsCrate" .. index,
            Vector3.new(5, 5, 5),
            CFrame.new(position),
            Color3.fromRGB(145, 112, 76),
            Enum.Material.Wood,
            false
        )
        crate:SetAttribute("Interactable", true)
        pcall(function()
            crate:SetNetworkOwner(nil)
        end)
    end

    return world
end

return WorldService
