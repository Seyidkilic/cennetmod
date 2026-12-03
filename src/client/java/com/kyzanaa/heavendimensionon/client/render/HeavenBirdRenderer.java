package com.kyzanaa.heavendimensionon.client.render;

import com.kyzanaa.heavendimensionon.HeavenDimension;
import com.kyzanaa.heavendimensionon.client.model.HeavenBirdModel;
import com.kyzanaa.heavendimensionon.entity.HeavenBirdEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

public class HeavenBirdRenderer extends MobRenderer<HeavenBirdEntity, HeavenBirdModel> {
	private static final ResourceLocation TEXTURE = HeavenDimension.id("textures/entity/heaven_bird.png");

	public HeavenBirdRenderer(EntityRendererProvider.Context context) {
		super(context, new HeavenBirdModel(context.bakeLayer(HeavenBirdModel.LAYER)), 0.3F);
	}

	@Override
	public ResourceLocation getTextureLocation(HeavenBirdEntity entity) {
		return TEXTURE;
	}

	/** Papagandaki gibi kanat carpma acisi (ucarken buyur). */
	@Override
	protected float getBob(HeavenBirdEntity bird, float partialTick) {
		float flap = Mth.lerp(partialTick, bird.oFlap, bird.flap);
		float speed = Mth.lerp(partialTick, bird.oFlapSpeed, bird.flapSpeed);
		return (Mth.sin(flap) + 1.0F) * speed;
	}
}
