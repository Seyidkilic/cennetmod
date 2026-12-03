package com.kyzanaa.heavendimensionon.client.model;

import com.kyzanaa.heavendimensionon.HeavenDimension;
import com.kyzanaa.heavendimensionon.entity.LightDeerEntity;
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
 * Isik Geyigi: ince blok bacakli, dikdortgen prizma govdeli, kisa kuyruklu; basinda iki yana
 * acilan basamakli/catalli altin boynuzlar. Doku: 64x64, 1 piksel = 1/16 blok.
 */
public class LightDeerModel extends EntityModel<LightDeerEntity> {
	public static final ModelLayerLocation LAYER = new ModelLayerLocation(HeavenDimension.id("light_deer"), "main");

	private final ModelPart root;
	private final ModelPart head;
	private final ModelPart tail;
	private final ModelPart rightHindLeg;
	private final ModelPart leftHindLeg;
	private final ModelPart rightFrontLeg;
	private final ModelPart leftFrontLeg;

	public LightDeerModel(ModelPart root) {
		this.root = root;
		this.head = root.getChild("head");
		this.tail = root.getChild("tail");
		this.rightHindLeg = root.getChild("right_hind_leg");
		this.leftHindLeg = root.getChild("left_hind_leg");
		this.rightFrontLeg = root.getChild("right_front_leg");
		this.leftFrontLeg = root.getChild("left_front_leg");
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition mesh = new MeshDefinition();
		PartDefinition root = mesh.getRoot();

		root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 0).addBox(-3.0F, -4.0F, -7.0F, 6.0F, 7.0F, 14.0F), PartPose.offset(0.0F, 13.0F, 0.0F));
		root.addOrReplaceChild("neck", CubeListBuilder.create().texOffs(0, 21).addBox(-2.0F, -9.0F, -2.0F, 4.0F, 9.0F, 4.0F), PartPose.offset(0.0F, 13.0F, -6.0F));

		PartDefinition head = root.addOrReplaceChild("head", CubeListBuilder.create().texOffs(16, 21).addBox(-2.5F, -3.0F, -4.0F, 5.0F, 5.0F, 5.0F), PartPose.offset(0.0F, 6.0F, -7.0F));
		head.addOrReplaceChild("snout", CubeListBuilder.create().texOffs(16, 31).addBox(-1.5F, 0.0F, -8.0F, 3.0F, 2.0F, 4.0F), PartPose.ZERO);
		head.addOrReplaceChild("left_ear", CubeListBuilder.create().texOffs(40, 10).addBox(2.5F, -4.0F, 0.0F, 2.0F, 3.0F, 1.0F), PartPose.ZERO);
		head.addOrReplaceChild("right_ear", CubeListBuilder.create().texOffs(40, 10).addBox(-4.5F, -4.0F, 0.0F, 2.0F, 3.0F, 1.0F), PartPose.ZERO);
		// Sol boynuz (+x): basamak basamak disa ve yukari, one dogru catal.
		head.addOrReplaceChild("left_antler_1", CubeListBuilder.create().texOffs(48, 6).addBox(1.0F, -6.0F, -1.0F, 2.0F, 3.0F, 2.0F), PartPose.ZERO);
		head.addOrReplaceChild("left_antler_2", CubeListBuilder.create().texOffs(48, 11).addBox(2.0F, -9.0F, -1.0F, 2.0F, 3.0F, 2.0F), PartPose.ZERO);
		head.addOrReplaceChild("left_antler_3", CubeListBuilder.create().texOffs(48, 16).addBox(3.0F, -12.0F, -1.0F, 2.0F, 3.0F, 2.0F), PartPose.ZERO);
		head.addOrReplaceChild("left_antler_fork", CubeListBuilder.create().texOffs(40, 22).addBox(2.0F, -9.0F, -4.0F, 2.0F, 2.0F, 3.0F), PartPose.ZERO);
		head.addOrReplaceChild("left_antler_tip", CubeListBuilder.create().texOffs(50, 22).addBox(1.0F, -13.0F, -1.0F, 2.0F, 2.0F, 2.0F), PartPose.ZERO);
		// Sag boynuz (-x): sol boynuzun aynasi.
		head.addOrReplaceChild("right_antler_1", CubeListBuilder.create().texOffs(48, 6).addBox(-3.0F, -6.0F, -1.0F, 2.0F, 3.0F, 2.0F), PartPose.ZERO);
		head.addOrReplaceChild("right_antler_2", CubeListBuilder.create().texOffs(48, 11).addBox(-4.0F, -9.0F, -1.0F, 2.0F, 3.0F, 2.0F), PartPose.ZERO);
		head.addOrReplaceChild("right_antler_3", CubeListBuilder.create().texOffs(48, 16).addBox(-5.0F, -12.0F, -1.0F, 2.0F, 3.0F, 2.0F), PartPose.ZERO);
		head.addOrReplaceChild("right_antler_fork", CubeListBuilder.create().texOffs(40, 22).addBox(-4.0F, -9.0F, -4.0F, 2.0F, 2.0F, 3.0F), PartPose.ZERO);
		head.addOrReplaceChild("right_antler_tip", CubeListBuilder.create().texOffs(50, 22).addBox(-3.0F, -13.0F, -1.0F, 2.0F, 2.0F, 2.0F), PartPose.ZERO);

		// Ince bacaklar (dortu ayni doku bolgesini paylasir).
		CubeListBuilder leg = CubeListBuilder.create().texOffs(40, 0).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 8.0F, 2.0F);
		root.addOrReplaceChild("right_hind_leg", leg, PartPose.offset(-2.0F, 16.0F, 5.0F));
		root.addOrReplaceChild("left_hind_leg", leg, PartPose.offset(2.0F, 16.0F, 5.0F));
		root.addOrReplaceChild("right_front_leg", leg, PartPose.offset(-2.0F, 16.0F, -5.0F));
		root.addOrReplaceChild("left_front_leg", leg, PartPose.offset(2.0F, 16.0F, -5.0F));

		root.addOrReplaceChild("tail", CubeListBuilder.create().texOffs(48, 0).addBox(-1.0F, 0.0F, 0.0F, 2.0F, 4.0F, 2.0F), PartPose.offset(0.0F, 10.0F, 7.0F));

		return LayerDefinition.create(mesh, 64, 64);
	}

	@Override
	public void setupAnim(LightDeerEntity deer, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
		this.head.xRot = headPitch * Mth.DEG_TO_RAD;
		this.head.yRot = netHeadYaw * Mth.DEG_TO_RAD;
		float swing = limbSwing * 0.6662F;
		this.rightHindLeg.xRot = Mth.cos(swing) * 1.4F * limbSwingAmount;
		this.leftHindLeg.xRot = Mth.cos(swing + Mth.PI) * 1.4F * limbSwingAmount;
		this.rightFrontLeg.xRot = Mth.cos(swing + Mth.PI) * 1.4F * limbSwingAmount;
		this.leftFrontLeg.xRot = Mth.cos(swing) * 1.4F * limbSwingAmount;
		this.tail.yRot = Mth.cos(ageInTicks * 0.15F) * 0.2F;
	}

	@Override
	public void renderToBuffer(PoseStack poseStack, VertexConsumer buffer, int packedLight, int packedOverlay, int color) {
		this.root.render(poseStack, buffer, packedLight, packedOverlay, color);
	}
}
