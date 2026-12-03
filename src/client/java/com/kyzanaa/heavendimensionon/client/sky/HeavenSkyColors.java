package com.kyzanaa.heavendimensionon.client.sky;

import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

/** Cennet gokyuzunun yuksekliga (Y) bagli renk gecisi: alt: acik gok mavisi/turkuaz, ust: pastel safak pembesi. */
public final class HeavenSkyColors {
	private HeavenSkyColors() {}

	/** Gecis bu Y'de baslar (tamamen mavi) ... */
	public static final double BLUE_Y = 90.0D;
	/** ... ve bu Y'de biter (tamamen pembe). */
	public static final double PINK_Y = 210.0D;

	// Alt seviye: ufuk = biyom sis rengi (0xCDF5FF), tepe = ferah gok mavisi.
	private static final Vec3 LOW_HORIZON = new Vec3(0.804D, 0.961D, 1.0D);
	private static final Vec3 LOW_ZENITH = new Vec3(0.36D, 0.66D, 0.98D);
	// Ust seviye: safak pembesi ufuk, pastel pembe tepe.
	private static final Vec3 HIGH_HORIZON = new Vec3(1.0D, 0.80D, 0.87D);
	private static final Vec3 HIGH_ZENITH = new Vec3(0.93D, 0.62D, 0.86D);

	/** 0 = mavi, 1 = pembe; yumusak (smoothstep) gecis. */
	public static float pinkFactor(double y) {
		float t = (float) Mth.clamp((y - BLUE_Y) / (PINK_Y - BLUE_Y), 0.0D, 1.0D);
		return t * t * (3.0F - 2.0F * t);
	}

	public static Vec3 horizon(float pink) {
		return lerp(LOW_HORIZON, HIGH_HORIZON, pink);
	}

	public static Vec3 zenith(float pink) {
		return lerp(LOW_ZENITH, HIGH_ZENITH, pink);
	}

	public static Vec3 lerp(Vec3 a, Vec3 b, float t) {
		return new Vec3(Mth.lerp(t, a.x, b.x), Mth.lerp(t, a.y, b.y), Mth.lerp(t, a.z, b.z));
	}
}
