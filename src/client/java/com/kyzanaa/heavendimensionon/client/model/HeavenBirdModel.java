package com.kyzanaa.heavendimensionon.client.model;

import com.kyzanaa.heavendimensionon.HeavenDimension;
import com.kyzanaa.heavendimensionon.entity.HeavenBirdEntity;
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
import net.minecraft.util.Mth;

/**
 * Cennet Kusu: kubik govde, blok kafa, 2 basamakli altin sorguc, gaga ve arkada ince uzun
 * kuyruk tuyleri. Doku: 32x32, 1 piksel = 1/16 blok.
 */
public class HeavenBirdModel extends EntityModel<HeavenBirdEntity> {
	public static final ModelLayerLocation LAYER = new ModelLayerLocation(HeavenDimension.id("heaven_bird"), "main");

	private final ModelPart root;
	private final ModelPart head;
	private final ModelPart leftWing;
	private final ModelPart rightWing;
	private final ModelPart leftLeg;
	private final ModelPart rightLeg;

	public HeavenBirdModel(ModelPart root) {
		this.root = root;
		this.head = root.getChild("head");
		this.leftWing = root.getChild("left_wing");
		this.rightWing = root.getChild("right_wing");
		this.leftLeg = root.getChild("left_leg");
		this.rightLeg = root.getChild("right_leg");
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition mesh = new MeshDefinition();
		PartDefinition root = mesh.getRoot();

		root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 0).addBox(-2.5F, -4.0F, -2.5F, 5.0F, 7.0F, 5.0F), PartPose.offset(0.0F, 18.0F, 0.0F));

		PartDefinition head = root.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 12).addBox(-2.0F, -4.0F, -2.0F, 4.0F, 4.0F, 4.0F), PartPose.offset(0.0F, 14.0F, -0.5F));
		head.addOrReplaceChild("beak", CubeListBuilder.create().texOffs(16, 13).addBox(-1.0F, -2.0F, -4.0F, 2.0F, 2.0F, 2.0F), PartPose.ZERO);
		head.addOrReplaceChild("crest_a", CubeListBuilder.create().texOffs(20, 0).addBox(-1.0F, -6.0F, -2.0F, 2.0F, 2.0F, 3.0F), PartPose.ZERO);
		head.addOrReplaceChild("crest_b", CubeListBuilder.create().texOffs(0, 20).addBox(-0.5F, -8.0F, 0.0F, 1.0F, 2.0F, 2.0F), PartPose.ZERO);

		root.addOrReplaceChild("left_wing", CubeListBuilder.create().texOffs(20, 5).addBox(0.0F, 0.0F, -1.5F, 1.0F, 5.0F, 3.0F), PartPose.offset(2.5F, 15.0F, 0.0F));
		root.addOrReplaceChild("right_wing", CubeListBuilder.create().texOffs(20, 5).addBox(-1.0F, 0.0F, -1.5F, 1.0F, 5.0F, 3.0F), PartPose.offset(-2.5F, 15.0F, 0.0F));

		CubeListBuilder leg = CubeListBuilder.create().texOffs(6, 20).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 3.0F, 1.0F);
		root.addOrReplaceChild("left_leg", leg, PartPose.offset(1.0F, 21.0F, 0.0F));
		root.addOrReplaceChild("right_leg", leg, PartPose.offset(-1.0F, 21.0F, 0.0F));

		// Kuyruk: ortada uzun, iki yanda biraz kisa ince tuyler.
		PartDefinition tail = root.addOrReplaceChild("tail", CubeListBuilder.create(), PartPose.offset(0.0F, 17.0F, 2.5F));
		tail.addOrReplaceChild("tail_center", CubeListBuilder.create().texOffs(0, 24).addBox(-0.5F, 0.0F, 0.0F, 1.0F, 1.0F, 7.0F), PartPose.ZERO);
		tail.addOrReplaceChild("tail_left", CubeListBuilder.create().texOffs(16, 24).addBox(0.5F, 1.0F, 0.0F, 1.0F, 1.0F, 6.0F), PartPose.ZERO);
		tail.addOrReplaceChild("tail_right", CubeListBuilder.create().texOffs(16, 24).addBox(-1.5F, 1.0F, 0.0F, 1.0F, 1.0F, 6.0F), PartPose.ZERO);

		return LayerDefinition.create(mesh, 32, 32);
	}

	/** {@code ageInTicks} burada renderer'in getBob() degeridir: kanat carpma acisi. */
	@Override
	public void setupAnim(HeavenBirdEntity bird, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
		this.head.xRot = headPitch * Mth.DEG_TO_RAD;
		this.head.yRot = netHeadYaw * Mth.DEG_TO_RAD;
		this.leftWing.zRot = -(0.0873F + ageInTicks);
		this.rightWing.zRot = 0.0873F + ageInTicks;
		float swing = limbSwing * 0.6662F;
		this.leftLeg.xRot = Mth.cos(swing) * 1.2F * limbSwingAmount;
		this.rightLeg.xRot = Mth.cos(swing + Mth.PI) * 1.2F * limbSwingAmount;
	}

	@Override
	public void renderToBuffer(PoseStack poseStack, VertexConsumer buffer, int packedLight, int packedOverlay, int color) {
		this.root.render(poseStack, buffer, packedLight, packedOverlay, color);
	}
}
