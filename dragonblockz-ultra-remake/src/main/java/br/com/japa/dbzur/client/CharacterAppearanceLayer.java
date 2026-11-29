package br.com.japa.dbzur.client;

import br.com.japa.dbzur.DragonBlockZUltraRemake;
import br.com.japa.dbzur.core.progression.ICharacterProgression;
import br.com.japa.dbzur.core.progression.ProgressionCapability;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = DragonBlockZUltraRemake.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class CharacterAppearanceLayer extends RenderLayer<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> {
    private static final ModelLayerLocation LAYER = new ModelLayerLocation(
        new ResourceLocation(DragonBlockZUltraRemake.MOD_ID, "player_appearance"), "main"
    );
    private static final int[][] HAIR_COLORS = {
        {34, 29, 28}, {74, 45, 30}, {142, 88, 45}, {225, 191, 88},
        {176, 55, 49}, {229, 229, 225}, {65, 158, 222}, {130, 83, 176}
    };

    private final PlayerModel<AbstractClientPlayer> raceModel;
    private final ModelPart hairRoot;
    private final ModelPart face;
    private final ModelPart horns;
    private final ModelPart antennae;
    private final ModelPart halo;
    private final ModelPart tail;
    private final ModelPart headTentacle;

    public CharacterAppearanceLayer(PlayerRenderer renderer, EntityRendererProvider.Context context, boolean slim) {
        super(renderer);
        raceModel = new PlayerModel<>(context.bakeLayer(slim ? ModelLayers.PLAYER_SLIM : ModelLayers.PLAYER), slim);
        ModelPart root = context.bakeLayer(LAYER);
        hairRoot = root.getChild("hair_root");
        face = root.getChild("face");
        horns = root.getChild("horns");
        antennae = root.getChild("antennae");
        halo = root.getChild("halo");
        tail = root.getChild("tail");
        headTentacle = root.getChild("head_tentacle");
    }

    @SubscribeEvent
    public static void registerLayer(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(LAYER, CharacterAppearanceLayer::createLayer);
    }

    @SubscribeEvent
    public static void addLayers(EntityRenderersEvent.AddLayers event) {
        for (String skin : event.getSkins()) {
            PlayerRenderer renderer = event.getSkin(skin);
            if (renderer != null) {
                renderer.addLayer(new CharacterAppearanceLayer(renderer, event.getContext(), "slim".equals(skin)));
            }
        }
    }

    private static LayerDefinition createLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        CubeDeformation none = CubeDeformation.NONE;
        PartDefinition hair = root.addOrReplaceChild("hair_root", CubeListBuilder.create(), PartPose.ZERO);
        hair.addOrReplaceChild("style_0", CubeListBuilder.create().texOffs(0, 0)
            .addBox(-4.0F, -9.0F, -4.0F, 8.0F, 3.0F, 8.0F, none)
            .addBox(-4.0F, -7.0F, -3.0F, 8.0F, 1.0F, 6.0F, none), PartPose.ZERO);
        hair.addOrReplaceChild("style_1", CubeListBuilder.create().texOffs(0, 0)
            .addBox(-4.0F, -9.0F, -4.0F, 8.0F, 2.0F, 8.0F, none)
            .addBox(-4.0F, -13.0F, -2.0F, 2.0F, 5.0F, 3.0F, none)
            .addBox(-2.0F, -15.0F, -1.0F, 2.0F, 7.0F, 3.0F, none)
            .addBox(0.0F, -14.0F, -2.0F, 2.0F, 6.0F, 3.0F, none)
            .addBox(2.0F, -12.0F, -1.0F, 2.0F, 4.0F, 3.0F, none), PartPose.ZERO);
        hair.addOrReplaceChild("style_2", CubeListBuilder.create().texOffs(0, 0)
            .addBox(-4.0F, -9.0F, -4.0F, 8.0F, 2.0F, 8.0F, none)
            .addBox(-3.0F, -12.0F, -5.0F, 3.0F, 4.0F, 4.0F, none)
            .addBox(0.0F, -11.0F, -5.0F, 3.0F, 3.0F, 4.0F, none)
            .addBox(1.0F, -8.0F, 2.0F, 3.0F, 4.0F, 4.0F, none), PartPose.ZERO);
        hair.addOrReplaceChild("style_3", CubeListBuilder.create().texOffs(0, 0)
            .addBox(-4.0F, -9.0F, -4.0F, 8.0F, 2.0F, 8.0F, none)
            .addBox(-1.5F, -16.0F, -2.0F, 3.0F, 8.0F, 4.0F, none)
            .addBox(-3.0F, -13.0F, -1.0F, 2.0F, 5.0F, 3.0F, none)
            .addBox(1.0F, -13.0F, -1.0F, 2.0F, 5.0F, 3.0F, none), PartPose.ZERO);
        hair.addOrReplaceChild("style_4", CubeListBuilder.create().texOffs(0, 0)
            .addBox(-4.0F, -9.0F, -4.0F, 8.0F, 2.0F, 8.0F, none)
            .addBox(-4.0F, -7.0F, -3.0F, 2.0F, 9.0F, 3.0F, none)
            .addBox(2.0F, -7.0F, -3.0F, 2.0F, 9.0F, 3.0F, none)
            .addBox(-3.0F, -6.0F, 2.0F, 2.0F, 8.0F, 3.0F, none)
            .addBox(1.0F, -6.0F, 2.0F, 2.0F, 8.0F, 3.0F, none), PartPose.ZERO);
        hair.addOrReplaceChild("style_5", CubeListBuilder.create().texOffs(0, 0)
            .addBox(-4.0F, -9.0F, -4.0F, 8.0F, 3.0F, 8.0F, none)
            .addBox(-3.0F, -12.0F, -3.0F, 6.0F, 3.0F, 6.0F, none)
            .addBox(-2.0F, -13.0F, -2.0F, 4.0F, 2.0F, 4.0F, none), PartPose.ZERO);

        root.addOrReplaceChild("face", CubeListBuilder.create().texOffs(8, 8)
            .addBox(-4.0F, -8.0F, -4.13F, 8.0F, 8.0F, 0.12F, none), PartPose.ZERO);
        root.addOrReplaceChild("horns", CubeListBuilder.create().texOffs(32, 0)
            .addBox(-4.0F, -11.0F, -1.5F, 2.0F, 4.0F, 3.0F, none)
            .addBox(2.0F, -11.0F, -1.5F, 2.0F, 4.0F, 3.0F, none), PartPose.ZERO);
        root.addOrReplaceChild("antennae", CubeListBuilder.create().texOffs(40, 0)
            .addBox(-1.2F, -15.0F, -1.0F, 1.0F, 7.0F, 1.0F, none)
            .addBox(0.2F, -15.0F, -1.0F, 1.0F, 7.0F, 1.0F, none), PartPose.ZERO);
        root.addOrReplaceChild("halo", CubeListBuilder.create().texOffs(48, 0)
            .addBox(-4.0F, -12.0F, -4.0F, 8.0F, 1.0F, 8.0F, none), PartPose.ZERO);
        root.addOrReplaceChild("head_tentacle", CubeListBuilder.create().texOffs(0, 24)
            .addBox(-1.0F, -15.0F, -1.0F, 2.0F, 8.0F, 2.0F, none), PartPose.ZERO);
        root.addOrReplaceChild("tail", CubeListBuilder.create().texOffs(16, 24)
            .addBox(-1.0F, 5.0F, 1.8F, 2.0F, 2.0F, 9.0F, none), PartPose.ZERO);
        return LayerDefinition.create(mesh, 64, 64);
    }

    @Override
    public void render(PoseStack poseStack, MultiBufferSource buffers, int packedLight,
                       AbstractClientPlayer player, float limbSwing, float limbSwingAmount,
                       float partialTick, float ageInTicks, float netHeadYaw, float headPitch) {
        ICharacterProgression appearance = player.getCapability(ProgressionCapability.PLAYER).orElse(null);
        if (appearance == null || !appearance.isAppearanceEnabled()) return;

        String race = appearance.getRaceId();
        if (race == null || !race.matches("[a-z0-9_]+")) race = "human";

        ResourceLocation raceTexture = new ResourceLocation(DragonBlockZUltraRemake.MOD_ID,
            "textures/entity/races/" + race + ".png");
        getParentModel().copyPropertiesTo(raceModel);
        raceModel.setAllVisible(true);
        poseStack.pushPose();
        poseStack.scale(1.002F, 1.002F, 1.002F);
        VertexConsumer raceConsumer = buffers.getBuffer(RenderType.entityTranslucent(raceTexture));
        raceModel.renderToBuffer(poseStack, raceConsumer, packedLight, OverlayTexture.NO_OVERLAY,
            1.0F, 1.0F, 1.0F, 1.0F);
        poseStack.popPose();

        poseStack.pushPose();
        getParentModel().head.translateAndRotate(poseStack);
        String facePath = "textures/entity/faces/nose_" + (appearance.getNoseStyle() + 1)
            + "_mouth_" + (appearance.getMouthStyle() + 1)
            + "_eyes_" + (appearance.getEyeStyle() + 1) + ".png";
        VertexConsumer faceConsumer = buffers.getBuffer(RenderType.entityCutoutNoCull(
            new ResourceLocation(DragonBlockZUltraRemake.MOD_ID, facePath)));
        face.render(poseStack, faceConsumer, packedLight, OverlayTexture.NO_OVERLAY);

        for (int i = 0; i < 6; i++) hairRoot.getChild("style_" + i).visible = appearance.getHairStyle() == i;
        int[] hairColor = HAIR_COLORS[Math.max(0, Math.min(7, appearance.getHairColor()))];
        VertexConsumer hairConsumer = buffers.getBuffer(RenderType.entityCutoutNoCull(
            new ResourceLocation(DragonBlockZUltraRemake.MOD_ID, "textures/entity/hair/hair_base.png")));
        hairRoot.render(poseStack, hairConsumer, packedLight, OverlayTexture.NO_OVERLAY,
            hairColor[0] / 255.0F, hairColor[1] / 255.0F, hairColor[2] / 255.0F, 1.0F);

        horns.visible = race.equals("arcosian") || race.equals("frost_demon") || race.equals("demon") || race.equals("ancient_oni");
        antennae.visible = race.startsWith("namekian") || race.equals("dragonkin");
        halo.visible = race.equals("angel") || race.equals("kai") || race.equals("glind");
        headTentacle.visible = race.equals("majin");
        VertexConsumer accessoryConsumer = buffers.getBuffer(RenderType.entityCutoutNoCull(
            new ResourceLocation(DragonBlockZUltraRemake.MOD_ID, "textures/entity/hair/hair_base.png")));
        horns.render(poseStack, accessoryConsumer, packedLight, OverlayTexture.NO_OVERLAY, 0.82F, 0.86F, 0.94F, 1.0F);
        antennae.render(poseStack, accessoryConsumer, packedLight, OverlayTexture.NO_OVERLAY, 0.42F, 0.84F, 0.48F, 1.0F);
        halo.render(poseStack, accessoryConsumer, packedLight, OverlayTexture.NO_OVERLAY, 1.0F, 0.86F, 0.42F, 1.0F);
        headTentacle.render(poseStack, accessoryConsumer, packedLight, OverlayTexture.NO_OVERLAY, 0.86F, 0.35F, 0.55F, 1.0F);
        poseStack.popPose();

        if (race.equals("saiyan") || race.equals("half_saiyan") || race.equals("elite_saiyan")
            || race.equals("low_class_saiyan")) {
            poseStack.pushPose();
            getParentModel().body.translateAndRotate(poseStack);
            tail.render(poseStack, accessoryConsumer, packedLight, OverlayTexture.NO_OVERLAY, 0.55F, 0.32F, 0.20F, 1.0F);
            poseStack.popPose();
        }
    }
}
