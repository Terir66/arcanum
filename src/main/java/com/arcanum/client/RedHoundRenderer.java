package com.arcanum.client;

import com.arcanum.Arcanum;
import com.arcanum.entity.RedHound;
import net.minecraft.client.model.WolfModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;

/** Renders the crimson hound with the vanilla wolf geometry and a red, scratched texture. */
public class RedHoundRenderer extends MobRenderer<RedHound, WolfModel<RedHound>> {
    private static final ResourceLocation TEXTURE =
            new ResourceLocation(Arcanum.MOD_ID, "textures/entity/red_hound.png");

    public RedHoundRenderer(EntityRendererProvider.Context context) {
        super(context, new WolfModel<>(context.bakeLayer(ModelLayers.WOLF)), 0.5F);
    }

    @Override
    public ResourceLocation getTextureLocation(RedHound entity) {
        return TEXTURE;
    }
}
