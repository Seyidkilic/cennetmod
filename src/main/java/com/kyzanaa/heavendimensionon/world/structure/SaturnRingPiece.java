package com.kyzanaa.heavendimensionon.world.structure;

import com.kyzanaa.heavendimensionon.block.CrimsonTowerLampBlock;
import com.kyzanaa.heavendimensionon.block.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoublePlantBlock;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceSerializationContext;

/**
 * Saturn halkasi parcasi: baskent adasini saran halka ada, dort kapidan halkaya uzanan kemerli koprular ve
 * halka uzerindeki Goksel Koy. Ada ve kopru sutunlari tohumdan durumsuz hesaplanir; her chunk kendi kesitini yazar.
 * Kutu yaricapi 135: yapi referanslari yalnizca 8 chunk (128 blok + yarim chunk) menzilinde yayilir.
 */
public class SaturnRingPiece extends StructurePiece {
	private static final int HALF = 135;
	private static final int ABOVE = 96;
	private static final int BELOW = 95;
	/** Yatay temizleme bandi: baskent temizliginin bittigi yer ile kutu siniri arasi. */
	private static final int CLEAR_MIN = 78;
	private static final int CLEAR_MAX = 134;

	private final int cx;
	private final int cz;
	private final int topY;
	private final long seed;

	public SaturnRingPiece(int cx, int cz, int topY, long seed) {
		super(ModStructures.SATURN_RING_PIECE, 0, new BoundingBox(cx - HALF, topY - BELOW, cz - HALF, cx + HALF, topY + ABOVE, cz + HALF));
		this.cx = cx;
		this.cz = cz;
		this.topY = topY;
		this.seed = seed;
	}

	public SaturnRingPiece(CompoundTag tag) {
		super(ModStructures.SATURN_RING_PIECE, tag);
		this.cx = tag.getInt("CX");
		this.cz = tag.getInt("CZ");
		this.topY = tag.getInt("TopY");
		this.seed = tag.getLong("Seed");
	}

	@Override
	protected void addAdditionalSaveData(StructurePieceSerializationContext context, CompoundTag tag) {
		tag.putInt("CX", this.cx);
		tag.putInt("CZ", this.cz);
		tag.putInt("TopY", this.topY);
		tag.putLong("Seed", this.seed);
	}

	@Override
	public void postProcess(WorldGenLevel level, StructureManager structures, ChunkGenerator generator, RandomSource random,
			BoundingBox box, ChunkPos chunkPos, BlockPos pivot) {
		CapitalIslandShape capital = new CapitalIslandShape(this.seed);
		SaturnRingShape ring = new SaturnRingShape(this.seed);
		this.placeRing(level, box, ring);
		for (int k = 0; k < 4; k++) this.placeBridge(level, box, capital, ring, capital.gateAngle(k));
		SaturnVillage.build(level, box, this.seed, this.cx, this.cz, this.topY, capital, ring);
		this.placeFlora(level, box, capital, ring);
	}

	/** Halka govdesi (cimen ust, toprak, tas, sarkitlar) ve halka + bosluk bolgesindeki yabanci ada/agac temizligi. */
	private void placeRing(WorldGenLevel level, BoundingBox box, SaturnRingShape ring) {
		BlockState grass = ModBlocks.HEAVEN_GRASS_BLOCK.defaultBlockState();
		BlockState path = Blocks.DIRT_PATH.defaultBlockState();
		BlockState dirt = ModBlocks.HEAVEN_DIRT.defaultBlockState();
		BlockState stone = ModBlocks.HEAVEN_STONE.defaultBlockState();
		BlockState air = Blocks.AIR.defaultBlockState();
		BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
		int minX = Math.max(box.minX(), this.boundingBox.minX()), maxX = Math.min(box.maxX(), this.boundingBox.maxX());
		int minZ = Math.max(box.minZ(), this.boundingBox.minZ()), maxZ = Math.min(box.maxZ(), this.boundingBox.maxZ());
		int minY = Math.max(this.boundingBox.minY(), level.getMinBuildHeight());
		int clearTop = Math.min(this.boundingBox.maxY(), level.getMaxBuildHeight() - 1);
		for (int x = minX; x <= maxX; x++) {
			for (int z = minZ; z <= maxZ; z++) {
				int dx = x - this.cx, dz = z - this.cz;
				double r = Math.hypot(dx, dz);
				if (r < CLEAR_MIN || r > CLEAR_MAX) continue;
				int depth = ring.depth(dx, dz);
				if (depth < 0) {
					// Bosluk ve halka disi: kopru seviyesinden yukarisi temiz kalsin.
					this.clearRange(level, pos, x, z, this.topY - 10, clearTop, air);
					continue;
				}
				int bottom = this.topY - depth;
				// Halka yolu: orta cizgi boyunca 3 genis patika (golem devriyesi ve koy yollari).
				double angle = Math.atan2(dz, dx);
				boolean onPath = Math.abs(r - (ring.innerRadius(angle) + ring.outerRadius(angle)) * 0.5) < 1.4;
				this.clearRange(level, pos, x, z, minY, bottom - 1, air);
				for (int y = bottom; y <= this.topY; y++) {
					pos.set(x, y, z);
					level.setBlock(pos, y == this.topY ? (onPath ? path : grass) : (y >= this.topY - 3 ? dirt : stone), 2);
				}
				this.clearRange(level, pos, x, z, this.topY + 1, clearTop, air);
			}
		}
	}

	private void clearRange(WorldGenLevel level, BlockPos.MutableBlockPos pos, int x, int z, int fromY, int toY, BlockState air) {
		for (int y = fromY; y <= toY; y++) {
			pos.set(x, y, z);
			if (!level.getBlockState(pos).isAir()) level.setBlock(pos, air, 2);
		}
	}

	private BlockState brick(SaturnRingShape ring, int x, int y, int z) {
		int roll = ring.roll(x, y, z);
		if (roll < 65) return ModBlocks.CRIMSON_STONE_BRICKS.defaultBlockState();
		if (roll < 85) return ModBlocks.WEATHERED_CRIMSON_STONE_BRICKS.defaultBlockState();
		if (roll < 95) return ModBlocks.CHISELED_CRIMSON_STONE_BRICKS.defaultBlockState();
		return ModBlocks.CRACKED_CRIMSON_STONE_BRICKS.defaultBlockState();
	}

	private double cluster(int x, int z) {
		return Math.sin(x * 0.085 + (this.seed & 255) * 0.07) * Math.sin(z * 0.075 + ((this.seed >> 8) & 255) * 0.07);
	}

	/** Kopru ekseninin yanindaki serit (karsilama meydani acikligi): bitki/agac dikilmez. */
	private boolean nearBridge(int dx, int dz, CapitalIslandShape capital) {
		for (int k = 0; k < 4; k++) {
			double a = capital.gateAngle(k);
			double s = dx * Math.cos(a) + dz * Math.sin(a), lat = -dx * Math.sin(a) + dz * Math.cos(a);
			if (s > 0 && Math.abs(lat) < 9.0) return true;
		}
		return false;
	}

	/**
	 * Halka uzerinde seyrek turkuaz agac kumeleri, uzun/kisa cimen, egrelti, cicek, turkuaz calilar ve fener direkleri.
	 * Koy bitirildikten sonra cagrilir; yalnizca hava ve cimen blogu uzerine yerlestirir, yapilara dokunmaz.
	 * Agac kokleri kutunun 3 blok disindan da hesaplanir (parca sinirinda kesintisiz), yalnizca kutu ici yazilir.
	 */
	private void placeFlora(WorldGenLevel level, BoundingBox box, CapitalIslandShape capital, SaturnRingShape ring) {
		BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
		int minX = Math.max(box.minX(), this.boundingBox.minX()), maxX = Math.min(box.maxX(), this.boundingBox.maxX());
		int minZ = Math.max(box.minZ(), this.boundingBox.minZ()), maxZ = Math.min(box.maxZ(), this.boundingBox.maxZ());
		BlockState leaves = ModBlocks.HEAVEN_LEAVES.defaultBlockState().setValue(LeavesBlock.PERSISTENT, true);
		BlockState log = ModBlocks.TURQUOISE_LOG.defaultBlockState();
		int tMinX = Math.max(minX - 3, this.boundingBox.minX()), tMaxX = Math.min(maxX + 3, this.boundingBox.maxX());
		int tMinZ = Math.max(minZ - 3, this.boundingBox.minZ()), tMaxZ = Math.min(maxZ + 3, this.boundingBox.maxZ());
		for (int x = tMinX; x <= tMaxX; x++) {
			for (int z = tMinZ; z <= tMaxZ; z++) {
				if (ring.roll(x, 21, z) >= 3 || ring.roll(x, 22, z) >= (this.cluster(x, z) > 0.3 ? 50 : 3)) continue;
				int dx = x - this.cx, dz = z - this.cz;
				double r = Math.hypot(dx, dz), ang = Math.atan2(dz, dx);
				double in = ring.innerRadius(ang), out = ring.outerRadius(ang);
				if (r < in + 4 || r > out - 4 || Math.abs(r - (in + out) * 0.5) < 3.5) continue;
				if (SaturnVillage.nearBuilding(x, z, this.cx, this.cz, capital, ring, 10) || this.nearBridge(dx, dz, capital)) continue;
				int h = 4 + ring.roll(x, 23, z) % 3;
				for (int ly = h - 2; ly <= h + 1; ly++) {
					int max = ly == h + 1 ? 1 : (ly == h ? 4 : 5);
					for (int lx = -2; lx <= 2; lx++) {
						for (int lz = -2; lz <= 2; lz++) {
							if (lx * lx + lz * lz > max) continue;
							pos.set(x + lx, this.topY + ly, z + lz);
							if (box.isInside(pos) && level.getBlockState(pos).isAir()) level.setBlock(pos, leaves, 2);
						}
					}
				}
				for (int ly = 1; ly <= h; ly++) {
					pos.set(x, this.topY + ly, z);
					if (box.isInside(pos)) level.setBlock(pos, log, 2);
				}
			}
		}
		for (int x = minX; x <= maxX; x++) {
			for (int z = minZ; z <= maxZ; z++) {
				int dx = x - this.cx, dz = z - this.cz;
				double r = Math.hypot(dx, dz), ang = Math.atan2(dz, dx);
				double in = ring.innerRadius(ang), out = ring.outerRadius(ang);
				if (r < in + 1 || r > out - 1) continue;
				double off = Math.abs(r - (in + out) * 0.5);
				boolean lampPost = off >= 1.6 && off <= 2.6 && ring.roll(x, 34, z) < 2;
				boolean plant = off >= 1.4 && ring.roll(x, 31, z) < (this.cluster(x, z) > 0.0 ? 16 : 5);
				if (!lampPost && !plant) continue;
				pos.set(x, this.topY, z);
				if (!level.getBlockState(pos).is(ModBlocks.HEAVEN_GRASS_BLOCK)) continue;
				pos.set(x, this.topY + 1, z);
				if (!level.getBlockState(pos).isAir()) continue;
				if (lampPost) {
					BlockState fence = ModBlocks.TURQUOISE_FENCE.defaultBlockState();
					level.setBlock(pos, fence, 2);
					pos.set(x, this.topY + 2, z);
					level.setBlock(pos, fence, 2);
					pos.set(x, this.topY + 3, z);
					level.setBlock(pos, Blocks.LANTERN.defaultBlockState(), 2);
					continue;
				}
				int v = ring.roll(x, 32, z);
				BlockState state;
				if (v < 40) state = Blocks.SHORT_GRASS.defaultBlockState();
				else if (v < 62) {
					pos.set(x, this.topY + 2, z);
					if (!level.getBlockState(pos).isAir()) continue;
					level.setBlock(pos, Blocks.TALL_GRASS.defaultBlockState().setValue(DoublePlantBlock.HALF, DoubleBlockHalf.UPPER), 2);
					pos.set(x, this.topY + 1, z);
					state = Blocks.TALL_GRASS.defaultBlockState().setValue(DoublePlantBlock.HALF, DoubleBlockHalf.LOWER);
				} else if (v < 72) state = Blocks.FERN.defaultBlockState();
				else if (v < 78) state = leaves;
				else if (v < 86) state = Blocks.CORNFLOWER.defaultBlockState();
				else if (v < 93) state = Blocks.AZURE_BLUET.defaultBlockState();
				else state = Blocks.BLUE_ORCHID.defaultBlockState();
				level.setBlock(pos, state, 2);
			}
		}
	}

	/** Turkuaz tahta; yaklasik 5'te 1'i (%20) altin islemeli tahta. */
	private BlockState plank(SaturnRingShape ring, int x, int y, int z) {
		return ring.roll(x, y, z) < 20 ? ModBlocks.GILDED_HEAVEN_PLANKS.defaultBlockState() : ModBlocks.TURQUOISE_PLANKS.defaultBlockState();
	}

	private void put(WorldGenLevel level, BoundingBox box, BlockPos.MutableBlockPos pos, int x, int y, int z, BlockState state) {
		pos.set(x, y, z);
		if (box.isInside(pos)) level.setBlock(pos, state, 2);
	}

	/**
	 * Kemerli kopru: kapidan (kale duvarinin kenari) halka ic kenarina; 5 genis, orta kisimda 3 blok yukselen
	 * yuzey, altinda uclarda kalin ortada ince kemer. Yuzey tugla/oyma tugla; kenarlarda parapet ve her 4 blokta
	 * direk + yanan lamba (tahtalarin ~%20'si altin islemeli); halka ucunda kapi taki ve karsilama meydani (merkezde tek altin blok).
	 */
	private void placeBridge(WorldGenLevel level, BoundingBox box, CapitalIslandShape capital, SaturnRingShape ring, double angle) {
		double ca = Math.cos(angle), sa = Math.sin(angle);
		double start = capital.edgeRadius(angle) - 1.0;
		double end = ring.innerRadius(angle) + 3.0;
		double length = end - start;
		double plazaCenter = end + 5.0;
		// Kopru basina tek altin blok: karsilama meydaninin merkezi (4 yanda lamba).
		int ax = this.cx + (int) Math.round(ca * plazaCenter), az = this.cz + (int) Math.round(sa * plazaCenter);
		BlockState gold = Blocks.GOLD_BLOCK.defaultBlockState();
		BlockState chiseled = ModBlocks.CHISELED_CRIMSON_STONE_BRICKS.defaultBlockState();
		BlockState lamp = ModBlocks.CRIMSON_TOWER_LAMP.defaultBlockState().setValue(CrimsonTowerLampBlock.LIT, true);
		BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
		int minX = Math.max(box.minX(), this.boundingBox.minX()), maxX = Math.min(box.maxX(), this.boundingBox.maxX());
		int minZ = Math.max(box.minZ(), this.boundingBox.minZ()), maxZ = Math.min(box.maxZ(), this.boundingBox.maxZ());
		for (int x = minX; x <= maxX; x++) {
			for (int z = minZ; z <= maxZ; z++) {
				int dx = x - this.cx, dz = z - this.cz;
				double s = dx * ca + dz * sa;
				if (s < start || s > plazaCenter + 5.0) continue;
				double lat = -dx * sa + dz * ca;
				double alat = Math.abs(lat);
				boolean onDeck = s <= end && alat <= 2.4;
				double plazaDist = Math.hypot(s - plazaCenter, lat);
				if (!onDeck && !(s > end && plazaDist <= 4.5)) continue;
				if (!onDeck) {
					// Karsilama meydani: tugla zemin, dis halka altin islemeli tahta, merkez altin.
					BlockState floor = plazaDist > 3.5 ? this.plank(ring, x, this.topY, z) : this.brick(ring, x, this.topY, z);
					if (x == ax && z == az) floor = gold;
					else if (Math.abs(x - ax) + Math.abs(z - az) == 1) floor = lamp;
					this.put(level, box, pos, x, this.topY, z, floor);
					continue;
				}
				double u = (s - start) / length;
				int deckY = this.topY + (int) Math.round(3 * Math.sin(Math.PI * u));
				boolean edge = alat > 1.5;
				BlockState top = alat < 0.5 && Math.floorMod((int) Math.floor(s), 4) == 0 ? chiseled : this.brick(ring, x, deckY, z);
				this.put(level, box, pos, x, deckY, z, top);
				double v = 2 * u - 1;
				int arch = 1 + (int) Math.round(3 * v * v);
				int layers = edge ? Math.max(1, arch / 2) : arch;
				for (int i = 1; i <= layers; i++) this.put(level, box, pos, x, deckY - i, z, this.brick(ring, x, deckY - i, z));
				boolean post = alat > 1.75;
				if (s > end - 1.0) {
					// Halka girisi: kenarlarda altin direk + lamba, ustte altin lento.
					if (post) {
						for (int h = 1; h <= 4; h++) this.put(level, box, pos, x, deckY + h, z, this.plank(ring, x, deckY + h, z));
						this.put(level, box, pos, x, deckY + 5, z, lamp);
					} else {
						this.put(level, box, pos, x, deckY + 4, z, this.plank(ring, x, deckY + 4, z));
					}
				} else if (post && s > start + 2.0) {
					this.put(level, box, pos, x, deckY + 1, z, this.plank(ring, x, deckY + 1, z));
					if (Math.floorMod((int) Math.floor(s), 4) == 0) {
						this.put(level, box, pos, x, deckY + 2, z, this.plank(ring, x, deckY + 2, z));
						this.put(level, box, pos, x, deckY + 3, z, lamp);
					}
				}
			}
		}
	}
}
