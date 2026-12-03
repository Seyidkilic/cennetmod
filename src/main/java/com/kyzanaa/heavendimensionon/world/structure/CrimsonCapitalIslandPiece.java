package com.kyzanaa.heavendimensionon.world.structure;

import com.kyzanaa.heavendimensionon.HeavenDimension;
import com.kyzanaa.heavendimensionon.block.CrimsonTowerCoreBlockEntity;
import com.kyzanaa.heavendimensionon.block.CrimsonTowerLampBlock;
import com.kyzanaa.heavendimensionon.block.ModBlocks;
import com.kyzanaa.heavendimensionon.entity.GoldenSkyGolemEntity;
import com.kyzanaa.heavendimensionon.entity.ModEntities;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.LockCode;
import net.minecraft.world.RandomizableContainer;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceSerializationContext;
import net.minecraft.world.level.storage.loot.LootTable;

/**
 * Tek parca: yuvarlak baskent adasi + seed'e bagli kizil kule(ler). Her parca (chunk) kendi kesitini yazar;
 * ada sutunlari ve kule blok haritasi tohumdan durumsuz hesaplandigi icin parcalar arasi sinir sorunu yoktur.
 */
public class CrimsonCapitalIslandPiece extends StructurePiece {
	public static final int TOP_Y = 158;
	private static final int HALF = 86;
	private static final int ABOVE = 96;
	private static final int BELOW = 95;
	/** Ada kenarinin disinda, havadaki dogal arazi/ada/agac temizleme payi (blok). */
	private static final int CLEAR_MARGIN = 16;
	/** Kule + bu mesafe: boss'un kilitli odulu icin anahtar adi (anahtar esyasi ile ayni). */
	public static final String KEY_NAME = "Crimson Warden Key";

	private final int cx;
	private final int cz;
	private final int topY;
	private final long seed;

	public CrimsonCapitalIslandPiece(int cx, int cz, int topY, long seed) {
		super(ModStructures.CAPITAL_ISLAND_PIECE, 0, new BoundingBox(cx - HALF, topY - BELOW, cz - HALF, cx + HALF, topY + ABOVE, cz + HALF));
		this.cx = cx;
		this.cz = cz;
		this.topY = topY;
		this.seed = seed;
	}

	public CrimsonCapitalIslandPiece(CompoundTag tag) {
		super(ModStructures.CAPITAL_ISLAND_PIECE, tag);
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
		CapitalIslandShape shape = new CapitalIslandShape(this.seed);
		this.placeIsland(level, box, shape);

		BlockPos origin = new BlockPos(this.cx, this.topY, this.cz);
		CrimsonTowerPlan plan = CrimsonTowerPlan.create(this.seed, origin);
		for (Map.Entry<Long, BlockState> e : plan.blocks.entrySet()) {
			BlockPos pos = BlockPos.of(e.getKey());
			if (box.isInside(pos)) level.setBlock(pos, e.getValue(), 2);
		}
		this.initBlockEntities(level, box, random, plan);
		this.spawnGolems(level, box, random, plan, shape, origin);
	}

	private void placeIsland(WorldGenLevel level, BoundingBox box, CapitalIslandShape shape) {
		BlockState grass = ModBlocks.HEAVEN_GRASS_BLOCK.defaultBlockState();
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
				double theta = Math.atan2(dz, dx);
				double edge = shape.edgeRadius(theta);
				if (r > edge + CLEAR_MARGIN) continue;
				if (r > edge) {
					// Ada disindaki pay: plato seviyesinden yukarisi temizlenir (komsu ada/agac kuleye girmesin).
					this.clearRange(level, pos, x, z, this.topY - 10, clearTop, air);
					continue;
				}
				int depth = shape.depth(dx, dz);
				int surface = this.topY + shape.surfaceOffset(dx, dz);
				int bottom = this.topY - depth;
				// Alt govdenin sarkitlari arasindaki bosluklarda dogal arazi kalmasin.
				this.clearRange(level, pos, x, z, minY, bottom - 1, air);
				for (int y = bottom; y <= surface; y++) {
					pos.set(x, y, z);
					level.setBlock(pos, y == surface ? grass : (y >= surface - 3 ? dirt : stone), 2);
				}
				// Plato ustunu temizle (dogal ada parcalari, agaclar); yalnizca dolu bloklara dokun.
				this.clearRange(level, pos, x, z, surface + 1, clearTop, air);
				this.placeWall(level, pos, shape, x, z, dx, dz, r, edge, theta);
			}
		}
	}

	private void clearRange(WorldGenLevel level, BlockPos.MutableBlockPos pos, int x, int z, int fromY, int toY, BlockState air) {
		for (int y = fromY; y <= toY; y++) {
			pos.set(x, y, z);
			if (!level.getBlockState(pos).isAir()) level.setBlock(pos, air, 2);
		}
	}

	private BlockState wallBrick(CapitalIslandShape shape, int x, int y, int z) {
		int roll = shape.roll(x, y, z);
		if (roll < 62) return ModBlocks.CRIMSON_STONE_BRICKS.defaultBlockState();
		if (roll < 80) return ModBlocks.WEATHERED_CRIMSON_STONE_BRICKS.defaultBlockState();
		if (roll < 92) return ModBlocks.CHISELED_CRIMSON_STONE_BRICKS.defaultBlockState();
		return ModBlocks.CRACKED_CRIMSON_STONE_BRICKS.defaultBlockState();
	}

	/**
	 * Dis suru (kale duvari): 3 kalin, 8 yuksek, yuruyus yolu + siperlik + duvar blogu mazgallari; her 20 blokta
	 * 3 genis sutunlar (tepede oyma blok ve yanan lamba) ve dort yonde kemerli kapi (iki yani yuksek kapi kuleleri).
	 * Zemin seridi duz oldugu icin duvar dogrudan topY'den baslar.
	 */
	private void placeWall(WorldGenLevel level, BlockPos.MutableBlockPos pos, CapitalIslandShape shape,
			int x, int z, int dx, int dz, double r, double edge, double theta) {
		if (r <= edge - 4 || r > edge) return;
		double gate = shape.gateDistance(theta, r);
		int seg = Math.floorMod((int) Math.floor((theta + Math.PI) * edge), 20);
		boolean tower = gate > 2.5 && gate <= 6.0;
		boolean pillar = !tower && gate > 7.0 && seg < 3;
		boolean core = r <= edge - 1;
		if (!core && !pillar && !tower) return;
		boolean outerRow = r > edge - 2.5;
		boolean opening = !pillar && !tower && gate <= 2.5;
		int top = tower ? 18 : (pillar ? 12 : 9);
		BlockState chiseled = ModBlocks.CHISELED_CRIMSON_STONE_BRICKS.defaultBlockState();
		BlockState lamp = ModBlocks.CRIMSON_TOWER_LAMP.defaultBlockState().setValue(CrimsonTowerLampBlock.LIT, true);
		BlockState post = ModBlocks.CRIMSON_STONE_BRICK_WALL.defaultBlockState();
		for (int h = 0; h <= top; h++) {
			int y = this.topY + h;
			BlockState state;
			if (pillar || tower) {
				if (h == top) state = ((x + z) & 3) == 0 ? lamp : chiseled;
				else if (h == top - 1) state = chiseled;
				else state = this.wallBrick(shape, x, y, z);
			} else if (opening && h >= 1 && (h <= 3 || (h == 4 && gate <= 1.5) || (h == 5 && gate <= 0.5))) {
				state = Blocks.AIR.defaultBlockState();
			} else if (h <= 7) {
				state = this.wallBrick(shape, x, y, z);
			} else if (h == 8 && outerRow) {
				state = this.wallBrick(shape, x, y, z);
			} else if (h == 9 && outerRow && ((x + z) & 1) == 0) {
				state = post;
			} else {
				continue;
			}
			pos.set(x, y, z);
			level.setBlock(pos, state, 2);
		}
	}

	private void initBlockEntities(WorldGenLevel level, BoundingBox box, RandomSource random, CrimsonTowerPlan plan) {
		ResourceKey<LootTable> floorLoot = ResourceKey.create(Registries.LOOT_TABLE, HeavenDimension.id("chests/crimson_tower_floor"));
		ResourceKey<LootTable> summitLoot = ResourceKey.create(Registries.LOOT_TABLE, HeavenDimension.id("chests/crimson_tower_summit"));
		for (CrimsonTowerPlan.ChestSpec chest : plan.chests) {
			if (!box.isInside(chest.pos())) continue;
			RandomizableContainer.setBlockEntityLootTable(level, random, chest.pos(), chest.summit() ? summitLoot : floorLoot);
			if (chest.summit()) {
				BlockEntity be = level.getBlockEntity(chest.pos());
				if (be != null) {
					CompoundTag tag = be.saveWithFullMetadata(level.registryAccess());
					new LockCode(KEY_NAME).addToTag(tag);
					be.loadWithComponents(tag, level.registryAccess());
					be.setChanged();
				}
			}
		}
		for (CrimsonTowerPlan.SpawnerSpec spawner : plan.spawners) {
			if (!box.isInside(spawner.pos())) continue;
			BlockEntity be = level.getBlockEntity(spawner.pos());
			if (be != null) TowerSpawners.configure(be, CrimsonTowerPlan.spawnerType(spawner.floor()), 0, level.registryAccess());
		}
		if (plan.corePos != null && box.isInside(plan.corePos)
				&& level.getBlockEntity(plan.corePos) instanceof CrimsonTowerCoreBlockEntity core) {
			core.setSeed(this.seed);
		}
	}

	/** Dis cevrede devriye gezen altin golemler (kule ici yasak bolgenin disinda dogar). */
	private void spawnGolems(WorldGenLevel level, BoundingBox box, RandomSource random, CrimsonTowerPlan plan,
			CapitalIslandShape shape, BlockPos origin) {
		RandomSource rng = RandomSource.create(this.seed ^ 0x7F4A7C15L);
		int inner = plan.exclusionRadius + 4;
		int outer = Math.max(51, inner + 4);
		int count = 3 + rng.nextInt(3);
		double base = rng.nextDouble() * Math.PI * 2;
		for (int i = 0; i < count; i++) {
			double ang = base + i * (Math.PI * 2 / count) + (rng.nextDouble() - 0.5) * 0.5;
			double radius = inner + rng.nextDouble() * (outer - inner);
			int x = this.cx + (int) Math.round(Math.cos(ang) * radius);
			int z = this.cz + (int) Math.round(Math.sin(ang) * radius);
			int y = this.topY + shape.surfaceOffset(x - this.cx, z - this.cz) + 1;
			BlockPos pos = new BlockPos(x, y, z);
			if (!box.isInside(pos)) continue;
			GoldenSkyGolemEntity golem = ModEntities.GOLDEN_SKY_GOLEM.create(level.getLevel());
			if (golem == null) continue;
			golem.moveTo(x + 0.5, y, z + 0.5, rng.nextFloat() * 360.0F, 0.0F);
			golem.setZone(origin, pos, false, plan.exclusionRadius, 55);
			golem.setPersistenceRequired();
			golem.finalizeSpawn(level, level.getCurrentDifficultyAt(pos), MobSpawnType.STRUCTURE, null);
			level.addFreshEntityWithPassengers(golem);
		}
	}
}
