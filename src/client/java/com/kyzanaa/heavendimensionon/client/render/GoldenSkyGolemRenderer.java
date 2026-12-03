package com.kyzanaa.heavendimensionon.client.render;

import com.kyzanaa.heavendimensionon.HeavenDimension;
import com.kyzanaa.heavendimensionon.client.model.GoldenSkyGolemModel;
import com.kyzanaa.heavendimensionon.entity.GoldenSkyGolemEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;

public class GoldenSkyGolemRenderer extends MobRenderer<GoldenSkyGolemEntity, GoldenSkyGolemModel> {
	private static final ResourceLocation TEXTURE = HeavenDimension.id("textures/entity/golden_sky_golem.png");

	public GoldenSkyGolemRenderer(EntityRendererProvider.Context context) {
		super(context, new GoldenSkyGolemModel(context.bakeLayer(GoldenSkyGolemModel.LAYER)), 0.7F);
	}

	@Override
	public ResourceLocation getTextureLocation(GoldenSkyGolemEntity entity) {
		return TEXTURE;
	}
}
