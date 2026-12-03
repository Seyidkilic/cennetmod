package com.kyzanaa.heavendimensionon.world.structure;

import com.kyzanaa.heavendimensionon.block.ModBlocks;
import com.kyzanaa.heavendimensionon.entity.GoldenSkyGolemEntity;
import com.kyzanaa.heavendimensionon.entity.ModEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobSpawnType;
import com.kyzanaa.heavendimensionon.villager.ModVillagers;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.npc.VillagerData;
import net.minecraft.world.entity.npc.VillagerProfession;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.BellBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.LecternBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.world.level.block.state.properties.BellAttachType;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.levelgen.structure.BoundingBox;

/**
 * Goksel Koy: Saturn halkasi uzerinde esit aralikli 24 plan (her 15 derece, hafif aci/yaricap sapmasi). Planlar dort
 * arketipten birini alir: kubbeli kademeli kosk (sanctum), cift katli gozlem villasi, acik sutunlu pavyon / can kulesi
 * ve kucuk meydan. Tarla yoktur. Yapilar eksenlere hizali, kapilari baskente bakar. Duvar/cati/sus tahtalarinin
 * yaklasik %20'si altin islemeli tahtadir. Ayrica 3-4 Altin Gokyuzu Golemi halkada devriye gezer.
 */
final class SaturnVillage {
	private static final int SLOTS = 24;
	private static final int[] CYCLE = {0, 3, 1, 2, 0, 1};

	private SaturnVillage() {}

	/** Yerel cerceve: ld kapi yonune (baskente dogru), lx saga dogru. */
	private record Frame(int px, int pz, int fx, int fz) {
		int wx(int lx, int ld) {
			return this.px - lx * this.fz + ld * this.fx;
		}

		int wz(int lx, int ld) {
			return this.pz + lx * this.fx + ld * this.fz;
		}

		Direction dir(int lx, int ld) {
			int dx = -lx * this.fz + ld * this.fx, dz = lx * this.fx + ld * this.fz;
			return dx > 0 ? Direction.EAST : dx < 0 ? Direction.WEST : dz > 0 ? Direction.SOUTH : Direction.NORTH;
		}
	}

	private static final class Painter {
		final WorldGenLevel level;
		final BoundingBox box;
		final Frame f;
		final int topY;
		final SaturnRingShape ring;
		final BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();

		Painter(WorldGenLevel level, BoundingBox box, Frame f, int topY, SaturnRingShape ring) {
			this.level = level;
			this.box = box;
			this.f = f;
			this.topY = topY;
			this.ring = ring;
		}

		/** y = 0 halka yuzeyi (topY). */
		void set(int lx, int y, int ld, BlockState state) {
			this.pos.set(this.f.wx(lx, ld), this.topY + y, this.f.wz(lx, ld));
			if (!this.box.isInside(this.pos)) return;
			this.level.setBlock(this.pos, state, 2);
			if (!state.getFluidState().isEmpty()) this.level.scheduleTick(this.pos.immutable(), state.getFluidState().getType(), 0);
		}

		/** Turkuaz tahta; yaklasik 5'te 1'i (%20) altin islemeli tahta (konuma bagli, belirlenimci). */
		BlockState mix(int lx, int y, int ld) {
			int roll = this.ring.roll(this.f.wx(lx, ld), this.topY + y, this.f.wz(lx, ld));
			return roll < 20 ? ModBlocks.GILDED_HEAVEN_PLANKS.defaultBlockState() : ModBlocks.TURQUOISE_PLANKS.defaultBlockState();
		}

		BlockState brick(int lx, int y, int ld) {
			int roll = this.ring.roll(this.f.wx(lx, ld), this.topY + y, this.f.wz(lx, ld));
			if (roll < 65) return ModBlocks.CRIMSON_STONE_BRICKS.defaultBlockState();
			if (roll < 85) return ModBlocks.WEATHERED_CRIMSON_STONE_BRICKS.defaultBlockState();
			if (roll < 95) return ModBlocks.CHISELED_CRIMSON_STONE_BRICKS.defaultBlockState();
			return ModBlocks.CRACKED_CRIMSON_STONE_BRICKS.defaultBlockState();
		}

		/** Turkuaz merdiven; (flx, fld) yerel yukselme yonu. */
		void stair(int lx, int y, int ld, int flx, int fld) {
			this.set(lx, y, ld, ModBlocks.TURQUOISE_STAIRS.defaultBlockState().setValue(StairBlock.FACING, this.f.dir(flx, fld)));
		}

		void door(int lx, int ld, int y) {
			BlockState low = ModBlocks.TURQUOISE_DOOR.defaultBlockState()
					.setValue(BlockStateProperties.HORIZONTAL_FACING, this.f.dir(0, -1))
					.setValue(BlockStateProperties.DOUBLE_BLOCK_HALF, DoubleBlockHalf.LOWER);
			this.set(lx, y, ld, low);
			this.set(lx, y + 1, ld, low.setValue(BlockStateProperties.DOUBLE_BLOCK_HALF, DoubleBlockHalf.UPPER));
		}

		void bed(int lx, int y, int ld) {
			Direction back = this.f.dir(0, -1);
			BlockState bed = Blocks.CYAN_BED.defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING, back);
			this.set(lx, y, ld + 1, bed.setValue(BlockStateProperties.BED_PART, BedPart.FOOT));
			this.set(lx, y, ld, bed.setValue(BlockStateProperties.BED_PART, BedPart.HEAD));
		}

		/** Goksel koylu: her zaman CELESTIAL tipi, 4 meslekten rastgele biri (asla duz vanilla kahverengi cüppe). */
		void villager(int lx, int ld) {
			BlockPos p = new BlockPos(this.f.wx(lx, ld), this.topY + 1, this.f.wz(lx, ld));
			if (!this.box.isInside(p)) return;
			Villager v = EntityType.VILLAGER.create(this.level.getLevel());
			if (v == null) return;
			v.moveTo(p.getX() + 0.5, p.getY(), p.getZ() + 0.5, (float) (this.level.getRandom().nextFloat() * 360.0), 0.0F);
			v.setPersistenceRequired();
			v.finalizeSpawn(this.level, this.level.getCurrentDifficultyAt(p), MobSpawnType.STRUCTURE, null);
			VillagerProfession profession = ModVillagers.PROFESSIONS[this.level.getRandom().nextInt(ModVillagers.PROFESSIONS.length)];
			v.setVillagerData(new VillagerData(ModVillagers.CELESTIAL, profession, 1));
			// XP > 0: is blogu olmayan koylu mesleğini sifirlamasin (vanilla ResetProfession yalnizca xp == 0 iken calisir).
			v.setVillagerXp(1);
			this.level.addFreshEntityWithPassengers(v);
		}
	}

	/** Plan j'nin {px, pz, fx, fz} degerleri (merkez ve kapi yonu); aci ve yaricap hafifce kaydirilir. */
	private static int[] slot(int j, double gate0, int cx, int cz, SaturnRingShape ring) {
		double phi = gate0 + (j + 0.5) * (Math.PI * 2 / SLOTS) + (ring.roll(j, 7, 1) - 50) / 50.0 * 0.05;
		double rm = (ring.innerRadius(phi) + ring.outerRadius(phi)) * 0.5 + (ring.roll(j, 8, 2) - 50) / 50.0 * 3.0;
		double c = Math.cos(phi), s = Math.sin(phi);
		int px = cx + (int) Math.round(c * rm), pz = cz + (int) Math.round(s * rm);
		int fx = 0, fz = 0;
		if (Math.abs(c) > Math.abs(s)) fx = c > 0 ? -1 : 1;
		else fz = s > 0 ? -1 : 1;
		return new int[] {px, pz, fx, fz};
	}

	/** 0 kubbeli kosk, 1 gozlem villasi, 2 pavyon / can kulesi, 3 meydan. */
	private static int kind(int j, SaturnRingShape ring) {
		int shift = ring.roll(j / 6, 3, 3) % 6;
		int k = CYCLE[(j % 6 + shift) % 6];
		if (ring.roll(j, 9, 9) < 20) k = (k + 1) % 4;
		return k;
	}

	/** (x, z) herhangi bir yapi planinin merkezine eksen boyunca margin blokdan yakinsa true (bitki/agac dikilmesin diye). */
	static boolean nearBuilding(int x, int z, int cx, int cz, CapitalIslandShape capital, SaturnRingShape ring, int margin) {
		double gate0 = capital.gateAngle(0);
		for (int j = 0; j < SLOTS; j++) {
			int[] sl = slot(j, gate0, cx, cz, ring);
			if (Math.abs(x - sl[0]) <= margin && Math.abs(z - sl[1]) <= margin) return true;
		}
		return false;
	}

	static void build(WorldGenLevel level, BoundingBox box, long seed, int cx, int cz, int topY, CapitalIslandShape capital, SaturnRingShape ring) {
		double gate0 = capital.gateAngle(0);
		for (int j = 0; j < SLOTS; j++) {
			int[] sl = slot(j, gate0, cx, cz, ring);
			int px = sl[0], pz = sl[1];
			if (px + 8 < box.minX() || px - 8 > box.maxX() || pz + 8 < box.minZ() || pz - 8 > box.maxZ()) continue;
			Painter p = new Painter(level, box, new Frame(px, pz, sl[2], sl[3]), topY, ring);
			switch (kind(j, ring)) {
				case 0 -> sanctum(p);
				case 1 -> villa(p);
				case 2 -> {
					if (ring.roll(j, 5, 5) < 50) bellTower(p);
					else pavilion(p);
				}
				default -> plaza(p);
			}
		}
		spawnGolems(level, box, seed, cx, cz, topY, gate0, ring);
	}

	private static BlockState lantern() {
		return Blocks.LANTERN.defaultBlockState();
	}

	private static BlockState hangingLantern() {
		return Blocks.LANTERN.defaultBlockState().setValue(LanternBlock.HANGING, true);
	}

	/**
	 * Kubbeli kademeli kosk: 9x9 tas kaide, 7x7 alt kat (oyuk pencereler), ustunde 1 blok balkon birakan 5x5 ust kat,
	 * kademeli tahta kubbe; tepede tek altin blok ve fener.
	 */
	private static void sanctum(Painter p) {
		BlockState glass = Blocks.GLASS.defaultBlockState();
		BlockState air = Blocks.AIR.defaultBlockState();
		BlockState fence = ModBlocks.TURQUOISE_FENCE.defaultBlockState();
		for (int lx = -4; lx <= 4; lx++) {
			for (int ld = -4; ld <= 4; ld++) {
				int m = Math.max(Math.abs(lx), Math.abs(ld));
				p.set(lx, 0, ld, m == 4 ? ModBlocks.CRIMSON_STONE_BRICKS.defaultBlockState() : p.mix(lx, 0, ld));
				if (m > 3) continue;
				if (m == 3) {
					for (int y = 1; y <= 3; y++) p.set(lx, y, ld, p.mix(lx, y, ld));
				}
				p.set(lx, 4, ld, p.mix(lx, 4, ld));
			}
		}
		// Pencereler: cam duvar kalinligi icinde (duvar duzleminde) durur; odaya tasmaz, ic koselere carpmaz.
		for (int y = 2; y <= 3; y++) {
			p.set(3, y, 0, glass);
			p.set(-3, y, 0, glass);
			p.set(0, y, -3, glass);
			p.set(2, y, 3, glass);
			p.set(-2, y, 3, glass);
		}
		p.set(0, 1, 3, air);
		p.set(0, 2, 3, air);
		p.door(0, 3, 1);
		p.set(0, 3, 3, p.mix(0, 3, 3));
		// Ust kat (5x5) + balkon korkuluk.
		for (int lx = -3; lx <= 3; lx++) {
			for (int ld = -3; ld <= 3; ld++) {
				int m = Math.max(Math.abs(lx), Math.abs(ld));
				if (m == 3) {
					boolean front = ld == 3 && Math.abs(lx) <= 1;
					if (!front) p.set(lx, 5, ld, fence);
					if (Math.abs(lx) == 3 && Math.abs(ld) == 3) p.set(lx, 6, ld, lantern());
				} else if (m == 2) {
					for (int y = 5; y <= 7; y++) p.set(lx, y, ld, p.mix(lx, y, ld));
				}
			}
		}
		for (int y = 6; y <= 6; y++) {
			p.set(2, y, 0, glass);
			p.set(-2, y, 0, glass);
			p.set(0, y, -2, glass);
		}
		p.set(0, 5, 2, air);
		p.set(0, 6, 2, air);
		p.door(0, 2, 5);
		// Okuz kubbe: avize tabani gibi genisleyen sacak + kademeli tahta halkalar.
		for (int lx = -3; lx <= 3; lx++) {
			for (int ld = -3; ld <= 3; ld++) {
				double d = Math.hypot(lx, ld);
				if (Math.max(Math.abs(lx), Math.abs(ld)) == 3 && d < 4.2) p.set(lx, 8, ld, ModBlocks.TURQUOISE_SLAB.defaultBlockState());
				if (d <= 2.7) p.set(lx, 8, ld, p.mix(lx, 8, ld));
				if (d <= 2.3) p.set(lx, 9, ld, p.mix(lx, 9, ld));
				if (d <= 1.6) p.set(lx, 10, ld, p.mix(lx, 10, ld));
				if (d <= 1.0) p.set(lx, 11, ld, p.mix(lx, 11, ld));
			}
		}
		p.set(0, 12, 0, Blocks.GOLD_BLOCK.defaultBlockState());
		p.set(0, 13, 0, lantern());
		// Ic mekan.
		p.bed(-2, 1, -2);
		p.set(2, 1, -2, Blocks.BARREL.defaultBlockState());
		p.set(2, 1, -1, lantern());
		p.villager(1, 0);
	}

	/**
	 * Cift katli gozlem villasi / alim yurdu: 7x9 taban, iki kat, merdivenle cikilan ust kat, on balkon,
	 * uzun sacakli turkuaz merdiven cati (gable); duvar ve sirtlarda yaklasik %20 altin islemeli tahta.
	 */
	private static void villa(Painter p) {
		BlockState glass = Blocks.GLASS.defaultBlockState();
		BlockState air = Blocks.AIR.defaultBlockState();
		for (int lx = -3; lx <= 3; lx++) {
			for (int ld = -4; ld <= 4; ld++) {
				boolean wall = Math.abs(lx) == 3 || Math.abs(ld) == 4;
				boolean corner = Math.abs(lx) == 3 && Math.abs(ld) == 4;
				p.set(lx, 0, ld, ModBlocks.TURQUOISE_PLANKS.defaultBlockState());
				// Merdiven boslugu: lx = 2 sutununda ld 1..-2 ve lx = 1 sutununda ld 1..-1 acik (2 blok genis); ust kat zemini orada yok.
				if (!((lx == 2 && ld >= -2 && ld <= 1) || (lx == 1 && ld >= -1 && ld <= 1))) p.set(lx, 4, ld, p.mix(lx, 4, ld));
				p.set(lx, 8, ld, p.mix(lx, 8, ld));
				if (!wall) continue;
				for (int y = 1; y <= 7; y++) {
					if (y == 4) continue;
					if (corner) {
						p.set(lx, y, ld, p.mix(lx, y, ld));
						continue;
					}
					boolean sideWin = Math.abs(lx) == 3 && (ld == -2 || ld == 0 || ld == 2);
					boolean endWin = Math.abs(ld) == 4 && Math.abs(lx) == 1;
					boolean window = (y == 2 || y == 6) && (sideWin || endWin);
					boolean band = y == 3 || y == 7;
					BlockState state = window ? glass : (band ? p.mix(lx, y, ld) : ModBlocks.TURQUOISE_PLANKS.defaultBlockState());
					p.set(lx, y, ld, state);
				}
			}
		}
		p.set(0, 1, 4, air);
		p.set(0, 2, 4, air);
		p.door(0, 4, 1);
		p.set(0, 5, 4, air);
		p.set(0, 6, 4, air);
		p.door(0, 4, 5);
		// Balkon: ust kat zemini ile ayni seviye (tam tahta), 7 genis x 2 derin. Dis kenar korkulugu kapinin onunde
		// 3 blok (lx -1..1) acik birakilir; cit ve fener yalnizca bu acikligin sag ve solunda durur.
		BlockState fence = ModBlocks.TURQUOISE_FENCE.defaultBlockState();
		for (int lx = -3; lx <= 3; lx++) {
			p.set(lx, 4, 5, p.mix(lx, 4, 5));
			p.set(lx, 4, 6, p.mix(lx, 4, 6));
			if (Math.abs(lx) >= 2) p.set(lx, 5, 6, fence);
		}
		p.set(-3, 5, 5, fence);
		p.set(3, 5, 5, fence);
		p.set(-3, 6, 6, lantern());
		p.set(3, 6, 6, lantern());
		// Gable cati: 2 blok sacak.
		for (int ld = -5; ld <= 5; ld++) {
			for (int k = 0; k <= 4; k++) {
				p.stair(-(5 - k), 8 + k, ld, 1, 0);
				p.stair(5 - k, 8 + k, ld, -1, 0);
			}
			p.set(0, 13, ld, Math.abs(ld) == 5 ? ModBlocks.GILDED_HEAVEN_PLANKS.defaultBlockState() : p.mix(0, 13, ld));
		}
		for (int ld = -4; ld <= 4; ld += 8) {
			for (int lx = -3; lx <= 3; lx++) {
				int top = 9 + (3 - Math.abs(lx));
				for (int y = 9; y <= top; y++) p.set(lx, y, ld, p.mix(lx, y, ld));
			}
		}
		// Merdiven: dogu duvari boyunca (lx = 2) ld 1 -> -2, 4 turkuaz merdiven basamagi (1 blok yukselis / 1 blok yol).
		// Acik kesit (yukaridaki): basamaklarin ustunde 3+ blok bosluk (ust kat ic mekani y 5..7, tavan y 8, kiris yok).
		// Ust sahanlik (1..2, 5, -3) ve cikis serbest; korkuluk yalnizca kesitin bati kenarinda (lx 0, ld 1..-1) ve guney ucunda (ld 2).
		p.stair(2, 1, 1, 0, -1);
		p.stair(2, 2, 0, 0, -1);
		p.stair(2, 3, -1, 0, -1);
		p.stair(2, 4, -2, 0, -1);
		for (int ld = -1; ld <= 1; ld++) p.set(0, 5, ld, fence);
		// Guney uc: (0, 5, 2) ile batidaki korkuluga baglanir, kesintisiz L seklinde ray olusur.
		for (int lx = 0; lx <= 2; lx++) p.set(lx, 5, 2, fence);
		for (int lx = -2; lx <= -1; lx++) {
			p.set(lx, 1, -3, Blocks.BOOKSHELF.defaultBlockState());
			p.set(lx, 2, -3, Blocks.BOOKSHELF.defaultBlockState());
		}
		// Kursu odaya (kapi yonune, +ld) bakar; arkasi duvar, yani kitaplik/duvara gomulu degil.
		p.set(0, 1, -3, Blocks.LECTERN.defaultBlockState().setValue(LecternBlock.FACING, p.f.dir(0, 1)));
		p.set(-2, 1, 3, lantern());
		p.bed(-2, 5, -3);
		p.set(-2, 5, 2, lantern());
		p.villager(0, 0);
	}

	/** 7x7 acik sutunlu pavyon: altin islemeli tahta sutunlar (rastgele), kademeli cati, ic bank ve asili fener. */
	private static void pavilion(Painter p) {
		for (int lx = -3; lx <= 3; lx++) {
			for (int ld = -3; ld <= 3; ld++) {
				int m = Math.max(Math.abs(lx), Math.abs(ld));
				p.set(lx, 0, ld, m == 3 ? p.mix(lx, 0, ld) : (m <= 1 ? ModBlocks.CHISELED_CRIMSON_STONE_BRICKS.defaultBlockState() : p.brick(lx, 0, ld)));
				if (m == 3) p.set(lx, 5, ld, p.mix(lx, 5, ld));
				if (m <= 2) p.set(lx, 6, ld, p.mix(lx, 6, ld));
				if (m <= 1) p.set(lx, 7, ld, p.mix(lx, 7, ld));
			}
		}
		for (int lx = -3; lx <= 3; lx += 3) {
			for (int ld = -3; ld <= 3; ld += 3) {
				if (lx == 0 && ld == 0) continue;
				for (int y = 1; y <= 4; y++) p.set(lx, y, ld, p.mix(lx, y, ld));
			}
		}
		p.set(0, 8, 0, lantern());
		p.set(0, 5, 0, hangingLantern());
		for (int lx = -1; lx <= 1; lx++) p.stair(lx, 1, -2, 0, -1);
		p.stair(-2, 1, 0, -1, 0);
		p.stair(2, 1, 0, 1, 0);
		p.villager(0, 1);
	}

	/** 7x7 taban, 5x5 govdeli can kulesi: ustte acik can odasi, tavandan asili can, kademeli tahta cati. */
	private static void bellTower(Painter p) {
		BlockState air = Blocks.AIR.defaultBlockState();
		for (int lx = -3; lx <= 3; lx++) {
			for (int ld = -3; ld <= 3; ld++) {
				int m = Math.max(Math.abs(lx), Math.abs(ld));
				p.set(lx, 0, ld, m == 3 ? ModBlocks.CRIMSON_STONE_BRICKS.defaultBlockState() : p.mix(lx, 0, ld));
				if (m > 2) {
					if (m == 3 && Math.abs(lx) <= 3 && Math.abs(ld) <= 3) p.set(lx, 9, ld, p.mix(lx, 9, ld));
					continue;
				}
				boolean corner = Math.abs(lx) == 2 && Math.abs(ld) == 2;
				if (m == 2) {
					for (int y = 1; y <= 4; y++) {
						boolean slit = y == 3 && ((Math.abs(lx) == 2 && ld == 0) || (ld == -2 && lx == 0));
						p.set(lx, y, ld, slit ? Blocks.GLASS.defaultBlockState() : (corner || y == 4 ? p.mix(lx, y, ld) : ModBlocks.CRIMSON_STONE_BRICKS.defaultBlockState()));
					}
				}
				p.set(lx, 5, ld, p.mix(lx, 5, ld));
				if (corner) {
					for (int y = 6; y <= 8; y++) p.set(lx, y, ld, p.mix(lx, y, ld));
				} else if (m == 2) {
					p.set(lx, 6, ld, ModBlocks.TURQUOISE_FENCE.defaultBlockState());
				}
				p.set(lx, 9, ld, p.mix(lx, 9, ld));
				if (m <= 1) p.set(lx, 10, ld, p.mix(lx, 10, ld));
				if (m == 0) p.set(lx, 11, ld, p.mix(lx, 11, ld));
			}
		}
		p.set(0, 1, 2, air);
		p.set(0, 2, 2, air);
		p.door(0, 2, 1);
		p.set(0, 8, 0, Blocks.BELL.defaultBlockState().setValue(BellBlock.ATTACHMENT, BellAttachType.CEILING));
		p.set(0, 12, 0, lantern());
		p.set(0, 4, 1, hangingLantern());
	}

	/** Yuvarlak kucuk meydan: tugla zemin, bankler, cicek/turkuaz saksilar, fener direkleri, ortada fenerli kaide. */
	private static void plaza(Painter p) {
		BlockState[] flowers = {Blocks.CORNFLOWER.defaultBlockState(), Blocks.BLUE_ORCHID.defaultBlockState(), Blocks.AZURE_BLUET.defaultBlockState()};
		for (int lx = -5; lx <= 5; lx++) {
			for (int ld = -5; ld <= 5; ld++) {
				double d = Math.hypot(lx, ld);
				if (d > 5.3) continue;
				p.set(lx, 0, ld, d <= 1.5 ? ModBlocks.CHISELED_CRIMSON_STONE_BRICKS.defaultBlockState() : (d > 4.4 ? p.mix(lx, 0, ld) : p.brick(lx, 0, ld)));
			}
		}
		for (int i = -1; i <= 1; i++) {
			p.stair(i, 1, 3, 0, 1);
			p.stair(i, 1, -3, 0, -1);
			p.stair(3, 1, i, 1, 0);
			p.stair(-3, 1, i, -1, 0);
		}
		int n = 0;
		for (int sx = -1; sx <= 1; sx += 2) {
			for (int sz = -1; sz <= 1; sz += 2) {
				int[][] cells = {{3, 3}, {4, 3}, {3, 4}};
				for (int[] c : cells) {
					p.set(sx * c[0], 1, sz * c[1], ModBlocks.HEAVEN_GRASS_BLOCK.defaultBlockState());
					p.set(sx * c[0], 2, sz * c[1], flowers[n++ % flowers.length]);
				}
			}
		}
		int[][] posts = {{5, 0}, {-5, 0}, {0, 5}, {0, -5}};
		for (int[] c : posts) {
			p.set(c[0], 1, c[1], ModBlocks.TURQUOISE_FENCE.defaultBlockState());
			p.set(c[0], 2, c[1], ModBlocks.TURQUOISE_FENCE.defaultBlockState());
			p.set(c[0], 3, c[1], lantern());
		}
		p.set(0, 1, 0, ModBlocks.CHISELED_CRIMSON_STONE_BRICKS.defaultBlockState());
		p.set(0, 2, 0, lantern());
		p.villager(2, 0);
	}

	/** Kopruler arasi bosluklarda (kopru acilarindan 45 derece) 3-4 golem; her biri dogdugu noktaya bagli, halka yolunda devriye gezer. */
	private static void spawnGolems(WorldGenLevel level, BoundingBox box, long seed, int cx, int cz, int topY, double gate0, SaturnRingShape ring) {
		RandomSource rng = RandomSource.create(seed ^ 0x3C6EF372L);
		int count = 3 + rng.nextInt(2);
		BlockPos origin = new BlockPos(cx, topY, cz);
		for (int k = 0; k < count; k++) {
			double phi = gate0 + k * Math.PI / 2 + Math.PI / 4;
			double rm = (ring.innerRadius(phi) + ring.outerRadius(phi)) * 0.5;
			int x = cx + (int) Math.round(Math.cos(phi) * rm), z = cz + (int) Math.round(Math.sin(phi) * rm);
			BlockPos pos = new BlockPos(x, topY + 1, z);
			if (!box.isInside(pos)) continue;
			GoldenSkyGolemEntity golem = ModEntities.GOLDEN_SKY_GOLEM.create(level.getLevel());
			if (golem == null) continue;
			golem.moveTo(x + 0.5, pos.getY(), z + 0.5, rng.nextFloat() * 360.0F, 0.0F);
			golem.setZone(origin, pos, true, SaturnRingShape.INNER - 2, SaturnRingShape.OUTER + 1);
			golem.setPersistenceRequired();
			golem.finalizeSpawn(level, level.getCurrentDifficultyAt(pos), MobSpawnType.STRUCTURE, null);
			level.addFreshEntityWithPassengers(golem);
		}
	}
}
