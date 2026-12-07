package com.snowyrails.client.model;

import com.snowyrails.entity.BlackCatEntity;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.util.Mth;

/** Simple blocky black cat; texture is near-uniform dark fur. */
public class BlackCatModel extends EntityModel<BlackCatEntity> {

    private final ModelPart body;
    private final ModelPart head;
    private final ModelPart leg0;
    private final ModelPart leg1;
    private final ModelPart leg2;
    private final ModelPart leg3;
    private final ModelPart tail;

    public BlackCatModel(ModelPart root) {
        this.body = root.getChild("body");
        this.head = root.getChild("head");
        this.leg0 = root.getChild("leg0");
        this.leg1 = root.getChild("leg1");
        this.leg2 = root.getChild("leg2");
        this.leg3 = root.getChild("leg3");
        this.tail = root.getChild("tail");
    }

    public static MeshDefinition createMesh() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        root.addOrphanChild("body", CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-3.0F, -4.0F, -7.0F, 6.0F, 5.0F, 12.0F),
                PartPose.offset(0.0F, 19.0F, 2.0F));
        root.addOrphanChild("head", CubeListBuilder.create()
                        .texOffs(40, 0).addBox(-3.0F, -3.0F, -3.0F, 6.0F, 6.0F, 6.0F),
                PartPose.offset(0.0F, 15.0F, -5.0F));
        root.addOrphanChild("leg0", CubeListBuilder.create()
                        .texOffs(0, 18).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 5.0F, 2.0F),
                PartPose.offset(-2.0F, 19.0F, 5.0F));
        root.addOrphanChild("leg1", CubeListBuilder.create()
                        .texOffs(8, 18).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 5.0F, 2.0F),
                PartPose.offset(2.0F, 19.0F, 5.0F));
        root.addOrphanChild("leg2", CubeListBuilder.create()
                        .texOffs(16, 18).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 5.0F, 2.0F),
                PartPose.offset(-2.0F, 19.0F, -4.0F));
        root.addOrphanChild("leg3", CubeListBuilder.create()
                        .texOffs(24, 18).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 5.0F, 2.0F),
                PartPose.offset(2.0F, 19.0F, -4.0F));
        root.addOrphanChild("tail", CubeListBuilder.create()
                        .texOffs(32, 18).addBox(-1.0F, -1.0F, -1.0F, 2.0F, 2.0F, 10.0F),
                PartPose.offset(0.0F, 17.0F, 6.0F));
        return mesh;
    }

    public static LayerDefinition createLayer() {
        return LayerDefinition.create(createMesh(), 128, 32);
    }

    @Override
    public void setupAnim(BlackCatEntity entity, float limbSwing, float limbSwingAmount,
                          float ageInTicks, float netHeadYaw, float headPitch) {
        head.yRot = netHeadYaw * ((float) Math.PI / 180F);
        head.xRot = headPitch * ((float) Math.PI / 180F);
        boolean sit = entity.isSitting();
        if (sit) {
            leg0.xRot = -1.4F;
            leg1.xRot = -1.4F;
            leg2.xRot = -1.4F;
            leg3.xRot = -1.4F;
            body.yRot = 0.0F;
        } else {
            leg0.xRot = Mth.cos(limbSwing * 0.6662F) * 1.4F * limbSwingAmount;
            leg1.xRot = Mth.cos(limbSwing * 0.6662F + (float) Math.PI) * 1.4F * limbSwingAmount;
            leg2.xRot = Mth.cos(limbSwing * 0.6662F + (float) Math.PI) * 1.4F * limbSwingAmount;
            leg3.xRot = Mth.cos(limbSwing * 0.6662F) * 1.4F * limbSwingAmount;
        }
        tail.yRot = Mth.sin(ageInTicks * 0.1F) * 0.4F;
    }

    @Override
    public void renderToBuffer(com.mojang.blaze3d.vertex.PoseStack.Pose pose,
                               net.minecraft.client.model.geom.VertexConsumer buffer,
                               int packedLight, int packedOverlay, float red, float green, float blue, float alpha) {
        body.render(pose, buffer, packedLight, packedOverlay, red, green, blue, alpha);
        head.render(pose, buffer, packedLight, packedOverlay, red, green, blue, alpha);
        leg0.render(pose, buffer, packedLight, packedOverlay, red, green, blue, alpha);
        leg1.render(pose, buffer, packedLight, packedOverlay, red, green, blue, alpha);
        leg2.render(pose, buffer, packedLight, packedOverlay, red, green, blue, alpha);
        leg3.render(pose, buffer, packedLight, packedOverlay, red, green, blue, alpha);
        tail.render(pose, buffer, packedLight, packedOverlay, red, green, blue, alpha);
    }
}
