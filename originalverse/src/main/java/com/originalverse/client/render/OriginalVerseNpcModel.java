package com.originalverse.client.render;

import com.originalverse.entity.OriginalVerseNpc;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.util.Mth;

public final class OriginalVerseNpcModel extends HierarchicalModel<OriginalVerseNpc> {
    private final ModelPart root;
    private final ModelPart head;
    private final ModelPart body;
    private final ModelPart leftArm;
    private final ModelPart rightArm;
    private final ModelPart leftLeg;
    private final ModelPart rightLeg;
    private final ModelPart hood;
    private final ModelPart mantle;
    private final ModelPart robe;
    private final ModelPart leftShoulder;
    private final ModelPart rightShoulder;
    private final ModelPart satchel;
    private final ModelPart crown;
    private final ModelPart beard;
    private final ModelPart apron;
    private final ModelPart staff;

    public OriginalVerseNpcModel(ModelPart root) {
        this.root = root;
        this.head = root.getChild("head");
        this.body = root.getChild("body");
        this.leftArm = root.getChild("left_arm");
        this.rightArm = root.getChild("right_arm");
        this.leftLeg = root.getChild("left_leg");
        this.rightLeg = root.getChild("right_leg");
        this.hood = head.getChild("hood");
        this.crown = head.getChild("crown");
        this.beard = head.getChild("beard");
        this.mantle = body.getChild("mantle");
        this.robe = body.getChild("robe");
        this.apron = body.getChild("apron");
        this.leftShoulder = body.getChild("left_shoulder");
        this.rightShoulder = body.getChild("right_shoulder");
        this.satchel = body.getChild("satchel");
        this.staff = rightArm.getChild("staff");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        PartDefinition head = root.addOrReplaceChild("head",
                CubeListBuilder.create().texOffs(0, 0).addBox(-4.0F, -8.0F, -4.0F, 8.0F, 8.0F, 8.0F),
                PartPose.offset(0.0F, 1.0F, 0.0F));
        head.addOrReplaceChild("hood",
                CubeListBuilder.create().texOffs(76, 32).addBox(-5.0F, -8.5F, -5.0F, 10.0F, 4.0F, 10.0F),
                PartPose.ZERO);
        head.addOrReplaceChild("crown",
                CubeListBuilder.create().texOffs(0, 112).addBox(-4.0F, -10.5F, -4.0F, 8.0F, 3.0F, 8.0F),
                PartPose.ZERO);
        head.addOrReplaceChild("beard",
                CubeListBuilder.create().texOffs(38, 112).addBox(-3.0F, -1.0F, -4.5F, 6.0F, 4.0F, 2.0F),
                PartPose.ZERO);

        PartDefinition body = root.addOrReplaceChild("body",
                CubeListBuilder.create().texOffs(40, 0).addBox(-4.0F, -2.0F, -2.0F, 8.0F, 12.0F, 4.0F),
                PartPose.offset(0.0F, 9.0F, 0.0F));
        body.addOrReplaceChild("mantle",
                CubeListBuilder.create().texOffs(0, 88).addBox(-6.0F, -2.5F, -3.0F, 12.0F, 5.0F, 6.0F),
                PartPose.ZERO);
        body.addOrReplaceChild("robe",
                CubeListBuilder.create().texOffs(40, 88).addBox(-5.0F, 6.0F, -3.0F, 10.0F, 14.0F, 6.0F),
                PartPose.ZERO);
        body.addOrReplaceChild("apron",
                CubeListBuilder.create().texOffs(40, 64).addBox(-4.0F, 1.0F, -3.2F, 8.0F, 9.0F, 1.0F),
                PartPose.ZERO);
        body.addOrReplaceChild("left_shoulder",
                CubeListBuilder.create().texOffs(76, 64).addBox(-7.0F, -3.0F, -3.0F, 6.0F, 4.0F, 5.0F),
                PartPose.ZERO);
        body.addOrReplaceChild("right_shoulder",
                CubeListBuilder.create().texOffs(100, 64).addBox(1.0F, -3.0F, -3.0F, 6.0F, 4.0F, 5.0F),
                PartPose.ZERO);
        body.addOrReplaceChild("satchel",
                CubeListBuilder.create().texOffs(104, 80).addBox(4.0F, 1.0F, -1.0F, 3.0F, 6.0F, 3.0F),
                PartPose.ZERO);

        PartDefinition rightArm = root.addOrReplaceChild("right_arm",
                CubeListBuilder.create().texOffs(92, 0).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F),
                PartPose.offset(5.0F, 7.0F, 0.0F));
        rightArm.addOrReplaceChild("staff",
                CubeListBuilder.create().texOffs(64, 112).addBox(-1.0F, 3.0F, -1.0F, 2.0F, 12.0F, 2.0F),
                PartPose.ZERO);

        root.addOrReplaceChild("left_arm",
                CubeListBuilder.create().texOffs(72, 0).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F),
                PartPose.offset(-5.0F, 7.0F, 0.0F));
        root.addOrReplaceChild("left_leg",
                CubeListBuilder.create().texOffs(0, 36).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F),
                PartPose.offset(-2.0F, 18.0F, 0.0F));
        root.addOrReplaceChild("right_leg",
                CubeListBuilder.create().texOffs(20, 36).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F),
                PartPose.offset(2.0F, 18.0F, 0.0F));

        return LayerDefinition.create(mesh, 128, 128);
    }

    @Override
    public ModelPart root() {
        return root;
    }

    @Override
    public void setupAnim(OriginalVerseNpc entity, float limbSwing, float limbSwingAmount,
                          float ageInTicks, float netHeadYaw, float headPitch) {
        String id = entity.getArchetype();
        boolean hooded = id.equals("spirit_medic") || id.equals("rune_scholar")
                || id.equals("tide_priest") || id.equals("ash_warden") || id.equals("storm_oracle");
        boolean formalRobe = id.equals("rune_scholar") || id.equals("astral_cartographer")
                || id.equals("tide_priest") || id.equals("storm_oracle") || id.equals("void_crowned");
        boolean mentorMantle = id.equals("oni_exile") || id.equals("wandering_duelist")
                || id.equals("azure_veil_mentor") || id.equals("storm_oracle");
        boolean armored = id.equals("frontier_guard") || id.equals("rift_sentinel")
                || id.equals("ash_warden") || id.equals("crimson_curse_regent");
        boolean carriesSatchel = id.equals("relic_hunter") || id.equals("beast_keeper")
                || id.equals("bounty_tracker") || id.equals("astral_cartographer")
                || id.equals("ruins_keeper") || id.equals("crystal_guide");
        boolean usesStaff = id.equals("rune_scholar") || id.equals("spirit_medic")
                || id.equals("tide_priest") || id.equals("astral_cartographer") || id.equals("storm_oracle");
        hood.visible = hooded;
        robe.visible = formalRobe;
        mantle.visible = mentorMantle || hooded;
        leftShoulder.visible = armored;
        rightShoulder.visible = armored;
        satchel.visible = carriesSatchel;
        staff.visible = usesStaff;
        crown.visible = id.equals("crimson_curse_regent") || id.equals("void_crowned");
        beard.visible = id.equals("cinder_smith") || id.equals("frontier_guard");
        apron.visible = id.equals("cinder_smith") || id.equals("forest_envoy");

        head.yRot = netHeadYaw * ((float) Math.PI / 180.0F);
        head.xRot = headPitch * ((float) Math.PI / 180.0F);
        float walk = Math.min(1.0F, limbSwingAmount);
        leftLeg.xRot = Mth.cos(limbSwing * 0.6662F) * 1.1F * walk;
        rightLeg.xRot = Mth.cos(limbSwing * 0.6662F + (float) Math.PI) * 1.1F * walk;
        leftArm.xRot = Mth.cos(limbSwing * 0.6662F + (float) Math.PI) * 0.65F * walk;
        rightArm.xRot = Mth.cos(limbSwing * 0.6662F) * 0.65F * walk;
        if (usesStaff) rightArm.xRot = -0.85F + Mth.sin(ageInTicks * 0.045F) * 0.05F;
        mantle.zRot = Mth.sin(ageInTicks * 0.07F) * 0.025F;
    }
}
