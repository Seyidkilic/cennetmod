package com.kyzanaa.heavendimensionon.client.render;

import com.kyzanaa.heavendimensionon.HeavenDimension;
import com.kyzanaa.heavendimensionon.client.model.CloudSheepModel;
import com.kyzanaa.heavendimensionon.entity.CloudSheepEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;

public class CloudSheepRenderer extends MobRenderer<CloudSheepEntity, CloudSheepModel> {
	private static final ResourceLocation TEXTURE = HeavenDimension.id("textures/entity/cloud_sheep.png");

	public CloudSheepRenderer(EntityRendererProvider.Context context) {
		super(context, new CloudSheepModel(context.bakeLayer(CloudSheepModel.LAYER)), 0.7F);
	}

	@Override
	public ResourceLocation getTextureLocation(CloudSheepEntity entity) {
		return TEXTURE;
	}

	@Override
	protected void scale(CloudSheepEntity entity, PoseStack poseStack, float partialTick) {
		if (entity.isBaby()) {
			poseStack.scale(0.5F, 0.5F, 0.5F);
		}
	}
}
