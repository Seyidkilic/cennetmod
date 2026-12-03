package com.kyzanaa.heavendimensionon.client.model;

import com.kyzanaa.heavendimensionon.HeavenDimension;
import com.kyzanaa.heavendimensionon.entity.GoldenSkyGolemEntity;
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
 * Ilahi (melek) Altin Gokyuzu Golemi: vanilla Demir Golem oranlari (genis govde, kalin uzun kol/bacak),
 * sirtta dortlu tuy yelpazesinden olusan iki kanat ve basin ustunde suzulen sekizgen altin hale.
 * Doku: 128x128. Kutu acilimlari tools/generate_v11_assets.py (make_golem) ile ayni olmalidir.
 */
public class GoldenSkyGolemModel extends EntityModel<GoldenSkyGolemEntity> {
	public static final ModelLayerLocation LAYER = new ModelLayerLocation(HeavenDimension.id("golden_sky_golem"), "main");
	private static final int[] FEATHER_LENGTH = {22, 20, 17, 14};
	private static final int[][] FEATHER_UV = {{90, 0}, {102, 0}, {90, 28}, {102, 28}};

	private final ModelPart root;
	private final ModelPart head;
	private final ModelPart halo;
	private final ModelPart rightArm;
	private final ModelPart leftArm;
	private final ModelPart rightLeg;
	private final ModelPart leftLeg;
	private final ModelPart rightWing;
	private final ModelPart leftWing;

	public GoldenSkyGolemModel(ModelPart root) {
		this.root = root;
		this.head = root.getChild("head");
		this.halo = root.getChild("halo");
		this.rightArm = root.getChild("right_arm");
		this.leftArm = root.getChild("left_arm");
		this.rightLeg = root.getChild("right_leg");
		this.leftLeg = root.getChild("left_leg");
		this.rightWing = root.getChild("right_wing");
		this.leftWing = root.getChild("left_wing");
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition mesh = new MeshDefinition();
		PartDefinition root = mesh.getRoot();

		PartDefinition head = root.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 0).addBox(-4.0F, -10.0F, -4.0F, 8.0F, 10.0F, 8.0F), PartPose.offset(0.0F, -7.0F, -2.0F));
		head.addOrReplaceChild("nose", CubeListBuilder.create().texOffs(24, 0).addBox(-1.0F, -3.0F, -6.0F, 2.0F, 4.0F, 2.0F), PartPose.ZERO);
		root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 40).addBox(-9.0F, -2.0F, -6.0F, 18.0F, 12.0F, 11.0F), PartPose.offset(0.0F, -7.0F, 0.0F));
		root.addOrReplaceChild("waist", CubeListBuilder.create().texOffs(0, 70).addBox(-4.5F, 10.0F, -3.0F, 9.0F, 5.0F, 6.0F), PartPose.offset(0.0F, -7.0F, 0.0F));

		CubeListBuilder arm = CubeListBuilder.create().texOffs(60, 21).addBox(-2.0F, -2.5F, -3.0F, 4.0F, 30.0F, 6.0F);
		root.addOrReplaceChild("right_arm", arm, PartPose.offset(-11.0F, -7.0F, 0.0F));
		root.addOrReplaceChild("left_arm", arm, PartPose.offset(11.0F, -7.0F, 0.0F));
		CubeListBuilder leg = CubeListBuilder.create().texOffs(37, 0).addBox(-3.0F, -3.0F, -2.5F, 6.0F, 16.0F, 5.0F);
		root.addOrReplaceChild("right_leg", leg, PartPose.offset(-4.0F, 11.0F, 0.0F));
		root.addOrReplaceChild("left_leg", leg, PartPose.offset(5.0F, 11.0F, 0.0F));

		// Kanatlar: sirtin ust kisminda sabitlenen, disa dogru acilan dort tuy levhasi.
		PartDefinition rightWing = root.addOrReplaceChild("right_wing", CubeListBuilder.create(), PartPose.offset(-6.0F, -5.0F, 5.5F));
		PartDefinition leftWing = root.addOrReplaceChild("left_wing", CubeListBuilder.create(), PartPose.offset(6.0F, -5.0F, 5.5F));
		for (int i = 0; i < 4; i++) {
			int len = FEATHER_LENGTH[i];
			CubeListBuilder feather = CubeListBuilder.create().texOffs(FEATHER_UV[i][0], FEATHER_UV[i][1]).addBox(-0.5F, -len, i * 1.2F, 1.0F, len, 5.0F);
			float angle = 0.12F + i * 0.34F;
			rightWing.addOrReplaceChild("right_feather_" + i, feather, PartPose.rotation(0.0F, 0.0F, -angle));
			leftWing.addOrReplaceChild("left_feather_" + i, feather, PartPose.rotation(0.0F, 0.0F, angle));
		}

		// Hale: sekiz kisa kutu, 45 derece araliklarla yerlestirilmis halka.
		PartDefinition halo = root.addOrReplaceChild("halo", CubeListBuilder.create(), PartPose.offset(0.0F, -27.0F, -2.0F));
		for (int i = 0; i < 8; i++) {
			halo.addOrReplaceChild("halo_" + i, CubeListBuilder.create().texOffs(90, 52).addBox(-2.5F, -0.5F, -6.2F, 5.0F, 1.0F, 1.0F),
					PartPose.rotation(0.0F, i * Mth.PI / 4.0F, 0.0F));
		}

		return LayerDefinition.create(mesh, 128, 128);
	}

	@Override
	public void setupAnim(GoldenSkyGolemEntity golem, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
		this.head.xRot = headPitch * Mth.DEG_TO_RAD;
		this.head.yRot = netHeadYaw * Mth.DEG_TO_RAD;
		// Demir golem yuruyusu: agir, yavas salinim.
		float swing = limbSwing * 0.6662F;
		this.rightLeg.xRot = 1.5F * triangleWave(limbSwing, 13.0F) * limbSwingAmount;
		this.leftLeg.xRot = -1.5F * triangleWave(limbSwing, 13.0F) * limbSwingAmount;
		if (golem.isAggressive()) {
			this.rightArm.xRot = -1.6F + 0.05F * Mth.cos(ageInTicks * 0.3F);
			this.leftArm.xRot = -1.6F - 0.05F * Mth.cos(ageInTicks * 0.3F);
		} else {
			this.rightArm.xRot = -0.2F * Mth.cos(swing) * limbSwingAmount - 0.05F;
			this.leftArm.xRot = 0.2F * Mth.cos(swing) * limbSwingAmount - 0.05F;
		}
		float flap = Mth.sin(ageInTicks * 0.12F) * 0.1F + limbSwingAmount * 0.15F;
		this.rightWing.yRot = 0.35F + flap;
		this.leftWing.yRot = -0.35F - flap;
		this.halo.yRot = ageInTicks * 0.04F;
		this.halo.y = -27.0F + Mth.sin(ageInTicks * 0.1F) * 0.8F;
	}

	private static float triangleWave(float x, float period) {
		return (Math.abs(x % period - period * 0.5F) - period * 0.25F) / (period * 0.25F);
	}

	@Override
	public void renderToBuffer(PoseStack poseStack, VertexConsumer buffer, int packedLight, int packedOverlay, int color) {
		this.root.render(poseStack, buffer, packedLight, packedOverlay, color);
	}
}
