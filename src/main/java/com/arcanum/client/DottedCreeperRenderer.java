package com.arcanum.client;

import com.arcanum.Arcanum;
import com.arcanum.entity.DottedCreeper;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.CreeperModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

/**
 * Renders the green creeper with blue/red glowing dots. Replicates the vanilla swelling scale and
 * white flash overlay so the explosion fuse still looks right.
 */
public class DottedCreeperRenderer extends MobRenderer<DottedCreeper, CreeperModel<DottedCreeper>> {
    private static final ResourceLocation TEXTURE =
            new ResourceLocation(Arcanum.MOD_ID, "textures/entity/dotted_creeper.png");

    public DottedCreeperRenderer(EntityRendererProvider.Context context) {
        super(context, new CreeperModel<>(context.bakeLayer(ModelLayers.CREEPER)), 0.5F);
    }

    @Override
    public ResourceLocation getTextureLocation(DottedCreeper entity) {
        return TEXTURE;
    }

    @Override
    protected void scale(DottedCreeper entity, PoseStack poseStack, float partialTick) {
        float swell = entity.getSwelling(partialTick);
        float wobble = 1.0F + Mth.sin(swell * 100.0F) * swell * 0.01F;
        swell = Mth.clamp(swell, 0.0F, 1.0F);
        swell *= swell;
        swell *= swell;
        float sx = (1.0F + swell * 0.4F) * wobble;
        float sy = (1.0F + swell * 0.1F) / wobble;
        poseStack.scale(sx, sy, sx);
    }

    @Override
    protected float getWhiteOverlayProgress(DottedCreeper entity, float partialTick) {
        float swell = entity.getSwelling(partialTick);
        return (int) (swell * 10.0F) % 2 == 0 ? 0.0F : Mth.clamp(swell, 0.5F, 1.0F);
    }
}
