package com.kyzanaa.heavendimensionon.world.structure;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;

/**
 * Baskent adasinin tohuma bagli, belirlenimci sekli: ~135 blok capli yuvarlak plato (kule alaninda ve dis
 * suru seridinde duz, aradaki avluda +-2 blok dogal oynama) ve altinda koni govde + ortada derin sivri kaya +
 * cevresinde farkli boylarda sarkitlar. Dis surun kapi acilari da burada belirlenir.
 * Tum fonksiyonlar (dx, dz) = ada merkezine gore yatay ofset uzerinden durumsuz calisir.
 */
public final class CapitalIslandShape {
	/** Platonun tamamen duz kalacagi yaricap (ana kule + uydu kuleler + koprular). */
	public static final int FLAT_RADIUS = 30;
	/** Dis suru seridinin kenardan itibaren duz tutulan genisligi. */
	public static final int RIM_FLAT_BAND = 12;

	private record Stalactite(double x, double z, double radius, double length) {}

	private final double p1, p2, p3, p4, gate0;
	private final long seed;
	private final List<Stalactite> stalactites = new ArrayList<>();

	public CapitalIslandShape(long seed) {
		this.seed = seed;
		RandomSource rng = RandomSource.create(seed ^ 0x2545F4914F6CDD1DL);
		this.p1 = rng.nextDouble() * Math.PI * 2;
		this.p2 = rng.nextDouble() * Math.PI * 2;
		this.p3 = rng.nextDouble() * Math.PI * 2;
		this.p4 = rng.nextDouble() * Math.PI * 2;
		this.gate0 = rng.nextDouble() * Math.PI / 2;
		int count = 14 + rng.nextInt(6);
		for (int i = 0; i < count; i++) {
			double ang = rng.nextDouble() * Math.PI * 2;
			double dist = 14 + rng.nextDouble() * 34;
			double radius = 4 + rng.nextDouble() * 5;
			double length = 16 + rng.nextDouble() * 24;
			this.stalactites.add(new Stalactite(Math.cos(ang) * dist, Math.sin(ang) * dist, radius, length));
		}
	}

	/** Verilen acida ada kenar yaricapi (~61-69 -> capi ~122-138). */
	public double edgeRadius(double angle) {
		return 65 + 2.7 * Math.sin(3 * angle + this.p1) + 1.5 * Math.sin(5 * angle + this.p2);
	}

	/** Plato yuzeyinin topY'ye gore sapmasi: kule alaninda ve sur seridinde 0, avluda en fazla +-2. */
	public int surfaceOffset(int dx, int dz) {
		double r = Math.hypot(dx, dz);
		double edge = this.edgeRadius(Math.atan2(dz, dx));
		double w = Mth.clamp((r - FLAT_RADIUS) / 10.0, 0.0, 1.0) * Mth.clamp((edge - RIM_FLAT_BAND - r) / 6.0, 0.0, 1.0);
		if (w <= 0) return 0;
		double n = Math.sin(dx * 0.11 + this.p3) * Math.sin(dz * 0.13 + this.p4) + 0.5 * Math.sin((dx + dz) * 0.05 + this.p1);
		return Mth.clamp((int) Math.round(n * 1.5 * w), -2, 2);
	}

	/** Plato yuzeyinin altindaki kaya govdesinin derinligi (topY'den asagi); ada disinda -1. */
	public int depth(int dx, int dz) {
		double r = Math.hypot(dx, dz);
		double edge = this.edgeRadius(Math.atan2(dz, dx));
		if (r > edge) return -1;
		double t = r / edge;
		double depth = 3 + 24 * Math.pow(1 - t, 1.2);
		if (r < 22) depth = Math.max(depth, 85 * Math.pow(1 - r / 22, 1.1));
		for (Stalactite s : this.stalactites) {
			double d = Math.hypot(dx - s.x, dz - s.z);
			if (d < s.radius) depth = Math.max(depth, s.length * Math.pow(1 - d / s.radius, 1.2));
		}
		int result = (int) Math.round(depth);
		if (result > 6) result += (int) (this.hash(dx, 0, dz) % 3L) - 1;
		return Math.max(result, 3);
	}

	/** k. kapinin (0..3) merkez acisi (radyan); gateDistance ile ayni tanim. */
	public double gateAngle(int k) {
		return this.gate0 + k * Math.PI / 2;
	}

	/** Dort kapidan en yakinina yay uzunlugu cinsinden mesafe (blok). */
	public double gateDistance(double theta, double r) {
		double best = Math.PI;
		for (int k = 0; k < 4; k++) {
			double d = Math.abs(Mth.wrapDegrees((float) Math.toDegrees(theta - (this.gate0 + k * Math.PI / 2)))) * Math.PI / 180.0;
			best = Math.min(best, d);
		}
		return best * r;
	}

	/** 0..99 arasi belirlenimci zar (sur tugla karisimi icin). */
	public int roll(int x, int y, int z) {
		return (int) (this.hash(x, y, z) % 100L);
	}

	private long hash(int x, int y, int z) {
		long h = this.seed ^ ((long) x * 0x9E3779B97F4A7C15L) ^ ((long) y * 0xC2B2AE3D27D4EB4FL) ^ ((long) z * 0x165667B19E3779F9L);
		h ^= h >>> 31;
		h *= 0xBF58476D1CE4E5B9L;
		h ^= h >>> 29;
		return h >>> 33;
	}
}
