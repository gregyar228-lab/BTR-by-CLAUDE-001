package com.btrmod.client;

import com.btrmod.BtrMod;
import com.btrmod.entity.BtrEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

/**
 * Simple blocky BTR model: hull, front nose, turret, a gun that follows the
 * driver's pitch, and 8 wheels that spin while driving.
 * Texture size is 256x256. The vehicle's front is -Z.
 */
public class BtrModel<T extends BtrEntity> extends EntityModel<T> {
    public static final ModelLayerLocation LAYER_LOCATION =
            new ModelLayerLocation(new ResourceLocation(BtrMod.MODID, "btr"), "main");

    private static final float[] WHEEL_Z = {-22.0F, -8.0F, 8.0F, 22.0F};
    private static final int WHEEL_COUNT = 8;

    private final ModelPart root;
    private final ModelPart gun;
    private final ModelPart[] wheels = new ModelPart[WHEEL_COUNT];

    public BtrModel(ModelPart root) {
        this.root = root;
        this.gun = root.getChild("gun");
        for (int i = 0; i < WHEEL_COUNT; i++) {
            this.wheels[i] = root.getChild("wheel_" + i);
        }
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        // Hull: 32 wide, 14 tall, 64 long (model y 2..16, ground is y = 24)
        root.addOrReplaceChild("hull",
                CubeListBuilder.create().texOffs(0, 0).addBox(-16.0F, -22.0F, -32.0F, 32.0F, 14.0F, 64.0F),
                PartPose.offset(0.0F, 24.0F, 0.0F));

        // Front nose
        root.addOrReplaceChild("nose",
                CubeListBuilder.create().texOffs(110, 80).addBox(-14.0F, -20.0F, -40.0F, 28.0F, 10.0F, 8.0F),
                PartPose.offset(0.0F, 24.0F, 0.0F));

        // Turret platform on top of the hull
        root.addOrReplaceChild("turret",
                CubeListBuilder.create().texOffs(0, 80).addBox(-12.0F, -28.0F, -20.0F, 24.0F, 6.0F, 26.0F),
                PartPose.offset(0.0F, 24.0F, 0.0F));

        // Gun (body + barrel) pivots around the centre of the gun body
        root.addOrReplaceChild("gun",
                CubeListBuilder.create()
                        .texOffs(0, 120).addBox(-4.0F, -3.0F, -5.0F, 8.0F, 6.0F, 10.0F)
                        .texOffs(40, 120).addBox(-1.5F, -1.5F, -25.0F, 3.0F, 3.0F, 20.0F),
                PartPose.offset(0.0F, -7.0F, -11.0F));

        // 4 wheels per side
        for (int i = 0; i < 4; i++) {
            float z = WHEEL_Z[i];
            // right side (x < 0)
            root.addOrReplaceChild("wheel_" + i,
                    CubeListBuilder.create().texOffs(0, 150).addBox(-2.0F, -6.0F, -6.0F, 4.0F, 12.0F, 12.0F),
                    PartPose.offset(-18.0F, 18.0F, z));
            // left side (x > 0)
            root.addOrReplaceChild("wheel_" + (i + 4),
                    CubeListBuilder.create().texOffs(0, 150).addBox(-2.0F, -6.0F, -6.0F, 4.0F, 12.0F, 12.0F),
                    PartPose.offset(18.0F, 18.0F, z));
        }

        return LayerDefinition.create(mesh, 256, 256);
    }

    @Override
    public void setupAnim(T entity, float limbSwing, float limbSwingAmount, float ageInTicks,
                          float netHeadYaw, float headPitch) {
        float spin = limbSwing * 0.67F;
        for (ModelPart wheel : this.wheels) {
            wheel.xRot = spin;
        }
        // Negative pitch = looking up. Limit how far the barrel can tilt.
        this.gun.xRot = Mth.clamp(headPitch, -25.0F, 10.0F) * ((float) Math.PI / 180F);
    }

    @Override
    public void renderToBuffer(PoseStack poseStack, VertexConsumer buffer, int packedLight, int packedOverlay,
                               float red, float green, float blue, float alpha) {
        this.root.render(poseStack, buffer, packedLight, packedOverlay, red, green, blue, alpha);
    }
}
