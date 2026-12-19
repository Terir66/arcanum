package com.arcanum.client;

import com.arcanum.Arcanum;
import com.arcanum.entity.RedEvoker;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.EvokerRenderer;
import net.minecraft.resources.ResourceLocation;

/** Renders the red-robed evoker (inherits the vanilla illager model and spell-casting pose). */
public class RedEvokerRenderer extends EvokerRenderer<RedEvoker> {
    private static final ResourceLocation TEXTURE =
            new ResourceLocation(Arcanum.MOD_ID, "textures/entity/red_evoker.png");

    public RedEvokerRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public ResourceLocation getTextureLocation(RedEvoker entity) {
        return TEXTURE;
    }
}
