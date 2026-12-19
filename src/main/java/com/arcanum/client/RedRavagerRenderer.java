package com.arcanum.client;

import com.arcanum.Arcanum;
import com.arcanum.entity.RedRavager;
import net.minecraft.client.model.RavagerModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;

/** Renders the red ravager boss with its crimson skin. */
public class RedRavagerRenderer extends MobRenderer<RedRavager, RedRavagerModel> {
    private static final ResourceLocation TEXTURE =
            new ResourceLocation(Arcanum.MOD_ID, "textures/entity/red_ravager.png");

    public RedRavagerRenderer(EntityRendererProvider.Context context) {
        super(context, new RedRavagerModel(new RavagerModel(context.bakeLayer(ModelLayers.RAVAGER))), 1.1F);
    }

    @Override
    public ResourceLocation getTextureLocation(RedRavager entity) {
        return TEXTURE;
    }
}
