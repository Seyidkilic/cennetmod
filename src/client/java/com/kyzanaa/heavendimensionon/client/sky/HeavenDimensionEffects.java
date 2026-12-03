package com.kyzanaa.heavendimensionon.client.sky;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.DimensionSpecialEffects;
import net.minecraft.world.phys.Vec3;

/** heavendimension:heaven etkileri: oyuncu yuksekligine gore mavi -> pembe gecen sis (ufuk) rengi. */
public class HeavenDimensionEffects extends DimensionSpecialEffects {
	public HeavenDimensionEffects() {
		// bulut yuksekligi, zemin var, normal gokyuzu, parlak isik haritasi yok, sabit ortam isigi yok
		super(192.0F, true, SkyType.NORMAL, false, false);
	}

	@Override
	public Vec3 getBrightnessDependentFogColor(Vec3 fogColor, float brightness) {
		Minecraft mc = Minecraft.getInstance();
		double y = mc.gameRenderer.getMainCamera().getPosition().y;
		float pink = HeavenSkyColors.pinkFactor(y);
		// Biyomun sis rengini ufuk rengine dogru kaydir (pembe oranina gore).
		return HeavenSkyColors.lerp(fogColor, HeavenSkyColors.horizon(pink), pink);
	}

	@Override
	public boolean isFoggyAt(int x, int z) {
		return false;
	}
}
