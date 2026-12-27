local RagdollService = {}

local preparedModels = setmetatable({}, { __mode = "k" })

function RagdollService.Prepare(model)
    if preparedModels[model] then
        return
    end

    local humanoid = model:FindFirstChildOfClass("Humanoid")
    if not humanoid then
        return
    end

    humanoid.BreakJointsOnDeath = false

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

            local constraint = Instance.new("BallSocketConstraint")
            constraint.Name = "RU_RagdollConstraint"
            constraint.Attachment0 = attachment0
            constraint.Attachment1 = attachment1
            constraint.LimitsEnabled = true
            constraint.UpperAngle = 52
            constraint.TwistLimitsEnabled = true
            constraint.TwistLowerAngle = -32
            constraint.TwistUpperAngle = 32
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
    local jointData = preparedModels[model]
    local humanoid = model and model:FindFirstChildOfClass("Humanoid")

    if not jointData or not humanoid or humanoid.Health <= 0 then
        return false
    end

    if model:GetAttribute("IsRagdolled") == enabled then
        return true
    end

    if enabled then
        for _, joint in ipairs(jointData) do
            joint.constraint.Enabled = true
            joint.motor.Enabled = false
        end

        for _, descendant in ipairs(model:GetDescendants()) do
            if descendant:IsA("BasePart") then
                descendant.CanCollide = descendant.Name ~= "HumanoidRootPart"
            end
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

        for _, descendant in ipairs(model:GetDescendants()) do
            if descendant:IsA("BasePart") then
                descendant.CanCollide = false
            end
        end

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
