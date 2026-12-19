package com.arcanum.client;

import com.arcanum.Arcanum;
import com.arcanum.entity.ThreeHeadedDragon;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.EnderDragonRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

import java.util.NoSuchElementException;

/**
 * Renders the red three-headed dragon. The body is the vanilla dragon model (baked from
 * {@link EnderDragonRenderer#createBodyLayer()}) drawn with a red, blue-striped texture; two
 * additional copies of the dragon's head are fanned out on both sides of the real head so the
 * beast clearly has three heads. Death animation uses a recoloured explosion texture.
 */
public class ThreeHeadedDragonRenderer extends EntityRenderer<ThreeHeadedDragon> {
    private static final ResourceLocation TEXTURE =
            new ResourceLocation(Arcanum.MOD_ID, "textures/entity/three_headed_dragon.png");
    private static final ResourceLocation EYES =
            new ResourceLocation(Arcanum.MOD_ID, "textures/entity/three_headed_dragon_eyes.png");
    private static final ResourceLocation EXPLODING =
            new ResourceLocation(Arcanum.MOD_ID, "textures/entity/three_headed_dragon_exploding.png");

    private final EnderDragonRenderer.DragonModel model;
    private final ModelPart extraHead;
    private final ModelPart extraJaw;

    public ThreeHeadedDragonRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.shadowRadius = 0.5F;
        ModelPart root = EnderDragonRenderer.createBodyLayer().bakeRoot();
        this.model = new EnderDragonRenderer.DragonModel(root);
        ModelPart extraRoot = EnderDragonRenderer.createBodyLayer().bakeRoot();
        this.extraHead = extraRoot.getChild("head");
        ModelPart jaw = null;
        try {
            jaw = extraRoot.getChild("jaw");
        } catch (NoSuchElementException ignored) {
            // The jaw is a child of the head in this version; head.render() draws it already.
        }
        this.extraJaw = jaw;
    }

    @Override
    public void render(ThreeHeadedDragon entity, float entityYaw, float partialTicks, PoseStack poseStack,
                       MultiBufferSource buffer, int packedLight) {
        poseStack.pushPose();
        float yaw = (float) entity.getLatencyPos(7, partialTicks)[0];
        float tilt = (float) (entity.getLatencyPos(5, partialTicks)[1] - entity.getLatencyPos(10, partialTicks)[1]);
        poseStack.mulPose(Axis.YP.rotationDegrees(-yaw));
        poseStack.mulPose(Axis.XP.rotationDegrees(tilt * 10.0F));
        poseStack.translate(0.0F, 0.0F, 1.0F);
        poseStack.scale(-1.0F, -1.0F, 1.0F);
        poseStack.translate(0.0F, -1.501F, 0.0F);
        this.model.prepareMobModel(entity, 0.0F, 0.0F, partialTicks);

        VertexConsumer bodyBuffer = buffer.getBuffer(RenderType.entityCutoutNoCull(TEXTURE));
        if (entity.dragonDeathTime > 0) {
            float phase = (float) entity.dragonDeathTime / 200.0F;
            VertexConsumer glowBuffer = buffer.getBuffer(RenderType.dragonExplosionAlpha(EXPLODING));
            this.model.renderToBuffer(poseStack, glowBuffer, packedLight, OverlayTexture.NO_OVERLAY, 1.0F, 1.0F, 1.0F, phase);
            this.model.renderToBuffer(poseStack, bodyBuffer, packedLight, OverlayTexture.pack(0.0F, false), 1.0F, 1.0F, 1.0F, 1.0F);
        } else {
            this.model.renderToBuffer(poseStack, bodyBuffer, packedLight, OverlayTexture.pack(0.0F, false), 1.0F, 1.0F, 1.0F, 1.0F);
        }
        VertexConsumer eyesBuffer = buffer.getBuffer(RenderType.eyes(EYES));
        this.model.renderToBuffer(poseStack, eyesBuffer, packedLight, OverlayTexture.NO_OVERLAY, 1.0F, 1.0F, 1.0F, 1.0F);
        poseStack.popPose();

        // Two extra heads fanned out beside the real one.
        Vec3 look = entity.getHeadLookVector(partialTicks);
        Vec3 headPos = entity.head.getPosition(partialTicks);
        double rx = headPos.x - Mth.lerp(partialTicks, entity.xo, entity.getX());
        double ry = headPos.y - Mth.lerp(partialTicks, entity.yo, entity.getY());
        double rz = headPos.z - Mth.lerp(partialTicks, entity.zo, entity.getZ());
        Vec3 side = new Vec3(-look.z, 0.0D, look.x);
        side = side.lengthSqr() < 1.0E-4D ? new Vec3(1.0D, 0.0D, 0.0D) : side.normalize();
        float lookYaw = (float) (Math.atan2(-look.x, look.z) * 180.0D / Math.PI);
        float lookPitch = (float) (Math.asin(Mth.clamp(look.y, -1.0D, 1.0D)) * 180.0D / Math.PI);
        for (int s = -1; s <= 1; s += 2) {
            poseStack.pushPose();
            poseStack.translate(
                    rx + side.x * 1.55D * s - look.x * 0.25D,
                    ry + 0.3D - look.y * 0.25D,
                    rz + side.z * 1.55D * s - look.z * 0.25D);
            poseStack.mulPose(Axis.YP.rotationDegrees(180.0F - lookYaw + s * 13.0F));
            poseStack.mulPose(Axis.XP.rotationDegrees(lookPitch));
            poseStack.scale(-0.0625F, -0.0625F, 0.0625F);
            this.extraHead.render(poseStack, bodyBuffer, packedLight, OverlayTexture.NO_OVERLAY, 1.0F, 1.0F, 1.0F, 1.0F);
            if (this.extraJaw != null) {
                this.extraJaw.render(poseStack, bodyBuffer, packedLight, OverlayTexture.NO_OVERLAY, 1.0F, 1.0F, 1.0F, 1.0F);
            }
            poseStack.popPose();
        }
    }

    @Override
    public ResourceLocation getTextureLocation(ThreeHeadedDragon entity) {
        return TEXTURE;
    }
}
