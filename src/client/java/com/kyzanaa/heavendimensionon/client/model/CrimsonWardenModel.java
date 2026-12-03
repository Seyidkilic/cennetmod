package com.kyzanaa.heavendimensionon.client.model;

import com.kyzanaa.heavendimensionon.HeavenDimension;
import com.kyzanaa.heavendimensionon.entity.CrimsonWardenEntity;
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
 * Kizil Muhafiz (uçurum seytani): vanilla Warden olceginde (~3 blok), devasa govde, agir uzun kollar, boynuzlu ve
 * tepelikli kafa, govdede zincir bantlari ve lanetli cekirdek, omuzlarda dikenli zirh.
 * Doku: 128x128. Kutu acilimlari tools/generate_v11_assets.py (make_warden) ile ayni olmalidir.
 */
public class CrimsonWardenModel extends EntityModel<CrimsonWardenEntity> {
	public static final ModelLayerLocation LAYER = new ModelLayerLocation(HeavenDimension.id("crimson_tower_boss"), "main");

	private final ModelPart root;
	private final ModelPart head;
	private final ModelPart body;
	private final ModelPart rightArm;
	private final ModelPart leftArm;
	private final ModelPart rightLeg;
	private final ModelPart leftLeg;

	public CrimsonWardenModel(ModelPart root) {
		this.root = root;
		this.head = root.getChild("head");
		this.body = root.getChild("body");
		this.rightArm = root.getChild("right_arm");
		this.leftArm = root.getChild("left_arm");
		this.rightLeg = root.getChild("right_leg");
		this.leftLeg = root.getChild("left_leg");
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition mesh = new MeshDefinition();
		PartDefinition root = mesh.getRoot();

		// Govde (y: -11..10) ve uzerindeki zincirler, cekirdek, sirt dikenleri
		PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 24).addBox(-9.0F, -21.0F, -5.5F, 18.0F, 21.0F, 11.0F), PartPose.offset(0.0F, 10.0F, 0.0F));
		body.addOrReplaceChild("core", CubeListBuilder.create().texOffs(60, 24).addBox(-3.5F, -15.0F, -7.5F, 7.0F, 7.0F, 2.0F), PartPose.ZERO);
		body.addOrReplaceChild("chain_upper", CubeListBuilder.create().texOffs(66, 34).addBox(-9.5F, -17.0F, -6.0F, 19.0F, 2.0F, 12.0F), PartPose.ZERO);
		body.addOrReplaceChild("chain_lower", CubeListBuilder.create().texOffs(66, 34).addBox(-9.5F, -7.0F, -6.0F, 19.0F, 2.0F, 12.0F), PartPose.ZERO);
		CubeListBuilder spike = CubeListBuilder.create().texOffs(30, 92).addBox(-1.0F, -12.0F, -1.0F, 2.0F, 12.0F, 2.0F);
		body.addOrReplaceChild("spike_left", spike, PartPose.offsetAndRotation(-5.0F, -14.0F, 5.5F, -0.5F, 0.0F, -0.25F));
		body.addOrReplaceChild("spike_mid", spike, PartPose.offsetAndRotation(0.0F, -17.0F, 5.5F, -0.6F, 0.0F, 0.0F));
		body.addOrReplaceChild("spike_right", spike, PartPose.offsetAndRotation(5.0F, -14.0F, 5.5F, -0.5F, 0.0F, 0.25F));

		// Boynuzlu, tepelikli kafa
		PartDefinition head = root.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 0).addBox(-7.0F, -14.0F, -5.0F, 14.0F, 14.0F, 10.0F), PartPose.offset(0.0F, -11.0F, 0.0F));
		head.addOrReplaceChild("crest", CubeListBuilder.create().texOffs(70, 0).addBox(-1.0F, -4.0F, -4.0F, 2.0F, 4.0F, 9.0F), PartPose.offset(0.0F, -14.0F, 0.0F));
		PartDefinition leftHorn = head.addOrReplaceChild("left_horn", CubeListBuilder.create().texOffs(50, 0).addBox(-1.5F, -6.0F, -1.5F, 3.0F, 6.0F, 3.0F), PartPose.offsetAndRotation(6.0F, -12.0F, 0.0F, 0.0F, 0.0F, 0.5F));
		leftHorn.addOrReplaceChild("left_horn_tip", CubeListBuilder.create().texOffs(62, 0).addBox(-1.0F, -6.0F, -1.0F, 2.0F, 6.0F, 2.0F), PartPose.offsetAndRotation(0.0F, -6.0F, 0.0F, 0.0F, 0.0F, -0.9F));
		PartDefinition rightHorn = head.addOrReplaceChild("right_horn", CubeListBuilder.create().texOffs(50, 0).addBox(-1.5F, -6.0F, -1.5F, 3.0F, 6.0F, 3.0F), PartPose.offsetAndRotation(-6.0F, -12.0F, 0.0F, 0.0F, 0.0F, -0.5F));
		rightHorn.addOrReplaceChild("right_horn_tip", CubeListBuilder.create().texOffs(62, 0).addBox(-1.0F, -6.0F, -1.0F, 2.0F, 6.0F, 2.0F), PartPose.offsetAndRotation(0.0F, -6.0F, 0.0F, 0.0F, 0.0F, 0.9F));

		// Agir uzun kollar: omuz dikenleri, zincir bantlari, yumruk
		for (int side = -1; side <= 1; side += 2) {
			String n = side < 0 ? "right" : "left";
			PartDefinition arm = root.addOrReplaceChild(n + "_arm", CubeListBuilder.create().texOffs(0, 56).addBox(-4.0F, -2.0F, -4.0F, 8.0F, 28.0F, 8.0F), PartPose.offset(side * 13.5F, -8.0F, 0.0F));
			arm.addOrReplaceChild(n + "_fist", CubeListBuilder.create().texOffs(34, 56).addBox(-5.0F, 26.0F, -5.0F, 10.0F, 5.0F, 10.0F), PartPose.ZERO);
			PartDefinition pad = arm.addOrReplaceChild(n + "_pauldron", CubeListBuilder.create().texOffs(34, 72).addBox(-6.0F, -5.0F, -6.0F, 12.0F, 5.0F, 12.0F), PartPose.ZERO);
			pad.addOrReplaceChild(n + "_pad_spike", CubeListBuilder.create().texOffs(84, 72).addBox(-1.0F, -6.0F, -1.0F, 2.0F, 6.0F, 2.0F), PartPose.offset(0.0F, -5.0F, 0.0F));
			arm.addOrReplaceChild(n + "_chain_a", CubeListBuilder.create().texOffs(92, 72).addBox(-4.5F, 6.0F, -4.5F, 9.0F, 2.0F, 9.0F), PartPose.ZERO);
			arm.addOrReplaceChild(n + "_chain_b", CubeListBuilder.create().texOffs(92, 72).addBox(-4.5F, 15.0F, -4.5F, 9.0F, 2.0F, 9.0F), PartPose.ZERO);
		}

		CubeListBuilder leg = CubeListBuilder.create().texOffs(0, 92).addBox(-3.5F, 0.0F, -3.5F, 7.0F, 14.0F, 7.0F);
		root.addOrReplaceChild("right_leg", leg, PartPose.offset(-5.0F, 10.0F, 0.0F));
		root.addOrReplaceChild("left_leg", leg, PartPose.offset(5.0F, 10.0F, 0.0F));

		return LayerDefinition.create(mesh, 128, 128);
	}

	@Override
	public void setupAnim(CrimsonWardenEntity boss, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
		this.head.xRot = headPitch * Mth.DEG_TO_RAD;
		this.head.yRot = netHeadYaw * Mth.DEG_TO_RAD;
		this.body.xRot = 0.08F + Mth.sin(ageInTicks * 0.06F) * 0.02F;
		float swing = limbSwing * 0.45F;
		this.rightLeg.xRot = Mth.cos(swing) * 1.0F * limbSwingAmount;
		this.leftLeg.xRot = Mth.cos(swing + Mth.PI) * 1.0F * limbSwingAmount;
		if (boss.isAggressive()) {
			this.rightArm.xRot = -1.35F + Mth.cos(ageInTicks * 0.2F) * 0.05F;
			this.leftArm.xRot = -1.35F - Mth.cos(ageInTicks * 0.2F) * 0.05F;
		} else {
			this.rightArm.xRot = Mth.cos(swing + Mth.PI) * 0.7F * limbSwingAmount;
			this.leftArm.xRot = Mth.cos(swing) * 0.7F * limbSwingAmount;
		}
		this.rightArm.zRot = 0.05F + Mth.cos(ageInTicks * 0.08F) * 0.03F;
		this.leftArm.zRot = -0.05F - Mth.cos(ageInTicks * 0.08F) * 0.03F;
	}

	@Override
	public void renderToBuffer(PoseStack poseStack, VertexConsumer buffer, int packedLight, int packedOverlay, int color) {
		this.root.render(poseStack, buffer, packedLight, packedOverlay, color);
	}
}
