package com.originalverse.client.render;

import com.originalverse.entity.OriginalVerseCreature;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.util.Mth;

public final class OriginalVerseCreatureModel extends HierarchicalModel<OriginalVerseCreature> {
    private final ModelPart root;
    private final ModelPart head;
    private final ModelPart body;
    private final ModelPart leftArm;
    private final ModelPart rightArm;
    private final ModelPart leftLeg;
    private final ModelPart rightLeg;
    private final ModelPart horns;
    private final ModelPart leftWing;
    private final ModelPart rightWing;
    private final ModelPart tail;
    private final ModelPart shell;
    private final ModelPart fin;
    private final ModelPart crest;
    private final ModelPart sporeCap;

    public OriginalVerseCreatureModel(ModelPart root) {
        this.root = root;
        this.head = root.getChild("head");
        this.body = root.getChild("body");
        this.leftArm = root.getChild("left_arm");
        this.rightArm = root.getChild("right_arm");
        this.leftLeg = root.getChild("left_leg");
        this.rightLeg = root.getChild("right_leg");
        this.horns = head.getChild("horns");
        this.leftWing = body.getChild("left_wing");
        this.rightWing = body.getChild("right_wing");
        this.tail = body.getChild("tail");
        this.shell = body.getChild("shell");
        this.fin = body.getChild("fin");
        this.crest = head.getChild("crest");
        this.sporeCap = head.getChild("spore_cap");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        PartDefinition head = root.addOrReplaceChild("head",
                CubeListBuilder.create().texOffs(0, 0).addBox(-4.0F, -8.0F, -4.0F, 8.0F, 8.0F, 8.0F),
                PartPose.offset(0.0F, 1.0F, 0.0F));
        head.addOrReplaceChild("horns",
                CubeListBuilder.create().texOffs(44, 40)
                        .addBox(-5.0F, -5.0F, -1.0F, 2.0F, 5.0F, 2.0F)
                        .texOffs(54, 40).addBox(3.0F, -5.0F, -1.0F, 2.0F, 5.0F, 2.0F),
                PartPose.ZERO);
        head.addOrReplaceChild("crest",
                CubeListBuilder.create().texOffs(56, 64).addBox(-3.0F, -10.0F, -1.0F, 6.0F, 5.0F, 3.0F),
                PartPose.ZERO);
        head.addOrReplaceChild("spore_cap",
                CubeListBuilder.create().texOffs(76, 64).addBox(-6.0F, -8.5F, -5.0F, 12.0F, 3.0F, 10.0F),
                PartPose.ZERO);

        PartDefinition body = root.addOrReplaceChild("body",
                CubeListBuilder.create().texOffs(40, 0).addBox(-4.0F, -2.0F, -2.0F, 8.0F, 12.0F, 4.0F),
                PartPose.offset(0.0F, 9.0F, 0.0F));
        body.addOrReplaceChild("left_wing",
                CubeListBuilder.create().texOffs(72, 40).addBox(-8.0F, -5.0F, 1.0F, 8.0F, 6.0F, 1.0F),
                PartPose.offset(-3.0F, 0.0F, 0.0F));
        body.addOrReplaceChild("right_wing",
                CubeListBuilder.create().texOffs(92, 40).addBox(0.0F, -5.0F, 1.0F, 8.0F, 6.0F, 1.0F),
                PartPose.offset(3.0F, 0.0F, 0.0F));
        body.addOrReplaceChild("tail",
                CubeListBuilder.create().texOffs(0, 64).addBox(-1.0F, 0.0F, 0.0F, 2.0F, 8.0F, 2.0F),
                PartPose.offset(0.0F, 8.0F, 1.5F));
        body.addOrReplaceChild("shell",
                CubeListBuilder.create().texOffs(12, 64).addBox(-4.5F, -3.0F, -3.0F, 9.0F, 6.0F, 4.0F),
                PartPose.offset(0.0F, 2.0F, 0.0F));
        body.addOrReplaceChild("fin",
                CubeListBuilder.create().texOffs(40, 64).addBox(-2.0F, -7.0F, 0.0F, 4.0F, 8.0F, 1.0F),
                PartPose.offset(0.0F, 2.0F, 2.0F));

        root.addOrReplaceChild("left_arm",
                CubeListBuilder.create().texOffs(72, 0).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F),
                PartPose.offset(-5.0F, 7.0F, 0.0F));
        root.addOrReplaceChild("right_arm",
                CubeListBuilder.create().texOffs(92, 0).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F),
                PartPose.offset(5.0F, 7.0F, 0.0F));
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
    public void setupAnim(OriginalVerseCreature entity, float limbSwing, float limbSwingAmount,
                          float ageInTicks, float netHeadYaw, float headPitch) {
        String id = entity.getCreatureId();
        boolean flying = id.equals("storm_ray") || id.equals("storm_herald") || id.equals("lumen_moth");
        boolean winged = flying || id.equals("drakelet") || id.equals("fracture_regent");
        boolean aquatic = id.equals("trench_maw") || id.equals("salt_harvester")
                || id.equals("abyssal_leviathan");
        boolean shelled = id.equals("ironback_grazer") || id.equals("iron_crowned_behemoth")
                || id.equals("resonant_beetle");
        boolean spore = id.equals("spore_walker") || id.equals("mycelial_ancestor")
                || id.equals("thorn_crawler") || id.equals("verdant_warden");
        boolean horned = id.equals("ash_colossus") || id.equals("drakelet") || id.equals("rift_hound")
                || id.equals("fracture_regent") || id.equals("void_sentinel");
        boolean tailed = aquatic || id.equals("drakelet") || id.equals("rift_hound")
                || id.equals("fracture_regent") || id.equals("hollow_stalker");

        horns.visible = horned;
        leftWing.visible = winged;
        rightWing.visible = winged;
        tail.visible = tailed;
        shell.visible = shelled;
        fin.visible = aquatic;
        crest.visible = !spore && (winged || horned || id.equals("prism_matriarch"));
        sporeCap.visible = spore;

        head.yRot = netHeadYaw * ((float) Math.PI / 180.0F);
        head.xRot = headPitch * ((float) Math.PI / 180.0F);
        float walk = Math.min(1.0F, limbSwingAmount);
        leftLeg.xRot = Mth.cos(limbSwing * 0.6662F) * 1.25F * walk;
        rightLeg.xRot = Mth.cos(limbSwing * 0.6662F + (float) Math.PI) * 1.25F * walk;
        leftArm.xRot = Mth.cos(limbSwing * 0.6662F + (float) Math.PI) * 0.8F * walk;
        rightArm.xRot = Mth.cos(limbSwing * 0.6662F) * 0.8F * walk;
        leftWing.zRot = winged ? Mth.sin(ageInTicks * (flying ? 0.72F : 0.24F)) * (flying ? 0.62F : 0.24F) : 0.0F;
        rightWing.zRot = winged ? -leftWing.zRot : 0.0F;
        tail.xRot = tailed ? 0.35F + Mth.sin(ageInTicks * 0.11F) * 0.18F : 0.0F;
        fin.xRot = aquatic ? Mth.sin(ageInTicks * 0.16F) * 0.18F : 0.0F;
        crest.xRot = horned ? Mth.sin(ageInTicks * 0.08F) * 0.05F : 0.0F;
        sporeCap.zRot = spore ? Mth.sin(ageInTicks * 0.05F) * 0.04F : 0.0F;
        shell.xRot = shelled ? Mth.sin(ageInTicks * 0.06F) * 0.025F : 0.0F;
    }
}
