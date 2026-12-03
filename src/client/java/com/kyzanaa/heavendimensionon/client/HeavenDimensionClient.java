package com.kyzanaa.heavendimensionon.client;

import com.kyzanaa.heavendimensionon.HeavenDimension;
import com.kyzanaa.heavendimensionon.ModDimensions;
import com.kyzanaa.heavendimensionon.block.ModBlocks;
import com.kyzanaa.heavendimensionon.client.sky.HeavenDimensionEffects;
import com.kyzanaa.heavendimensionon.client.sky.HeavenSkyRenderer;
import net.fabricmc.fabric.api.client.rendering.v1.DimensionRenderingRegistry;
import com.kyzanaa.heavendimensionon.client.model.CloudSheepModel;
import com.kyzanaa.heavendimensionon.client.model.CrimsonWardenModel;
import com.kyzanaa.heavendimensionon.client.model.GoldenSkyGolemModel;
import com.kyzanaa.heavendimensionon.client.render.CrimsonWardenRenderer;
import com.kyzanaa.heavendimensionon.client.render.GoldenSkyGolemRenderer;
import com.kyzanaa.heavendimensionon.client.model.HeavenBirdModel;
import com.kyzanaa.heavendimensionon.client.model.LightDeerModel;
import com.kyzanaa.heavendimensionon.client.render.CloudSheepRenderer;
import com.kyzanaa.heavendimensionon.client.render.HeavenBirdRenderer;
import com.kyzanaa.heavendimensionon.client.render.LightDeerRenderer;
import com.kyzanaa.heavendimensionon.client.render.TurquoiseBoatRenderer;
import net.minecraft.client.model.BoatModel;
import net.minecraft.client.model.ChestBoatModel;
import com.kyzanaa.heavendimensionon.entity.ModEntities;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.blockrenderlayer.v1.BlockRenderLayerMap;
import net.fabricmc.fabric.api.client.rendering.v1.EntityModelLayerRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.ThrownItemRenderer;

public class HeavenDimensionClient implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		// Cennet gokyuzu: yukseklige bagli mavi->pembe gradyan, gunes ve gokkusagi; sis rengi ayni gecisi izler.
		DimensionRenderingRegistry.registerDimensionEffects(HeavenDimension.id("heaven"), new HeavenDimensionEffects());
		HeavenSkyRenderer.register(ModDimensions.HEAVEN);

		// Yapraklar: delikli (cutout) doku, bulut ve portal: yari saydam doku, fidan: cutout.
		BlockRenderLayerMap.INSTANCE.putBlock(ModBlocks.HEAVEN_LEAVES, RenderType.cutoutMipped());
		BlockRenderLayerMap.INSTANCE.putBlock(ModBlocks.CLOUD_BLOCK, RenderType.translucent());
		BlockRenderLayerMap.INSTANCE.putBlock(ModBlocks.HEAVEN_PORTAL, RenderType.translucent());
		BlockRenderLayerMap.INSTANCE.putBlock(ModBlocks.TURQUOISE_SAPLING, RenderType.cutout());

		BlockRenderLayerMap.INSTANCE.putBlock(ModBlocks.TURQUOISE_DOOR, RenderType.cutout());
		BlockRenderLayerMap.INSTANCE.putBlock(ModBlocks.TURQUOISE_TRAPDOOR, RenderType.cutout());

		// Turkuaz tekneler: model katmanlari ve renderer'lar.
		EntityModelLayerRegistry.registerModelLayer(TurquoiseBoatRenderer.BOAT_LAYER, BoatModel::createBodyModel);
		EntityModelLayerRegistry.registerModelLayer(TurquoiseBoatRenderer.CHEST_BOAT_LAYER, ChestBoatModel::createBodyModel);
		EntityRendererRegistry.register(ModEntities.TURQUOISE_BOAT, ctx -> new TurquoiseBoatRenderer(ctx, false));
		EntityRendererRegistry.register(ModEntities.TURQUOISE_CHEST_BOAT, ctx -> new TurquoiseBoatRenderer(ctx, true));

		// Ozel kubik canli modelleri (once katmanlar, sonra renderer'lar).
		EntityModelLayerRegistry.registerModelLayer(CloudSheepModel.LAYER, CloudSheepModel::createBodyLayer);
		EntityModelLayerRegistry.registerModelLayer(HeavenBirdModel.LAYER, HeavenBirdModel::createBodyLayer);
		EntityModelLayerRegistry.registerModelLayer(LightDeerModel.LAYER, LightDeerModel::createBodyLayer);
		EntityRendererRegistry.register(ModEntities.CLOUD_SHEEP, CloudSheepRenderer::new);
		EntityRendererRegistry.register(ModEntities.HEAVEN_BIRD, HeavenBirdRenderer::new);
		EntityRendererRegistry.register(ModEntities.LIGHT_DEER, LightDeerRenderer::new);
		EntityRendererRegistry.register(ModEntities.CLOUD_BRIDGE_ORB, ThrownItemRenderer::new);

		// v1.1: kule boss'u ve altin golem.
		EntityModelLayerRegistry.registerModelLayer(CrimsonWardenModel.LAYER, CrimsonWardenModel::createBodyLayer);
		EntityModelLayerRegistry.registerModelLayer(GoldenSkyGolemModel.LAYER, GoldenSkyGolemModel::createBodyLayer);
		EntityRendererRegistry.register(ModEntities.CRIMSON_TOWER_BOSS, CrimsonWardenRenderer::new);
		EntityRendererRegistry.register(ModEntities.GOLDEN_SKY_GOLEM, GoldenSkyGolemRenderer::new);
	}
}
