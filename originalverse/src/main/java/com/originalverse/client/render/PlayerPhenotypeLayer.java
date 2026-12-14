package com.originalverse.client.render;

import com.originalverse.client.ClientPlayerAppearanceCache;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ArmorItem;

public final class PlayerPhenotypeLayer extends RenderLayer<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> {
    private final PlayerModel<AbstractClientPlayer> appearanceModel;

    public PlayerPhenotypeLayer(PlayerRenderer renderer, PlayerModel<AbstractClientPlayer> appearanceModel) {
        super(renderer);
        this.appearanceModel = appearanceModel;
    }

    @Override
    public void render(PoseStack poseStack, MultiBufferSource buffer, int packedLight,
                       AbstractClientPlayer player, float limbSwing, float limbSwingAmount,
                       float partialTick, float ageInTicks, float netHeadYaw, float headPitch) {
        ResourceLocation texture = ClientPlayerAppearanceCache.get(player.getUUID());
        if (texture == null) return;

        PlayerModel<AbstractClientPlayer> parent = getParentModel();
        parent.copyPropertiesTo(appearanceModel);
        boolean helmet = hasArmor(player, EquipmentSlot.HEAD);
        boolean chest = hasArmor(player, EquipmentSlot.CHEST);
        boolean legs = hasArmor(player, EquipmentSlot.LEGS);
        boolean boots = hasArmor(player, EquipmentSlot.FEET);

        appearanceModel.head.visible = !helmet;
        appearanceModel.hat.visible = !helmet;
        appearanceModel.body.visible = !chest;
        appearanceModel.jacket.visible = !chest;
        appearanceModel.leftArm.visible = !chest;
        appearanceModel.rightArm.visible = !chest;
        appearanceModel.leftSleeve.visible = !chest;
        appearanceModel.rightSleeve.visible = !chest;
        appearanceModel.leftLeg.visible = !legs && !boots;
        appearanceModel.rightLeg.visible = !legs && !boots;
        appearanceModel.leftPants.visible = !legs && !boots;
        appearanceModel.rightPants.visible = !legs && !boots;

        coloredCutoutModelCopyLayerRender(parent, appearanceModel, texture, poseStack, buffer, packedLight,
                player, limbSwing, limbSwingAmount, partialTick, ageInTicks, netHeadYaw, headPitch,
                1.0F, 1.0F, 1.0F);
    }

    private static boolean hasArmor(AbstractClientPlayer player, EquipmentSlot slot) {
        return player.getItemBySlot(slot).getItem() instanceof ArmorItem;
    }
}
