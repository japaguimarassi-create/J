package br.com.japa.dbzur.client;

import br.com.japa.dbzur.DragonBlockZUltraRemake;
import br.com.japa.dbzur.core.universe.PlanetaryBodyEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = DragonBlockZUltraRemake.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class PlanetaryBodyRenderer extends EntityRenderer<PlanetaryBodyEntity> {
    private static final int LONGITUDES = 32;
    private static final int LATITUDES = 16;

    public PlanetaryBodyRenderer(EntityRendererProvider.Context context) {
        super(context);
        shadowRadius = 0.0F;
    }

    @SubscribeEvent
    public static void register(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(PlanetaryBodyEntity.TYPE.get(), PlanetaryBodyRenderer::new);
    }

    @Override
    public ResourceLocation getTextureLocation(PlanetaryBodyEntity entity) {
        return switch (entity.getPlanetId()) {
            case "namek", "namekian_world" -> new ResourceLocation("minecraft", "textures/block/moss_block.png");
            case "vegeta", "saiyan_world" -> new ResourceLocation("minecraft", "textures/block/red_sand.png");
            case "ice_world", "frigid" -> new ResourceLocation("minecraft", "textures/block/packed_ice.png");
            case "demon_realm" -> new ResourceLocation("minecraft", "textures/block/netherrack.png");
            case "kai_world", "sacred_world" -> new ResourceLocation("minecraft", "textures/block/end_stone.png");
            case "gas_giant", "jupiter_like" -> new ResourceLocation("minecraft", "textures/block/orange_concrete.png");
            default -> new ResourceLocation("minecraft", "textures/block/grass_block_top.png");
        };
    }

    @Override
    public void render(PlanetaryBodyEntity entity, float entityYaw, float partialTick, PoseStack poseStack,
                      MultiBufferSource buffers, int packedLight) {
        poseStack.pushPose();
        poseStack.translate(0.0D, 2.0D, 0.0D);
        float scale = entity.getPlanetId().equals("gas_giant") || entity.getPlanetId().equals("jupiter_like") ? 1.45F : 1.0F;
        poseStack.scale(scale, scale, scale);
        VertexConsumer consumer = buffers.getBuffer(RenderType.entityCutoutNoCull(getTextureLocation(entity)));
        drawSphere(poseStack, consumer, packedLight, 1.85F);
        if (entity.getPlanetId().equals("gas_giant") || entity.getPlanetId().equals("jupiter_like")) {
            poseStack.pushPose();
            poseStack.scale(1.55F, 0.12F, 1.55F);
            drawSphere(poseStack, buffers.getBuffer(RenderType.entityTranslucent(getTextureLocation(entity))), packedLight, 1.85F);
            poseStack.popPose();
        }
        poseStack.popPose();
        super.render(entity, entityYaw, partialTick, poseStack, buffers, packedLight);
    }

    private static void drawSphere(PoseStack poseStack, VertexConsumer consumer, int light, float radius) {
        PoseStack.Pose pose = poseStack.last();
        for (int lat = 0; lat < LATITUDES; lat++) {
            float v0 = lat / (float) LATITUDES;
            float v1 = (lat + 1) / (float) LATITUDES;
            float phi0 = (v0 - 0.5F) * Mth.PI;
            float phi1 = (v1 - 0.5F) * Mth.PI;
            for (int lon = 0; lon < LONGITUDES; lon++) {
                float u0 = lon / (float) LONGITUDES;
                float u1 = (lon + 1) / (float) LONGITUDES;
                float theta0 = u0 * Mth.TWO_PI;
                float theta1 = u1 * Mth.TWO_PI;
                vertex(consumer, pose, radius, phi0, theta0, u0, v0, light);
                vertex(consumer, pose, radius, phi0, theta1, u1, v0, light);
                vertex(consumer, pose, radius, phi1, theta1, u1, v1, light);
                vertex(consumer, pose, radius, phi1, theta0, u0, v1, light);
            }
        }
    }

    private static void vertex(VertexConsumer consumer, PoseStack.Pose pose, float radius, float latitude,
                               float longitude, float u, float v, int light) {
        float x = Mth.cos(latitude) * Mth.cos(longitude);
        float y = Mth.sin(latitude);
        float z = Mth.cos(latitude) * Mth.sin(longitude);
        consumer.vertex(pose.pose(), x * radius, y * radius, z * radius)
            .color(255, 255, 255, 255)
            .uv(u, v)
            .overlayCoords(0)
            .uv2(light)
            .normal(pose.normal(), x, y, z)
            .endVertex();
    }

    @Override
    public Vec3 getRenderOffset(PlanetaryBodyEntity entity, float partialTick) {
        return Vec3.ZERO;
    }
}
