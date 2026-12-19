package com.arcanum.client;

import com.arcanum.Arcanum;
import com.arcanum.entity.VoidStalker;
import net.minecraft.client.model.EndermanModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.layers.EyesLayer;
import net.minecraft.resources.ResourceLocation;

/**
 * Renders the Void Stalker (Enderman geometry) with an emissive eyes layer that glows violet
 * in the dark.
 */
public class StalkerRenderer extends MobRenderer<VoidStalker, EndermanModel<VoidStalker>> {
    private static final ResourceLocation TEXTURE =
            new ResourceLocation(Arcanum.MOD_ID, "textures/entity/void_stalker.png");
    private static final ResourceLocation EYES =
            new ResourceLocation(Arcanum.MOD_ID, "textures/entity/void_stalker_eyes.png");

    public StalkerRenderer(EntityRendererProvider.Context context) {
        super(context, new EndermanModel<>(context.bakeLayer(ModelLayers.ENDERMAN)), 0.5F);
        this.addLayer(new EyesLayer<>(this) {
            @Override
            public RenderType renderType() {
                return RenderType.eyes(EYES);
            }
        });
    }

    @Override
    public ResourceLocation getTextureLocation(VoidStalker entity) {
        return TEXTURE;
    }
}
