local RagdollService = {}

local preparedModels = setmetatable({}, { __mode = "k" })
local collisionSnapshots = setmetatable({}, { __mode = "k" })
local neckSnapshots = setmetatable({}, { __mode = "k" })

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
    if preparedModels[model] then
        return
    end

    local humanoid = model:FindFirstChildOfClass("Humanoid")
    if not humanoid then
        return
    end

    humanoid.BreakJointsOnDeath = false
    neckSnapshots[model] = humanoid.RequiresNeck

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
end

function RagdollService.SetRagdoll(model, enabled)
    local jointData = model and preparedModels[model]
    local humanoid = model and model:FindFirstChildOfClass("Humanoid")
    if not jointData or not humanoid or humanoid.Health <= 0 then
        return false
    end

    if model:GetAttribute("IsRagdolled") == enabled then
        return true
    end

    if enabled then
        local snapshot = {}
        for _, descendant in ipairs(model:GetDescendants()) do
            if descendant:IsA("BasePart") then
                snapshot[descendant] = descendant.CanCollide
                if descendant.Name == "HumanoidRootPart" then
                    descendant.CanCollide = false
                elseif descendant:FindFirstAncestorOfClass("Accessory") then
                    descendant.CanCollide = false
                else
                    descendant.CanCollide = true
                end
            end
        end
        collisionSnapshots[model] = snapshot
        humanoid.RequiresNeck = false

        for _, joint in ipairs(jointData) do
            joint.constraint.Enabled = true
            joint.motor.Enabled = false
        end

        local root = model:FindFirstChild("HumanoidRootPart")
        if root and not root.Anchored then
            pcall(function()
                root:SetNetworkOwner(nil)
            end)
        end

        humanoid.AutoRotate = false
        humanoid.PlatformStand = true
        humanoid:ChangeState(Enum.HumanoidStateType.Physics)
    else
        for _, joint in ipairs(jointData) do
            joint.constraint.Enabled = false
            joint.motor.Enabled = true
        end

        local snapshot = collisionSnapshots[model]
        if snapshot then
            for part, canCollide in pairs(snapshot) do
                if part and part.Parent then
                    part.CanCollide = canCollide
                end
            end
            collisionSnapshots[model] = nil
        end

        humanoid.RequiresNeck = neckSnapshots[model] ~= false
        humanoid.PlatformStand = false
        humanoid.AutoRotate = true
        humanoid:ChangeState(Enum.HumanoidStateType.GettingUp)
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
