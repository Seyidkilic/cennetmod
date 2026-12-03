package com.kyzanaa.heavendimensionon.client.model;

import com.kyzanaa.heavendimensionon.HeavenDimension;
import com.kyzanaa.heavendimensionon.entity.CloudSheepEntity;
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
 * Bulut Koyunu: tamamen kubik (dik acili) parcalardan olusan ozel model.
 * Kabarik yun govdesi + uzerinde bulut topaklari, blok kafa ve yanlardan one kivrilan
 * basamakli altin boynuzlar. Doku: 64x64, 1 piksel = 1/16 blok.
 */
public class CloudSheepModel extends EntityModel<CloudSheepEntity> {
	public static final ModelLayerLocation LAYER = new ModelLayerLocation(HeavenDimension.id("cloud_sheep"), "main");

	private final ModelPart root;
	private final ModelPart head;
	private final ModelPart wool;
	private final ModelPart tail;
	private final ModelPart rightHindLeg;
	private final ModelPart leftHindLeg;
	private final ModelPart rightFrontLeg;
	private final ModelPart leftFrontLeg;

	public CloudSheepModel(ModelPart root) {
		this.root = root;
		this.head = root.getChild("head");
		this.tail = root.getChild("tail");
		this.wool = root.getChild("body").getChild("wool");
		this.rightHindLeg = root.getChild("right_hind_leg");
		this.leftHindLeg = root.getChild("left_hind_leg");
		this.rightFrontLeg = root.getChild("right_front_leg");
		this.leftFrontLeg = root.getChild("left_front_leg");
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition mesh = new MeshDefinition();
		PartDefinition root = mesh.getRoot();

		// Govde: ici bos tasiyici, altinda "skin" (kirkilinca gorunur) ve "wool" (kabarik yun).
		PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create(), PartPose.offset(0.0F, 12.0F, 1.0F));
		body.addOrReplaceChild("skin", CubeListBuilder.create().texOffs(0, 26).addBox(-4.0F, -4.0F, -7.0F, 8.0F, 8.0F, 14.0F), PartPose.ZERO);
		PartDefinition wool = body.addOrReplaceChild("wool", CubeListBuilder.create().texOffs(0, 0).addBox(-5.0F, -5.0F, -8.0F, 10.0F, 10.0F, 16.0F), PartPose.ZERO);
		wool.addOrReplaceChild("lump_a", CubeListBuilder.create().texOffs(44, 35).addBox(-4.0F, -7.0F, -6.0F, 5.0F, 2.0F, 5.0F), PartPose.ZERO);
		wool.addOrReplaceChild("lump_b", CubeListBuilder.create().texOffs(44, 42).addBox(0.0F, -8.0F, -1.0F, 5.0F, 3.0F, 5.0F), PartPose.ZERO);
		wool.addOrReplaceChild("lump_c", CubeListBuilder.create().texOffs(44, 50).addBox(-3.0F, -7.0F, 4.0F, 5.0F, 2.0F, 4.0F), PartPose.ZERO);

		// Kafa + kulaklar + burun + basamakli kivrik boynuzlar (sol = +x, sag = -x).
		PartDefinition head = root.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 48).addBox(-3.0F, -4.0F, -6.0F, 6.0F, 6.0F, 6.0F), PartPose.offset(0.0F, 10.0F, -7.0F));
		head.addOrReplaceChild("snout", CubeListBuilder.create().texOffs(52, 0).addBox(-2.0F, -1.0F, -8.0F, 4.0F, 3.0F, 2.0F), PartPose.ZERO);
		head.addOrReplaceChild("left_ear", CubeListBuilder.create().texOffs(52, 25).addBox(3.0F, -3.0F, -2.0F, 3.0F, 1.0F, 2.0F), PartPose.ZERO);
		head.addOrReplaceChild("right_ear", CubeListBuilder.create().texOffs(52, 25).addBox(-6.0F, -3.0F, -2.0F, 3.0F, 1.0F, 2.0F), PartPose.ZERO);
		head.addOrReplaceChild("left_horn_1", CubeListBuilder.create().texOffs(52, 5).addBox(3.0F, -4.0F, -3.0F, 2.0F, 2.0F, 3.0F), PartPose.ZERO);
		head.addOrReplaceChild("left_horn_2", CubeListBuilder.create().texOffs(44, 28).addBox(5.0F, -4.0F, -3.0F, 2.0F, 4.0F, 3.0F), PartPose.ZERO);
		head.addOrReplaceChild("left_horn_3", CubeListBuilder.create().texOffs(52, 10).addBox(4.0F, -1.0F, -5.0F, 2.0F, 2.0F, 3.0F), PartPose.ZERO);
		head.addOrReplaceChild("left_horn_4", CubeListBuilder.create().texOffs(52, 15).addBox(3.0F, 0.0F, -7.0F, 2.0F, 2.0F, 3.0F), PartPose.ZERO);
		head.addOrReplaceChild("right_horn_1", CubeListBuilder.create().texOffs(52, 5).addBox(-5.0F, -4.0F, -3.0F, 2.0F, 2.0F, 3.0F), PartPose.ZERO);
		head.addOrReplaceChild("right_horn_2", CubeListBuilder.create().texOffs(44, 28).addBox(-7.0F, -4.0F, -3.0F, 2.0F, 4.0F, 3.0F), PartPose.ZERO);
		head.addOrReplaceChild("right_horn_3", CubeListBuilder.create().texOffs(52, 10).addBox(-6.0F, -1.0F, -5.0F, 2.0F, 2.0F, 3.0F), PartPose.ZERO);
		head.addOrReplaceChild("right_horn_4", CubeListBuilder.create().texOffs(52, 15).addBox(-5.0F, 0.0F, -7.0F, 2.0F, 2.0F, 3.0F), PartPose.ZERO);

		// Bacaklar (dort tanesi ayni doku bolgesini paylasir).
		CubeListBuilder leg = CubeListBuilder.create().texOffs(24, 48).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 7.0F, 3.0F);
		root.addOrReplaceChild("right_hind_leg", leg, PartPose.offset(-3.5F, 17.0F, 7.0F));
		root.addOrReplaceChild("left_hind_leg", leg, PartPose.offset(3.5F, 17.0F, 7.0F));
		root.addOrReplaceChild("right_front_leg", leg, PartPose.offset(-3.5F, 17.0F, -5.0F));
		root.addOrReplaceChild("left_front_leg", leg, PartPose.offset(3.5F, 17.0F, -5.0F));

		// Kuyruk: kucuk bulut topagi.
		root.addOrReplaceChild("tail", CubeListBuilder.create().texOffs(52, 20).addBox(-1.5F, 0.0F, 0.0F, 3.0F, 3.0F, 2.0F), PartPose.offset(0.0F, 9.0F, 9.0F));

		return LayerDefinition.create(mesh, 64, 64);
	}

	@Override
	public void prepareMobModel(CloudSheepEntity sheep, float limbSwing, float limbSwingAmount, float partialTick) {
		// Kirkilmis koyunda yun ve bulut topaklari gizlenir.
		this.wool.visible = !sheep.isSheared();
	}

	@Override
	public void setupAnim(CloudSheepEntity sheep, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
		this.head.xRot = headPitch * Mth.DEG_TO_RAD;
		this.head.yRot = netHeadYaw * Mth.DEG_TO_RAD;
		float swing = limbSwing * 0.6662F;
		this.rightHindLeg.xRot = Mth.cos(swing) * 1.4F * limbSwingAmount;
		this.leftHindLeg.xRot = Mth.cos(swing + Mth.PI) * 1.4F * limbSwingAmount;
		this.rightFrontLeg.xRot = Mth.cos(swing + Mth.PI) * 1.4F * limbSwingAmount;
		this.leftFrontLeg.xRot = Mth.cos(swing) * 1.4F * limbSwingAmount;
		this.tail.yRot = Mth.cos(ageInTicks * 0.1F) * 0.15F;
	}

	@Override
	public void renderToBuffer(PoseStack poseStack, VertexConsumer buffer, int packedLight, int packedOverlay, int color) {
		this.root.render(poseStack, buffer, packedLight, packedOverlay, color);
	}
}
