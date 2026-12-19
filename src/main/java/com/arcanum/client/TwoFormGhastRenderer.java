package com.arcanum.client;

import com.arcanum.Arcanum;
import com.arcanum.entity.TwoFormGhast;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.GhastModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;

/**
 * Renders the two-form ghast: green with red/blue dots in form 1 and red with blue/green dots in
 * form 2. Uses the vanilla ghast scale (4.5x) and shadow.
 */
public class TwoFormGhastRenderer extends MobRenderer<TwoFormGhast, GhastModel<TwoFormGhast>> {
    private static final ResourceLocation FORM1 =
            new ResourceLocation(Arcanum.MOD_ID, "textures/entity/two_form_ghast_form1.png");
    private static final ResourceLocation FORM2 =
            new ResourceLocation(Arcanum.MOD_ID, "textures/entity/two_form_ghast_form2.png");

    public TwoFormGhastRenderer(EntityRendererProvider.Context context) {
        super(context, new GhastModel<>(context.bakeLayer(ModelLayers.GHAST)), 1.5F);
    }

    @Override
    public ResourceLocation getTextureLocation(TwoFormGhast entity) {
        return entity.isSecondForm() ? FORM2 : FORM1;
    }

    @Override
    protected void scale(TwoFormGhast entity, PoseStack poseStack, float partialTick) {
        poseStack.scale(4.5F, 4.5F, 4.5F);
    }
}
