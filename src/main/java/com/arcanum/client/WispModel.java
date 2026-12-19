package com.arcanum.client;

import com.arcanum.entity.ManaWisp;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;

/**
 * Reuses the vanilla Vex model geometry (baked from {@code ModelLayers.VEX}) with a dedicated
 * type parameter so the custom Mana Wisp entity can be rendered without unchecked casts.
 */
public class WispModel extends HierarchicalModel<ManaWisp> {
    private final ModelPart root;
    private final ModelPart body;
    private final ModelPart rightArm;
    private final ModelPart leftArm;
    private final ModelPart rightWing;
    private final ModelPart leftWing;
    private final ModelPart head;

    public WispModel(ModelPart root) {
        // Vanilla VexModel bakes an inner group named "root" that carries the vertical pivot
        // offset; "head" hangs off that group while "body" holds the arms and wings.
        ModelPart base = root.getChild("root");
        this.root = root;
        this.body = base.getChild("body");
        this.rightArm = this.body.getChild("right_arm");
        this.leftArm = this.body.getChild("left_arm");
        this.rightWing = this.body.getChild("right_wing");
        this.leftWing = this.body.getChild("left_wing");
        this.head = base.getChild("head");
    }

    @Override
    public ModelPart root() {
        return root;
    }

    @Override
    public void setupAnim(ManaWisp entity, float limbSwing, float limbSwingAmount, float ageInTicks,
                          float netHeadYaw, float headPitch) {
        root.getAllParts().forEach(ModelPart::resetPose);
        this.head.yRot = netHeadYaw * ((float) Math.PI / 180.0F);
        this.head.xRot = headPitch * ((float) Math.PI / 180.0F);

        float bob = Mth.sin(ageInTicks * 0.18F) * 0.6F;
        this.body.y += bob;
        this.head.y += bob;
        this.rightArm.y += bob;
        this.leftArm.y += bob;

        float flap = Mth.cos(ageInTicks * 0.85F) * 0.5F;
        this.rightWing.zRot = 0.15F + flap;
        this.leftWing.zRot = -0.15F - flap;
        float sway = Mth.sin(ageInTicks * 0.4F) * 0.18F;
        this.rightArm.zRot = 0.25F + sway;
        this.leftArm.zRot = -0.25F + sway;
        this.rightArm.xRot = -0.6F + Mth.cos(ageInTicks * 0.25F) * 0.15F;
        this.leftArm.xRot = -0.6F - Mth.cos(ageInTicks * 0.25F) * 0.15F;
    }
}
