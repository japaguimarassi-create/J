package br.com.japa.dbzur.client;

import br.com.japa.dbzur.DragonBlockZUltraRemake;
import br.com.japa.dbzur.core.actors.ActorModule;
import br.com.japa.dbzur.core.actors.ActorProfile;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = DragonBlockZUltraRemake.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class DBZURActorRenderer extends MobRenderer<ActorModule.ActorEntity, DBZURActorRenderer.Model> {
    private static final ModelLayerLocation LAYER = new ModelLayerLocation(
        new ResourceLocation(DragonBlockZUltraRemake.MOD_ID, "actor"),
        "main"
    );

    public DBZURActorRenderer(EntityRendererProvider.Context context) {
        super(context, new Model(context.bakeLayer(LAYER)), 0.42F);
    }

    @SubscribeEvent
    public static void registerLayers(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(LAYER, Model::createBodyLayer);
    }

    @SubscribeEvent
    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(ActorModule.ACTOR.get(), DBZURActorRenderer::new);
    }

    @Override
    public ResourceLocation getTextureLocation(ActorModule.ActorEntity entity) {
        ActorProfile profile = entity.getProfile();
        String individualTexture = switch (profile.id()) {
            case "android_sentinel", "arcosian_guard", "bio_android_stalker", "cerealian_sniper",
                 "demon_raider", "galactic_soldier", "hera_bounty_hunter", "kai_scholar",
                 "majin_outcast", "namekian_elder", "saiyan_raider", "yardratian_mentor",
                 "kai_guardian_ally", "namekian_scout_ally", "saiyan_vanguard_ally" -> profile.id();
            default -> null;
        };
        if (individualTexture != null) {
            return new ResourceLocation(DragonBlockZUltraRemake.MOD_ID,
                "textures/entity/actors/" + individualTexture + "_" + profile.visualEra() + ".png");
        }
        String texture = switch (profile.modelProfile()) {
            case "saiyan" -> "saiyan";
            case "namekian" -> "namekian";
            case "arcosian" -> "arcosian";
            case "android" -> "android";
            case "majin" -> "majin";
            default -> "human";
        };
        return new ResourceLocation(DragonBlockZUltraRemake.MOD_ID, "textures/entity/" + texture + ".png");
    }

    public static final class Model extends HierarchicalModel<ActorModule.ActorEntity> {
        private final ModelPart root;
        private final ModelPart head;
        private final ModelPart body;
        private final ModelPart rightArm;
        private final ModelPart leftArm;
        private final ModelPart rightLeg;
        private final ModelPart leftLeg;
        private final ModelPart tail;
        private final ModelPart antennaLeft;
        private final ModelPart antennaRight;
        private final ModelPart earLeft;
        private final ModelPart earRight;
        private final ModelPart hair;
        private final ModelPart scouter;
        private final ModelPart armor;
        private final ModelPart cape;
        private final ModelPart halo;
        private final ModelPart horns;
        private final ModelPart energyCore;
        private final ModelPart shoulderGuards;
        private final ModelPart belt;
        private final ModelPart backSpikes;
        private final ModelPart headTentacle;
        private final ModelPart earFins;
        private final ModelPart wingLeft;
        private final ModelPart wingRight;
        private final ModelPart forearmRight;
        private final ModelPart forearmLeft;
        private final ModelPart bootRight;
        private final ModelPart bootLeft;

        public Model(ModelPart root) {
            this.root = root;
            head = root.getChild("head");
            body = root.getChild("body");
            rightArm = root.getChild("right_arm");
            leftArm = root.getChild("left_arm");
            rightLeg = root.getChild("right_leg");
            leftLeg = root.getChild("left_leg");
            tail = root.getChild("tail");
            antennaLeft = head.getChild("antenna_left");
            antennaRight = head.getChild("antenna_right");
            earLeft = head.getChild("ear_left");
            earRight = head.getChild("ear_right");
            hair = head.getChild("hair_spikes");
            scouter = head.getChild("scouter");
            horns = head.getChild("horns");
            armor = body.getChild("chest_armor");
            cape = body.getChild("cape");
            halo = root.getChild("halo");
            energyCore = body.getChild("energy_core");
            shoulderGuards = body.getChild("shoulder_guards");
            belt = body.getChild("belt");
            backSpikes = body.getChild("back_spikes");
            headTentacle = head.getChild("head_tentacle");
            earFins = head.getChild("ear_fins");
            wingLeft = root.getChild("wing_left");
            wingRight = root.getChild("wing_right");
            forearmRight = root.getChild("right_arm").getChild("forearm_guard");
            forearmLeft = root.getChild("left_arm").getChild("forearm_guard");
            bootRight = root.getChild("right_leg").getChild("boot");
            bootLeft = root.getChild("left_leg").getChild("boot");
        }

        public static LayerDefinition createBodyLayer() {
            MeshDefinition mesh = new MeshDefinition();
            PartDefinition root = mesh.getRoot();
            CubeDeformation none = CubeDeformation.NONE;
            PartDefinition head = root.addOrReplaceChild(
                "head",
                CubeListBuilder.create().texOffs(0, 0).addBox(-4.0F, 0.0F, -4.0F, 8.0F, 8.0F, 8.0F, none),
                PartPose.offset(0.0F, -22.0F, 0.0F)
            );
            head.addOrReplaceChild("hair_spikes", CubeListBuilder.create()
                .texOffs(32, 0).addBox(-4.0F, -4.0F, -3.0F, 8.0F, 5.0F, 7.0F, none), PartPose.offset(0.0F, 1.0F, 0.0F));
            head.addOrReplaceChild("antenna_left", CubeListBuilder.create()
                .texOffs(0, 64).addBox(-0.5F, -5.0F, -0.5F, 1.0F, 6.0F, 1.0F, none), PartPose.offset(-1.2F, 0.0F, 0.0F));
            head.addOrReplaceChild("antenna_right", CubeListBuilder.create()
                .texOffs(5, 64).addBox(-0.5F, -5.0F, -0.5F, 1.0F, 6.0F, 1.0F, none), PartPose.offset(1.2F, 0.0F, 0.0F));
            head.addOrReplaceChild("ear_left", CubeListBuilder.create()
                .texOffs(10, 64).addBox(-5.0F, 2.0F, -1.5F, 2.0F, 3.0F, 3.0F, none), PartPose.offset(0.0F, 0.0F, 0.0F));
            head.addOrReplaceChild("ear_right", CubeListBuilder.create()
                .texOffs(21, 64).addBox(3.0F, 2.0F, -1.5F, 2.0F, 3.0F, 3.0F, none), PartPose.offset(0.0F, 0.0F, 0.0F));
            head.addOrReplaceChild("scouter", CubeListBuilder.create()
                .texOffs(32, 64).addBox(2.2F, 2.0F, -4.6F, 2.3F, 2.8F, 1.0F, none), PartPose.offset(0.0F, 0.0F, 0.0F));
            head.addOrReplaceChild("horns", CubeListBuilder.create().texOffs(40, 64)
                .addBox(-3.5F, -2.0F, -1.0F, 2.0F, 4.0F, 2.0F, none)
                .addBox(1.5F, -2.0F, -1.0F, 2.0F, 4.0F, 2.0F, none), PartPose.offset(0.0F, 0.0F, 0.0F));
            head.addOrReplaceChild("head_tentacle", CubeListBuilder.create().texOffs(49, 64)
                .addBox(-1.0F, -7.0F, -1.0F, 2.0F, 7.0F, 2.0F, none), PartPose.offset(0.0F, 0.0F, 0.0F));
            head.addOrReplaceChild("ear_fins", CubeListBuilder.create().texOffs(58, 64)
                .addBox(-6.0F, 1.0F, -1.0F, 3.0F, 2.0F, 2.0F, none)
                .addBox(3.0F, 1.0F, -1.0F, 3.0F, 2.0F, 2.0F, none), PartPose.offset(0.0F, 0.0F, 0.0F));

            PartDefinition body = root.addOrReplaceChild(
                "body",
                CubeListBuilder.create().texOffs(16, 16).addBox(-4.0F, 0.0F, -2.0F, 8.0F, 12.0F, 4.0F, none),
                PartPose.offset(0.0F, -14.0F, 0.0F)
            );
            body.addOrReplaceChild("chest_armor", CubeListBuilder.create().texOffs(75, 100)
                .addBox(-4.2F, 0.5F, -2.5F, 8.4F, 5.5F, 1.0F, new CubeDeformation(0.1F)), PartPose.offset(0.0F, 0.0F, 0.0F));
            body.addOrReplaceChild("cape", CubeListBuilder.create().texOffs(95, 100)
                .addBox(-4.0F, 10.0F, 2.2F, 8.0F, 8.0F, 1.0F, none), PartPose.offset(0.0F, 0.0F, 0.0F));
            body.addOrReplaceChild("energy_core", CubeListBuilder.create().texOffs(116, 100)
                .addBox(-1.5F, 3.0F, -2.8F, 3.0F, 3.0F, 1.0F, none), PartPose.offset(0.0F, 0.0F, 0.0F));
            body.addOrReplaceChild("shoulder_guards", CubeListBuilder.create().texOffs(0, 76)
                .addBox(-6.0F, -1.0F, -2.8F, 4.0F, 3.0F, 5.6F, new CubeDeformation(0.15F))
                .addBox(2.0F, -1.0F, -2.8F, 4.0F, 3.0F, 5.6F, new CubeDeformation(0.15F)), PartPose.offset(0.0F, 0.0F, 0.0F));
            body.addOrReplaceChild("belt", CubeListBuilder.create().texOffs(22, 76)
                .addBox(-4.1F, 8.5F, -2.2F, 8.2F, 2.0F, 4.4F, new CubeDeformation(0.08F)), PartPose.offset(0.0F, 0.0F, 0.0F));
            body.addOrReplaceChild("back_spikes", CubeListBuilder.create().texOffs(50, 76)
                .addBox(-3.0F, 1.0F, 2.0F, 6.0F, 7.0F, 2.0F, none), PartPose.offset(0.0F, 0.0F, 0.0F));

            PartDefinition rightArm = root.addOrReplaceChild("right_arm", CubeListBuilder.create().texOffs(40, 16)
                .addBox(-3.0F, -2.0F, -2.0F, 4.0F, 12.0F, 4.0F, none), PartPose.offset(-5.0F, -12.0F, 0.0F));
            rightArm.addOrReplaceChild("forearm_guard", CubeListBuilder.create().texOffs(68, 76)
                .addBox(-3.1F, 4.5F, -2.3F, 4.2F, 3.5F, 4.6F, new CubeDeformation(0.12F)), PartPose.offset(0.0F, 0.0F, 0.0F));
            PartDefinition leftArm = root.addOrReplaceChild("left_arm", CubeListBuilder.create().texOffs(40, 16).mirror()
                .addBox(-1.0F, -2.0F, -2.0F, 4.0F, 12.0F, 4.0F, none), PartPose.offset(5.0F, -12.0F, 0.0F));
            leftArm.addOrReplaceChild("forearm_guard", CubeListBuilder.create().texOffs(87, 76)
                .addBox(-1.1F, 4.5F, -2.3F, 4.2F, 3.5F, 4.6F, new CubeDeformation(0.12F)), PartPose.offset(0.0F, 0.0F, 0.0F));
            PartDefinition rightLeg = root.addOrReplaceChild("right_leg", CubeListBuilder.create().texOffs(0, 16)
                .addBox(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F, none), PartPose.offset(-2.0F, -2.0F, 0.0F));
            rightLeg.addOrReplaceChild("boot", CubeListBuilder.create().texOffs(75, 90)
                .addBox(-2.2F, 8.0F, -2.3F, 4.4F, 4.0F, 4.6F, new CubeDeformation(0.12F)), PartPose.offset(0.0F, 0.0F, 0.0F));
            PartDefinition leftLeg = root.addOrReplaceChild("left_leg", CubeListBuilder.create().texOffs(0, 16).mirror()
                .addBox(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F, none), PartPose.offset(2.0F, -2.0F, 0.0F));
            leftLeg.addOrReplaceChild("boot", CubeListBuilder.create().texOffs(94, 90)
                .addBox(-2.2F, 8.0F, -2.3F, 4.4F, 4.0F, 4.6F, new CubeDeformation(0.12F)), PartPose.offset(0.0F, 0.0F, 0.0F));
            root.addOrReplaceChild("tail", CubeListBuilder.create().texOffs(50, 90)
                .addBox(-1.0F, 0.0F, 0.0F, 2.0F, 2.0F, 10.0F, none), PartPose.offset(0.0F, -9.0F, 2.0F));
            root.addOrReplaceChild("halo", CubeListBuilder.create().texOffs(69, 64)
                .addBox(-4.0F, -1.0F, -4.0F, 8.0F, 1.0F, 8.0F, none), PartPose.offset(0.0F, -23.0F, 0.0F));
            root.addOrReplaceChild("wing_left", CubeListBuilder.create().texOffs(0, 90)
                .addBox(-10.0F, -1.0F, 0.0F, 10.0F, 13.0F, 2.0F, none), PartPose.offset(-4.0F, -13.0F, 2.0F));
            root.addOrReplaceChild("wing_right", CubeListBuilder.create().texOffs(25, 90)
                .addBox(0.0F, -1.0F, 0.0F, 10.0F, 13.0F, 2.0F, none), PartPose.offset(4.0F, -13.0F, 2.0F));
            return LayerDefinition.create(mesh, 128, 128);
        }

        @Override
        public void setupAnim(ActorModule.ActorEntity entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
            ActorProfile profile = entity.getProfile();
            head.yRot = netHeadYaw * Mth.DEG_TO_RAD;
            head.xRot = headPitch * Mth.DEG_TO_RAD;
            rightArm.xRot = Mth.cos(limbSwing * 0.6662F + Mth.PI) * 2.0F * limbSwingAmount;
            leftArm.xRot = Mth.cos(limbSwing * 0.6662F) * 2.0F * limbSwingAmount;
            rightLeg.xRot = Mth.cos(limbSwing * 0.6662F) * 1.4F * limbSwingAmount;
            leftLeg.xRot = Mth.cos(limbSwing * 0.6662F + Mth.PI) * 1.4F * limbSwingAmount;
            tail.visible = profile.hasFeature("tail");
            tail.yRot = Mth.sin(ageInTicks * 0.08F) * 0.28F;
            antennaLeft.visible = profile.hasFeature("antennae");
            antennaRight.visible = profile.hasFeature("antennae");
            earLeft.visible = profile.hasFeature("pointed_ears");
            earRight.visible = profile.hasFeature("pointed_ears");
            hair.visible = profile.hasFeature("spiky_hair");
            scouter.visible = profile.hasFeature("scouter");
            horns.visible = profile.hasFeature("horns");
            armor.visible = profile.hasFeature("armor");
            cape.visible = profile.hasFeature("cape");
            halo.visible = profile.hasFeature("halo");
            energyCore.visible = profile.hasFeature("energy_core");
            String model = profile.modelProfile();
            boolean bioAndroid = profile.id().equals("bio_android_stalker");
            shoulderGuards.visible = profile.hasFeature("armor") || model.equals("android") || model.equals("arcosian");
            belt.visible = profile.hasFeature("armor") || model.equals("android") || model.equals("saiyan");
            backSpikes.visible = model.equals("arcosian") || bioAndroid;
            headTentacle.visible = model.equals("majin");
            earFins.visible = model.equals("namekian") || model.equals("hera");
            wingLeft.visible = bioAndroid || profile.hasFeature("wings");
            wingRight.visible = wingLeft.visible;
            forearmRight.visible = profile.hasFeature("armor") || model.equals("android");
            forearmLeft.visible = forearmRight.visible;
            bootRight.visible = profile.hasFeature("armor") || model.equals("android");
            bootLeft.visible = bootRight.visible;
            headTentacle.xRot = Mth.sin(ageInTicks * 0.07F) * 0.12F;
            wingLeft.zRot = Mth.sin(ageInTicks * 0.12F) * 0.08F;
            wingRight.zRot = -wingLeft.zRot;
        }

        @Override
        public ModelPart root() {
            return root;
        }
    }
}
