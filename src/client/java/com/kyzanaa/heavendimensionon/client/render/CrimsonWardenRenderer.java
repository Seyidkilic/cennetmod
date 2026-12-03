package com.kyzanaa.heavendimensionon.client.render;

import com.kyzanaa.heavendimensionon.HeavenDimension;
import com.kyzanaa.heavendimensionon.client.model.CrimsonWardenModel;
import com.kyzanaa.heavendimensionon.entity.CrimsonWardenEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;

public class CrimsonWardenRenderer extends MobRenderer<CrimsonWardenEntity, CrimsonWardenModel> {
	private static final ResourceLocation TEXTURE = HeavenDimension.id("textures/entity/crimson_warden.png");

	public CrimsonWardenRenderer(EntityRendererProvider.Context context) {
		super(context, new CrimsonWardenModel(context.bakeLayer(CrimsonWardenModel.LAYER)), 1.1F);
	}

	@Override
	public ResourceLocation getTextureLocation(CrimsonWardenEntity entity) {
		return TEXTURE;
	}
}
