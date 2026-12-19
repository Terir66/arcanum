package com.arcanum.client;

import com.arcanum.entity.RedRavager;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.RavagerModel;

/**
 * Adapter that lets the vanilla {@link RavagerModel} (hard-wired to the Ravager class) animate
 * and draw the custom {@link RedRavager} entity.
 */
public class RedRavagerModel extends EntityModel<RedRavager> {
    private final RavagerModel delegate;

    public RedRavagerModel(RavagerModel delegate) {
        this.delegate = delegate;
    }

    @Override
    public void prepareMobModel(RedRavager entity, float limbSwing, float limbSwingAmount, float partialTick) {
        this.delegate.prepareMobModel(entity, limbSwing, limbSwingAmount, partialTick);
    }

    @Override
    public void setupAnim(RedRavager entity, float limbSwing, float limbSwingAmount, float ageInTicks,
                          float netHeadYaw, float headPitch) {
        this.delegate.setupAnim(entity, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);
    }

    @Override
    public void renderToBuffer(PoseStack poseStack, VertexConsumer buffer, int packedLight, int packedOverlay,
                               float red, float green, float blue, float alpha) {
        this.delegate.renderToBuffer(poseStack, buffer, packedLight, packedOverlay, red, green, blue, alpha);
    }
}
