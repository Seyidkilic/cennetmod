package com.kyzanaa.heavendimensionon.world.structure;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.util.RandomSource;

/**
 * Saturn halkasi: baskent adasini saran, ayni yukseklikte yuzen halka ada (ic ~103, dis ~130 blok yaricap).
 * Tohuma bagli, durumsuz: tum fonksiyonlar (dx, dz) = baskent merkezine gore yatay ofset uzerinden calisir.
 */
public final class SaturnRingShape {
	public static final int INNER = 103;
	public static final int OUTER = 130;

	private record Stalactite(double x, double z, double radius, double length) {}

	private final double p1, p2, p3, p4;
	private final long seed;
	private final List<Stalactite> stalactites = new ArrayList<>();

	public SaturnRingShape(long seed) {
		this.seed = seed;
		RandomSource rng = RandomSource.create(seed ^ 0x5A7E2216B3C9D1F7L);
		this.p1 = rng.nextDouble() * Math.PI * 2;
		this.p2 = rng.nextDouble() * Math.PI * 2;
		this.p3 = rng.nextDouble() * Math.PI * 2;
		this.p4 = rng.nextDouble() * Math.PI * 2;
		int count = 40 + rng.nextInt(10);
		for (int i = 0; i < count; i++) {
			double ang = (i + rng.nextDouble() * 0.8) * Math.PI * 2 / count;
			double dist = INNER + (OUTER - INNER) * (0.25 + rng.nextDouble() * 0.5);
			this.stalactites.add(new Stalactite(Math.cos(ang) * dist, Math.sin(ang) * dist,
					3 + rng.nextDouble() * 3, 10 + rng.nextDouble() * 16));
		}
	}

	/** Verilen acida halkanin ic kenar yaricapi (~101.5-105.5). */
	public double innerRadius(double angle) {
		return INNER + 1.5 * Math.sin(2 * angle + this.p1) + 1.0 * Math.sin(5 * angle + this.p2);
	}

	/** Verilen acida halkanin dis kenar yaricapi (~127.5-132.5). */
	public double outerRadius(double angle) {
		return OUTER + 1.5 * Math.sin(3 * angle + this.p3) + 1.0 * Math.sin(7 * angle + this.p4);
	}

	/** Halka yuzeyinin (topY) altindaki govde derinligi; halka disinda -1. */
	public int depth(int dx, int dz) {
		double r = Math.hypot(dx, dz);
		double angle = Math.atan2(dz, dx);
		double in = this.innerRadius(angle), out = this.outerRadius(angle);
		if (r < in || r > out) return -1;
		double t = (r - in) / (out - in);
		double depth = 4 + 10 * Math.sin(Math.PI * t);
		for (Stalactite s : this.stalactites) {
			double d = Math.hypot(dx - s.x, dz - s.z);
			if (d < s.radius) depth = Math.max(depth, s.length * Math.pow(1 - d / s.radius, 1.2));
		}
		int result = (int) Math.round(depth);
		if (result > 8) result += (int) (this.hash(dx, 0, dz) % 3L) - 1;
		return Math.max(result, 4);
	}

	/** 0..99 arasi belirlenimci zar (tugla karisimi icin). */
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
