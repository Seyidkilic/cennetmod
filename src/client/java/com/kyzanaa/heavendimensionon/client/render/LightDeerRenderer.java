package com.kyzanaa.heavendimensionon.client.render;

import com.kyzanaa.heavendimensionon.HeavenDimension;
import com.kyzanaa.heavendimensionon.client.model.LightDeerModel;
import com.kyzanaa.heavendimensionon.entity.LightDeerEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;

public class LightDeerRenderer extends MobRenderer<LightDeerEntity, LightDeerModel> {
	private static final ResourceLocation TEXTURE = HeavenDimension.id("textures/entity/light_deer.png");

	public LightDeerRenderer(EntityRendererProvider.Context context) {
		super(context, new LightDeerModel(context.bakeLayer(LightDeerModel.LAYER)), 0.6F);
	}

	@Override
	public ResourceLocation getTextureLocation(LightDeerEntity entity) {
		return TEXTURE;
	}

	@Override
	protected void scale(LightDeerEntity entity, PoseStack poseStack, float partialTick) {
		if (entity.isBaby()) {
			poseStack.scale(0.5F, 0.5F, 0.5F);
		}
	}
}
