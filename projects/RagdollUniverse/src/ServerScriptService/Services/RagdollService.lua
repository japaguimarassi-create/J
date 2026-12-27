local PhysicsService = game:GetService("PhysicsService")

local RagdollService = {}

local preparedModels = setmetatable({}, { __mode = "k" })
local collisionSnapshots = setmetatable({}, { __mode = "k" })
local humanoidSnapshots = setmetatable({}, { __mode = "k" })
local networkOwnerSnapshots = setmetatable({}, { __mode = "k" })
local COLLISION_GROUP = "RU_RagdollBody"
local collisionGroupReady = false

local function ensureCollisionGroup()
    if collisionGroupReady then
        return true
    end
    pcall(function()
        PhysicsService:RegisterCollisionGroup(COLLISION_GROUP)
    end)
    local ok = pcall(function()
        PhysicsService:CollisionGroupSetCollidable(COLLISION_GROUP, COLLISION_GROUP, false)
    end)
    collisionGroupReady = ok
    return ok
end

local function jointLimits(name)
    if name == "Neck" then
        return 35, -35, 35
    elseif name == "Waist" or name == "Root" or name == "RootJoint" then
        return 25, -20, 20
    elseif string.find(name, "Shoulder") then
        return 100, -70, 70
    elseif string.find(name, "Hip") then
        return 75, -45, 45
    elseif string.find(name, "Elbow") or string.find(name, "Knee") then
        return 12, -8, 8
    elseif string.find(name, "Wrist") or string.find(name, "Ankle") then
        return 35, -25, 25
    end
    return 52, -32, 32
end

function RagdollService.Prepare(model)
    if not model or preparedModels[model] then
        return
    end

    local humanoid = model:FindFirstChildOfClass("Humanoid")
    if not humanoid then
        return
    end

    humanoid.BreakJointsOnDeath = false
    humanoidSnapshots[model] = {
        requiresNeck = humanoid.RequiresNeck,
        autoRotate = humanoid.AutoRotate,
        platformStand = humanoid.PlatformStand,
    }

    local jointData = {}
    for _, descendant in ipairs(model:GetDescendants()) do
        if descendant:IsA("Motor6D") and descendant.Part0 and descendant.Part1 then
            local attachment0 = Instance.new("Attachment")
            attachment0.Name = "RU_RagdollAttachment0"
            attachment0.CFrame = descendant.C0
            attachment0.Parent = descendant.Part0

            local attachment1 = Instance.new("Attachment")
            attachment1.Name = "RU_RagdollAttachment1"
            attachment1.CFrame = descendant.C1
            attachment1.Parent = descendant.Part1

            local upper, twistLower, twistUpper = jointLimits(descendant.Name)
            local constraint = Instance.new("BallSocketConstraint")
            constraint.Name = "RU_RagdollConstraint"
            constraint.Attachment0 = attachment0
            constraint.Attachment1 = attachment1
            constraint.LimitsEnabled = true
            constraint.UpperAngle = upper
            constraint.TwistLimitsEnabled = true
            constraint.TwistLowerAngle = twistLower
            constraint.TwistUpperAngle = twistUpper
            constraint.Enabled = false
            constraint.Parent = descendant.Parent

            table.insert(jointData, {
                motor = descendant,
                constraint = constraint,
            })
        end
    end

    preparedModels[model] = jointData
    model:SetAttribute("IsRagdolled", false)
    humanoid.Died:Connect(function()
        if model.Parent and model:GetAttribute("IsRagdolled") ~= true then
            RagdollService.SetRagdoll(model, true)
        end
    end)
end

function RagdollService.SetRagdoll(model, enabled)
    local jointData = model and preparedModels[model]
    local humanoid = model and model:FindFirstChildOfClass("Humanoid")
    if not jointData or not humanoid then
        return false
    end
    if humanoid.Health <= 0 and not enabled then
        return false
    end

    if model:GetAttribute("IsRagdolled") == enabled then
        return true
    end

    if enabled then
        local snapshot = {}
        local useCollisionGroup = ensureCollisionGroup()
        for _, descendant in ipairs(model:GetDescendants()) do
            if descendant:IsA("BasePart") then
                snapshot[descendant] = {
                    canCollide = descendant.CanCollide,
                    collisionGroup = descendant.CollisionGroup,
                }
                if useCollisionGroup then
                    descendant.CollisionGroup = COLLISION_GROUP
                end
                if descendant.Name == "HumanoidRootPart"
                    or descendant:FindFirstAncestorOfClass("Accessory") then
                    descendant.CanCollide = false
                else
                    descendant.CanCollide = true
                end
            end
        end
        collisionSnapshots[model] = snapshot
        humanoid.RequiresNeck = false

        local root = model:FindFirstChild("HumanoidRootPart")
        if root and not root.Anchored then
            local owner
            pcall(function()
                owner = root:GetNetworkOwner()
                root:SetNetworkOwner(nil)
            end)
            networkOwnerSnapshots[model] = owner
        end

        for _, joint in ipairs(jointData) do
            joint.constraint.Enabled = true
            joint.motor.Enabled = false
        end

        humanoid.AutoRotate = false
        humanoid.PlatformStand = true
        if humanoid.Health > 0 then
            humanoid:ChangeState(Enum.HumanoidStateType.Physics)
        end
    else
        local root = model:FindFirstChild("HumanoidRootPart")
        if root and not root.Anchored then
            local look = root.CFrame.LookVector
            local flatLook = Vector3.new(look.X, 0, look.Z)
            if flatLook.Magnitude < 0.001 then
                flatLook = Vector3.new(0, 0, -1)
            else
                flatLook = flatLook.Unit
            end
            local yaw = math.atan2(-flatLook.X, -flatLook.Z)
            root.CFrame = CFrame.new(root.Position) * CFrame.Angles(0, yaw, 0)
        end

        for _, joint in ipairs(jointData) do
            joint.constraint.Enabled = false
            joint.motor.Enabled = true
        end

        local snapshot = collisionSnapshots[model]
        if snapshot then
            for part, values in pairs(snapshot) do
                if part and part.Parent then
                    part.CanCollide = values.canCollide
                    part.CollisionGroup = values.collisionGroup
                end
            end
            collisionSnapshots[model] = nil
        end

        local original = humanoidSnapshots[model]
        if original then
            humanoid.RequiresNeck = original.requiresNeck
            humanoid.PlatformStand = original.platformStand
            humanoid.AutoRotate = original.autoRotate
        end
        if humanoid.Health > 0 then
            humanoid:ChangeState(Enum.HumanoidStateType.GettingUp)
        end

        if root and not root.Anchored then
            local owner = networkOwnerSnapshots[model]
            pcall(function()
                root:SetNetworkOwner(owner)
            end)
        end
        networkOwnerSnapshots[model] = nil
    end

    model:SetAttribute("IsRagdolled", enabled)
    return true
end

function RagdollService.Toggle(model)
    if not model then
        return false
    end
    return RagdollService.SetRagdoll(model, model:GetAttribute("IsRagdolled") ~= true)
end

return RagdollService
