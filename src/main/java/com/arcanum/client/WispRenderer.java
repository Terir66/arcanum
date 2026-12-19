package com.arcanum.client;

import com.arcanum.Arcanum;
import com.arcanum.entity.ManaWisp;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;

/**
 * Renders the Mana Wisp with the vanilla Vex geometry. The wisp is always rendered at full
 * block light so that it glows like a floating lantern even in pitch darkness.
 */
public class WispRenderer extends MobRenderer<ManaWisp, WispModel> {
    private static final ResourceLocation TEXTURE =
            new ResourceLocation(Arcanum.MOD_ID, "textures/entity/mana_wisp.png");

    public WispRenderer(EntityRendererProvider.Context context) {
        super(context, new WispModel(context.bakeLayer(ModelLayers.VEX)), 0.3F);
    }

    @Override
    public ResourceLocation getTextureLocation(ManaWisp entity) {
        return TEXTURE;
    }

    @Override
    protected int getBlockLightLevel(ManaWisp entity, BlockPos pos) {
        return 15;
    }
}
