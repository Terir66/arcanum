package com.arcanum.client;

import com.arcanum.entity.WhiteManedCow;
import net.minecraft.client.model.QuadrupedModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

/**
 * Vanilla cow geometry (including its two horn boxes) plus a grey "mane" mohawk on top of the
 * head. The texture sheet is 64x64 so the mane and the golden horns have their own pixels below
 * the regular 64x32 cow sheet.
 */
public class ManedCowModel extends QuadrupedModel<WhiteManedCow> {
    public ManedCowModel(ModelPart root) {
        super(root, false, 10.0F, 4.0F, 2.0F, 2.0F, 24);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition head = root.addOrReplaceChild("head", CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-4.0F, -4.0F, -6.0F, 8.0F, 8.0F, 6.0F)
                        .texOffs(0, 48).addBox("right_horn", -5.0F, -6.0F, -4.0F, 1.0F, 3.0F, 1.0F)
                        .texOffs(0, 48).addBox("left_horn", 4.0F, -6.0F, -4.0F, 1.0F, 3.0F, 1.0F),
                PartPose.offset(0.0F, 4.0F, -8.0F));
        // Mohawk-style mane running along the whole top of the head with a taller middle tuft.
        head.addOrReplaceChild("mane", CubeListBuilder.create()
                        .texOffs(0, 32).addBox(-1.0F, -7.0F, -6.0F, 2.0F, 3.0F, 6.0F)
                        .texOffs(20, 32).addBox(-1.0F, -9.0F, -4.0F, 2.0F, 3.0F, 3.0F),
                PartPose.ZERO);
        root.addOrReplaceChild("body", CubeListBuilder.create()
                        .texOffs(18, 4).addBox(-6.0F, -10.0F, -7.0F, 12.0F, 18.0F, 10.0F)
                        .texOffs(52, 0).addBox(-2.0F, 2.0F, -8.0F, 4.0F, 6.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 5.0F, 2.0F, ((float) Math.PI / 2.0F), 0.0F, 0.0F));
        CubeListBuilder legs = CubeListBuilder.create().texOffs(0, 16).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F);
        root.addOrReplaceChild("right_hind_leg", legs, PartPose.offset(-4.0F, 12.0F, 7.0F));
        root.addOrReplaceChild("left_hind_leg", legs, PartPose.offset(4.0F, 12.0F, 7.0F));
        root.addOrReplaceChild("right_front_leg", legs, PartPose.offset(-4.0F, 12.0F, -6.0F));
        root.addOrReplaceChild("left_front_leg", legs, PartPose.offset(4.0F, 12.0F, -6.0F));
        return LayerDefinition.create(mesh, 64, 64);
    }
}
