package com.kyzanaa.heavendimensionon.world.structure;

import com.kyzanaa.heavendimensionon.block.ModBlocks;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.SlabType;

/**
 * Tohum degerine bagli, tamamen belirlenimci kule plani. Ayni (tohum, origin) her zaman ayni blok haritasini
 * ve ayni isaret konumlarini (lamba, kapi, spawner, sandik, boss) uretir; boylece parca (chunk) basina
 * yeniden hesaplanabilir ve aktivasyon aninda diskte tutulmasi gerekmez.
 * origin = merkez sutununun plato yuzeyindeki blogu (yerel y=0 = plato ust blogu).
 */
public final class CrimsonTowerPlan {
	public enum Shape { OCTAGON, CYLINDER, KEEP }
	public enum Roof { GOTHIC_CONE, WAR_TERRACE, ENERGY_DOME }

	public record SpawnerSpec(BlockPos pos, int floor) {}
	public record ChestSpec(BlockPos pos, Direction facing, boolean summit) {}

	/** Merkez sutunu etrafindaki 5x5 kare halkanin 16 hucresi (ardisik, bitisik). */
	private static final int[][] RING = {
			{-2, -2}, {-1, -2}, {0, -2}, {1, -2}, {2, -2}, {2, -1}, {2, 0}, {2, 1},
			{2, 2}, {1, 2}, {0, 2}, {-1, 2}, {-2, 2}, {-2, 1}, {-2, 0}, {-2, -1}};

	public final Map<Long, BlockState> blocks = new HashMap<>();
	public final List<BlockPos> lamps = new ArrayList<>();
	public final List<BlockPos> gates = new ArrayList<>();
	public final List<SpawnerSpec> spawners = new ArrayList<>();
	public final List<ChestSpec> chests = new ArrayList<>();
	public BlockPos corePos;
	public BlockPos bossPos;
	/** Golemlerin girmemesi gereken yaricap (tum kuleler + koprulerin kapladigi alan). */
	public int exclusionRadius;
	public Shape shape;
	public Roof roof;
	public int floors;
	public int floorHeight;

	private final long seed;
	private final BlockPos origin;
	private double maxExtent;

	private CrimsonTowerPlan(long seed, BlockPos origin) {
		this.seed = seed;
		this.origin = origin;
	}

	public static CrimsonTowerPlan create(long seed, BlockPos origin) {
		CrimsonTowerPlan plan = new CrimsonTowerPlan(seed, origin);
		plan.build();
		return plan;
	}

	/** Kat numarasina gore spawner canli turu. */
	public static EntityType<?> spawnerType(int floor) {
		return switch (floor % 5) {
			case 0 -> EntityType.ZOMBIE;
			case 1 -> EntityType.SKELETON;
			case 2 -> EntityType.HUSK;
			case 3 -> EntityType.BLAZE;
			default -> EntityType.WITHER_SKELETON;
		};
	}

	// ------------------------------------------------------------------------------------------ yardimcilar
	private static boolean inside(Shape sh, int r, int dx, int dz) {
		int ax = Math.abs(dx), az = Math.abs(dz);
		return switch (sh) {
			case OCTAGON -> Math.max(ax, az) <= r && ax + az <= Math.round(1.5F * r);
			case CYLINDER -> dx * dx + dz * dz <= r * r + r;
			case KEEP -> ax <= r && az <= r;
		};
	}

	private static boolean shell(Shape sh, int r, int dx, int dz) {
		return inside(sh, r, dx, dz) && !inside(sh, r - 1, dx, dz);
	}

	private BlockPos wp(int lx, int ly, int lz) {
		return this.origin.offset(lx, ly, lz);
	}

	private void set(int lx, int ly, int lz, BlockState state) {
		this.blocks.put(this.wp(lx, ly, lz).asLong(), state);
	}

	private static final BlockState AIR = Blocks.AIR.defaultBlockState();

	private int roll(int x, int y, int z) {
		long h = this.seed ^ ((long) x * 0x9E3779B97F4A7C15L) ^ ((long) y * 0xC2B2AE3D27D4EB4FL) ^ ((long) z * 0x165667B19E3779F9L);
		h ^= h >>> 31;
		h *= 0xBF58476D1CE4E5B9L;
		h ^= h >>> 29;
		return (int) ((h >>> 33) % 100L);
	}

	/** Duvar karisimi: ~%65 normal, %20 catlak, %10 asinmis, %5 oyma. */
	private BlockState brick(int x, int y, int z) {
		int r = this.roll(x, y, z);
		if (r < 65) return ModBlocks.CRIMSON_STONE_BRICKS.defaultBlockState();
		if (r < 85) return ModBlocks.CRACKED_CRIMSON_STONE_BRICKS.defaultBlockState();
		if (r < 95) return ModBlocks.WEATHERED_CRIMSON_STONE_BRICKS.defaultBlockState();
		return ModBlocks.CHISELED_CRIMSON_STONE_BRICKS.defaultBlockState();
	}

	private static BlockState slabBottom() {
		return ModBlocks.CRIMSON_STONE_BRICK_SLAB.defaultBlockState().setValue(SlabBlock.TYPE, SlabType.BOTTOM);
	}

	private static BlockState bars() {
		return Blocks.IRON_BARS.defaultBlockState()
				.setValue(BlockStateProperties.NORTH, true).setValue(BlockStateProperties.EAST, true)
				.setValue(BlockStateProperties.SOUTH, true).setValue(BlockStateProperties.WEST, true);
	}

	private void lamp(int lx, int ly, int lz) {
		this.set(lx, ly, lz, ModBlocks.CRIMSON_TOWER_LAMP.defaultBlockState());
		this.lamps.add(this.wp(lx, ly, lz));
	}

	/** Merkezden aciya dogru isin atar; ic bosluktan ilk cikilan (duvar) hucrenin inset kadar icindeki hucreyi verir. */
	private static int[] rayCell(Shape sh, int r, double ang, double inset) {
		double ux = Math.cos(ang), uz = Math.sin(ang);
		double d = 0;
		while (d < r + 4) {
			if (!inside(sh, r - 1, (int) Math.round(ux * d), (int) Math.round(uz * d))) break;
			d += 0.25;
		}
		double use = Math.max(0, d - inset);
		int x = (int) Math.round(ux * use), z = (int) Math.round(uz * use);
		if (inset == 0 ? !shell(sh, r, x, z) : !inside(sh, r - 1, x, z)) return null;
		return new int[] {x, z};
	}

	/** Yuruyus halkasinda (merdiven kuyusunun disinda, Chebyshev >= 3) gecerli bir ic hucre bulur. */
	private static int[] annulusCell(Shape sh, int r, double ang, double inset) {
		double[] jitter = {0, 0.15, -0.15, 0.3, -0.3, 0.45, -0.45};
		for (double j : jitter) {
			int[] c = rayCell(sh, r, ang + j, inset);
			if (c != null && Math.max(Math.abs(c[0]), Math.abs(c[1])) >= 3) return c;
		}
		return null;
	}

	// ------------------------------------------------------------------------------------------ ana plan
	private void build() {
		RandomSource rng = RandomSource.create(this.seed ^ 0x5DEECE66DL);
		this.shape = Shape.values()[rng.nextInt(3)];
		this.roof = Roof.values()[rng.nextInt(3)];
		this.floors = 3 + rng.nextInt(3);
		int targetHeight = 38 + rng.nextInt(27);
		this.floorHeight = Math.max(7, Math.round(targetHeight / (float) this.floors));
		int mainR = 7 + rng.nextInt(4);
		Direction door = Direction.Plane.HORIZONTAL.getRandomDirection(rng);

		int[] opts = {0, 2, 3};
		int satCount = opts[rng.nextInt(3)];
		List<Direction> free = new ArrayList<>();
		for (Direction d : Direction.Plane.HORIZONTAL) {
			if (d != door) free.add(d);
		}
		List<Direction> satDirs = new ArrayList<>();
		for (int i = 0; i < satCount; i++) satDirs.add(free.remove(rng.nextInt(free.size())));
		int satR = 5 + rng.nextInt(2);
		int satDist = mainR + satR + 5;

		this.maxExtent = mainR + 3;
		this.tower(0, 0, mainR, this.shape, this.floors, this.roof, true, door, satDirs);
		for (Direction d : satDirs) {
			int ox = d.getStepX() * satDist, oz = d.getStepZ() * satDist;
			this.tower(ox, oz, satR, this.shape, this.floors - 1, Roof.GOTHIC_CONE, false, d, List.of());
			this.corridor(d, mainR, satDist - satR);
			this.maxExtent = Math.max(this.maxExtent, satDist + satR + 2);
		}
		this.exclusionRadius = (int) Math.ceil(this.maxExtent) + 3;
	}

	private void tower(int ox, int oz, int r, Shape sh, int fl, Roof rf, boolean main, Direction door, List<Direction> satDirs) {
		int fh = this.floorHeight;
		int height = fl * fh;
		boolean deck = main && rf != Roof.GOTHIC_CONE;
		int lastFlight = deck ? fl - 1 : fl - 2;
		int ext = r + 2;

		// Duvarlar
		for (int ly = 0; ly < height; ly++) {
			for (int tx = -r - 1; tx <= r + 1; tx++) {
				for (int tz = -r - 1; tz <= r + 1; tz++) {
					if (shell(sh, r, tx, tz)) this.set(ox + tx, ly, oz + tz, this.brick(ox + tx, ly, oz + tz));
				}
			}
		}
		// Zeminler (kat 0 plato yuzeyinin yerine gecer; ust katlarda 5x5 merdiven kuyusu acik)
		for (int i = 0; i <= (deck ? fl : fl - 1); i++) {
			int ly = i * fh;
			for (int tx = -r; tx <= r; tx++) {
				for (int tz = -r; tz <= r; tz++) {
					if (!inside(sh, r, tx, tz)) continue;
					if (i >= 1 && Math.max(Math.abs(tx), Math.abs(tz)) <= 2) continue;
					this.set(ox + tx, ly, oz + tz, this.brick(ox + tx, ly, oz + tz));
				}
			}
		}
		// Merkez sutunu
		for (int ly = 1; ly <= (deck ? height : height - 1); ly++) this.set(ox, ly, oz, this.brick(ox, ly, oz));
		if (main) {
			this.corePos = this.wp(ox, 1, oz);
			this.set(ox, 1, oz, ModBlocks.CRIMSON_TOWER_CORE.defaultBlockState());
		}
		// Sarmal merdiven: her adim 0,5 blok yukselir (cift adim: alt basamak, tek adim: tam blok)
		for (int i = 0; i <= lastFlight; i++) {
			int phase = (i * 5) % 16;
			for (int n = 0; n < 2 * fh; n++) {
				int[] c = RING[(phase + n) % 16];
				int y = i * fh + 1 + n / 2;
				this.set(ox + c[0], y, oz + c[1], n % 2 == 0 ? slabBottom() : this.brick(ox + c[0], y, oz + c[1]));
			}
		}
		// Kapilar: her kuyu tepesinde demir parmaklik izgarasi (uyaninca acilir)
		for (int i = 1; i <= lastFlight + 1; i++) {
			int phase = (5 * (i - 1)) % 16;
			int[] a = RING[(phase + 2 * fh - 2) % 16], b = RING[(phase + 2 * fh - 1) % 16];
			for (int tx = -2; tx <= 2; tx++) {
				for (int tz = -2; tz <= 2; tz++) {
					if ((tx == 0 && tz == 0) || (tx == a[0] && tz == a[1]) || (tx == b[0] && tz == b[1])) continue;
					this.set(ox + tx, i * fh, oz + tz, bars());
					this.gates.add(this.wp(ox + tx, i * fh, oz + tz));
				}
			}
		}
		// Isik, pencere, sandik, spawner
		for (int i = 0; i < fl; i++) {
			int y0 = i * fh;
			for (int q = 0; q < 4; q++) {
				double diag = Math.PI / 4 + q * Math.PI / 2;
				int[] w = rayCell(sh, r, diag, 0);
				if (w != null) {
					this.lamp(ox + w[0], y0 + 3, oz + w[1]);
					this.set(ox + w[0], y0 + 5, oz + w[1], AIR);
					this.set(ox + w[0], y0 + 6 > y0 + fh - 2 ? y0 + 4 : y0 + 6, oz + w[1], AIR);
				}
				int[] cw = rayCell(sh, r, q * Math.PI / 2, 0);
				if (cw != null) this.lamp(ox + cw[0], y0 + fh - 2, oz + cw[1]);
			}
			int q = (i + 1) % 4;
			int[] ch = annulusCell(sh, r, Math.PI / 4 + q * Math.PI / 2, 1);
			if (ch != null) this.chest(ox + ch[0], y0 + 1, oz + ch[1], false);
			if (main && i == fl - 1) {
				int[] sc = annulusCell(sh, r, Math.PI / 4 + ((q + 1) % 4) * Math.PI / 2, 1);
				if (sc != null) this.chest(ox + sc[0], y0 + 1, oz + sc[1], true);
				int[] bc = annulusCell(sh, r, Math.PI / 4 + ((q + 3) % 4) * Math.PI / 2, 3);
				if (bc != null) this.bossPos = this.wp(ox + bc[0], y0 + 1, oz + bc[1]);
			}
			int[] sp = annulusCell(sh, r, Math.PI / 4 + ((q + 2) % 4) * Math.PI / 2, 2);
			if (sp != null) {
				this.set(ox + sp[0], y0 + 1, oz + sp[1], Blocks.SPAWNER.defaultBlockState());
				this.spawners.add(new SpawnerSpec(this.wp(ox + sp[0], y0 + 1, oz + sp[1]), i));
			}
		}
		if (main && this.bossPos == null) this.bossPos = this.wp(ox + r - 2, (fl - 1) * fh + 1, oz);
		// Zemin kat kapisi (3 genis, kemerli)
		int ax = door.getStepX(), az = door.getStepZ(), bx = -az, bz = ax;
		for (int p = -1; p <= 1; p++) {
			for (int t = 0; t <= r + 3; t++) {
				int x = ax * t + bx * p, z = az * t + bz * p;
				if (!shell(sh, r, x, z)) continue;
				for (int ly = 1; ly <= (p == 0 ? 3 : 2); ly++) this.set(ox + x, ly, oz + z, AIR);
			}
		}
		// Cati
		switch (rf) {
			case GOTHIC_CONE -> this.cone(ox, oz, r, sh, height);
			case WAR_TERRACE -> this.terrace(ox, oz, r, sh, height);
			case ENERGY_DOME -> this.dome(ox, oz, r, sh, height);
		}
		// Payandali sato: koselerde kuleler, bos kenarlarda destek payandalari
		if (main && sh == Shape.KEEP) {
			for (int sx = -1; sx <= 1; sx += 2) {
				for (int sz = -1; sz <= 1; sz += 2) {
					for (int ex = r; ex <= r + 1; ex++) {
						for (int ez = r; ez <= r + 1; ez++) {
							for (int ly = 0; ly <= height + 3; ly++) this.set(sx * ex, ly, sz * ez, this.brick(sx * ex, ly, sz * ez));
							this.set(sx * ex, height + 4, sz * ez, ModBlocks.CHISELED_CRIMSON_STONE_BRICKS.defaultBlockState());
						}
					}
				}
			}
			for (Direction d : Direction.Plane.HORIZONTAL) {
				if (d == door || satDirs.contains(d)) continue;
				int dx = d.getStepX(), dz = d.getStepZ();
				for (int p = -1; p <= 1; p++) {
					for (int ly = 0; ly < (int) (height * 0.6); ly++) {
						int x = dx * (r + 1) + (-dz) * p, z = dz * (r + 1) + dx * p;
						this.set(x, ly, z, this.brick(x, ly, z));
					}
				}
			}
			this.maxExtent = Math.max(this.maxExtent, r + 4);
		}
		this.maxExtent = Math.max(this.maxExtent, Math.hypot(ox, oz) + ext);
	}

	private void chest(int lx, int ly, int lz, boolean summit) {
		Direction facing = Direction.getNearest(-lx, 0, -lz);
		if (facing.getAxis().isVertical()) facing = Direction.NORTH;
		this.set(lx, ly, lz, Blocks.CHEST.defaultBlockState().setValue(ChestBlock.FACING, facing));
		this.chests.add(new ChestSpec(this.wp(lx, ly, lz), facing, summit));
	}

	/** Duvar kabugu cati: iki katta bir yaricap kuculur; ucta kisa direk ve sondur lamba. */
	private void cone(int ox, int oz, int r, Shape sh, int base) {
		int k = 0;
		for (; ; k++) {
			int rr = r + 1 - k / 2;
			if (rr < 0) break;
			for (int tx = -rr - 1; tx <= rr + 1; tx++) {
				for (int tz = -rr - 1; tz <= rr + 1; tz++) {
					boolean put = rr <= 1 ? inside(sh, rr, tx, tz) : shell(sh, rr, tx, tz);
					if (put) this.set(ox + tx, base + k, oz + tz, this.brick(ox + tx, base + k, oz + tz));
				}
			}
		}
		BlockState wall = ModBlocks.CRIMSON_STONE_BRICK_WALL.defaultBlockState();
		for (int i = 0; i < 3; i++) this.set(ox, base + k + i, oz, wall);
		this.lamp(ox, base + k + 3, oz);
	}

	/** Savas terasi: duz tavan (merdivenle cikilir), siperlik ve mazgal dislari. */
	private void terrace(int ox, int oz, int r, Shape sh, int base) {
		for (int tx = -r - 1; tx <= r + 1; tx++) {
			for (int tz = -r - 1; tz <= r + 1; tz++) {
				if (!shell(sh, r, tx, tz)) continue;
				this.set(ox + tx, base + 1, oz + tz, this.brick(ox + tx, base + 1, oz + tz));
				if (((tx + tz) & 1) == 0) this.set(ox + tx, base + 2, oz + tz, this.brick(ox + tx, base + 2, oz + tz));
			}
		}
		for (int q = 0; q < 4; q++) {
			int[] c = rayCell(sh, r, Math.PI / 4 + q * Math.PI / 2, 1);
			if (c != null) this.lamp(ox + c[0], base + 1, oz + c[1]);
		}
	}

	/** Acik kubbe: dort kemerli kabuk, tepede oculus; ortada postament uzerinde parlayan kizil enerji cekirdegi. */
	private void dome(int ox, int oz, int r, Shape sh, int base) {
		int big = r + 1;
		for (int dy = 1; dy <= big; dy++) {
			if (dy > big * 0.82) continue;
			for (int dx = -big; dx <= big; dx++) {
				for (int dz = -big; dz <= big; dz++) {
					int d2 = dx * dx + dy * dy + dz * dz;
					if (d2 > big * big + big || d2 <= (big - 1) * (big - 1) + (big - 1)) continue;
					if ((Math.abs(dx) <= 1 || Math.abs(dz) <= 1) && dy <= 4) continue;
					this.set(ox + dx, base + dy, oz + dz, this.brick(ox + dx, base + dy, oz + dz));
				}
			}
		}
		for (int tx = -r - 1; tx <= r + 1; tx++) {
			for (int tz = -r - 1; tz <= r + 1; tz++) {
				if (shell(sh, r, tx, tz) && !this.blocks.containsKey(this.wp(ox + tx, base + 1, oz + tz).asLong())) {
					this.set(ox + tx, base + 1, oz + tz, this.brick(ox + tx, base + 1, oz + tz));
				}
			}
		}
		BlockState chiseled = ModBlocks.CHISELED_CRIMSON_STONE_BRICKS.defaultBlockState();
		this.set(ox, base + 1, oz, chiseled);
		this.set(ox, base + 2, oz, chiseled);
		BlockState glass = Blocks.RED_STAINED_GLASS.defaultBlockState();
		int cy = base + 5;
		this.set(ox, cy, oz, Blocks.SHROOMLIGHT.defaultBlockState());
		this.set(ox + 1, cy, oz, glass);
		this.set(ox - 1, cy, oz, glass);
		this.set(ox, cy, oz + 1, glass);
		this.set(ox, cy, oz - 1, glass);
		this.set(ox, cy + 1, oz, glass);
		this.set(ox, cy - 1, oz, glass);
	}

	/** Ana kule ile uydu kulenin 1. kat seviyesini baglayan kapali kopru. */
	private void corridor(Direction d, int fromT, int toT) {
		int y = this.floorHeight;
		int ax = d.getStepX(), az = d.getStepZ(), bx = -az, bz = ax;
		for (int t = fromT; t <= toT; t++) {
			for (int p = -2; p <= 2; p++) {
				int x = ax * t + bx * p, z = az * t + bz * p;
				this.set(x, y, z, this.brick(x, y, z));
				this.set(x, y + 4, z, this.brick(x, y + 4, z));
				for (int ly = y + 1; ly <= y + 3; ly++) this.set(x, ly, z, Math.abs(p) == 2 ? this.brick(x, ly, z) : AIR);
			}
		}
		int mid = (fromT + toT) / 2;
		for (int p = -2; p <= 2; p += 4) this.lamp(ax * mid + bx * p, y + 3, az * mid + bz * p);
	}
}
