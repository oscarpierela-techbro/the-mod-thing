package com.moreshulker.client;

import com.moreshulker.*;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;

/** Draws the box only while open; a closed box is the ordinary block model. */
public class ShulkerRenderer implements BlockEntityRenderer<ShulkerEntity> {
    private final ModelPart lid, base;

    public ShulkerRenderer(BlockEntityRendererProvider.Context context) {
        ModelPart root = context.bakeLayer(ModelLayers.SHULKER);
        lid = root.getChild("lid");
        base = root.getChild("base");
    }

    @Override
    public void render(ShulkerEntity be, float partial, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
        if (!be.getBlockState().getValue(TieredShulkerBlock.OPEN)) return;
        Tier tier = ((TieredShulkerBlock) be.getBlockState().getBlock()).tier;
        float p = be.progress(partial);
        VertexConsumer buffer = buffers.getBuffer(RenderType.entityCutoutNoCull(MoreShulker.rl("textures/entity/" + tier.id() + ".png")));
        pose.pushPose();
        pose.translate(0.5F, 0.5F, 0.5F);
        pose.scale(0.9995F, 0.9995F, 0.9995F);
        pose.scale(1.0F, -1.0F, -1.0F);
        pose.translate(0.0F, -1.0F, 0.0F);
        base.render(pose, buffer, light, overlay);
        lid.setPos(0.0F, 24.0F - 8.0F * p, 0.0F);
        lid.yRot = (float) Math.toRadians(270.0F * p);
        lid.render(pose, buffer, light, overlay);
        pose.popPose();
    }
}
