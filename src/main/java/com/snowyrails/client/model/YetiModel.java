package com.snowyrails.client.model;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Mob;

/** Heavy yeti rig with long arms. */
public class YetiModel extends EntityModel<Mob> {

    private final ModelPart head;
    private final ModelPart body;
    private final ModelPart rightArm;
    private final ModelPart leftArm;
    private final ModelPart rightLeg;
    private final ModelPart leftLeg;

    public YetiModel(ModelPart root) {
        this.head = root.getChild("head");
        this.body = root.getChild("body");
        this.rightArm = root.getChild("right_arm");
        this.leftArm = root.getChild("left_arm");
        this.rightLeg = root.getChild("right_leg");
        this.leftLeg = root.getChild("left_leg");
    }

    public static MeshDefinition createMesh() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        root.addOrphanChild("head", CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-5.0F, -10.0F, -5.0F, 10.0F, 10.0F, 10.0F),
                PartPose.offset(0.0F, -4.0F, 0.0F));
        root.addOrphanChild("body", CubeListBuilder.create()
                        .texOffs(0, 22).addBox(-7.0F, 0.0F, -4.0F, 14.0F, 18.0F, 8.0F),
                PartPose.offset(0.0F, -4.0F, 0.0F));
        root.addOrphanChild("right_arm", CubeListBuilder.create()
                        .texOffs(40, 22).addBox(-3.5F, -3.0F, -3.0F, 7.0F, 20.0F, 6.0F),
                PartPose.offset(-8.5F, -2.0F, 0.0F));
        root.addOrphanChild("left_arm", CubeListBuilder.create()
                        .texOffs(40, 22).mirror().addBox(-3.5F, -3.0F, -3.0F, 7.0F, 20.0F, 6.0F),
                PartPose.offset(8.5F, -2.0F, 0.0F));
        root.addOrphanChild("right_leg", CubeListBuilder.create()
                        .texOffs(0, 50).addBox(-3.5F, 0.0F, -3.0F, 7.0F, 14.0F, 6.0F),
                PartPose.offset(-4.0F, 14.0F, 0.0F));
        root.addOrphanChild("left_leg", CubeListBuilder.create()
                        .texOffs(0, 50).mirror().addBox(-3.5F, 0.0F, -3.0F, 7.0F, 14.0F, 6.0F),
                PartPose.offset(4.0F, 14.0F, 0.0F));
        return mesh;
    }

    public static LayerDefinition createLayer() {
        return LayerDefinition.create(createMesh(), 128, 128);
    }

    @Override
    public void setupAnim(Mob entity, float limbSwing, float limbSwingAmount,
                          float ageInTicks, float netHeadYaw, float headPitch) {
        head.yRot = netHeadYaw * ((float) Math.PI / 180F);
        head.xRot = headPitch * ((float) Math.PI / 180F);
        rightArm.xRot = Mth.cos(limbSwing * 0.6662F + (float) Math.PI) * 1.6F * limbSwingAmount;
        leftArm.xRot = Mth.cos(limbSwing * 0.6662F) * 1.6F * limbSwingAmount;
        rightLeg.xRot = Mth.cos(limbSwing * 0.6662F) * 1.2F * limbSwingAmount;
        leftLeg.xRot = Mth.cos(limbSwing * 0.6662F + (float) Math.PI) * 1.2F * limbSwingAmount;
        // heavy breathing
        body.yRot = Mth.sin(ageInTicks * 0.05F) * 0.03F;
        rightArm.zRot = 0.08F;
        leftArm.zRot = -0.08F;
    }

    @Override
    public void renderToBuffer(com.mojang.blaze3d.vertex.PoseStack.Pose pose,
                               net.minecraft.client.model.geom.VertexConsumer buffer,
                               int packedLight, int packedOverlay, float red, float green, float blue, float alpha) {
        head.render(pose, buffer, packedLight, packedOverlay, red, green, blue, alpha);
        body.render(pose, buffer, packedLight, packedOverlay, red, green, blue, alpha);
        rightArm.render(pose, buffer, packedLight, packedOverlay, red, green, blue, alpha);
        leftArm.render(pose, buffer, packedLight, packedOverlay, red, green, blue, alpha);
        rightLeg.render(pose, buffer, packedLight, packedOverlay, red, green, blue, alpha);
        leftLeg.render(pose, buffer, packedLight, packedOverlay, red, green, blue, alpha);
    }
}
