package com.kyzanaa.heavendimensionon.block;

import com.kyzanaa.heavendimensionon.HeavenDimension;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.fabricmc.fabric.api.registry.FlammableBlockRegistry;
import net.fabricmc.fabric.api.registry.StrippableBlockRegistry;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.DropExperienceBlock;
import net.minecraft.world.level.block.ButtonBlock;
import net.minecraft.world.level.block.CeilingHangingSignBlock;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.PressurePlateBlock;
import net.minecraft.world.level.block.StandingSignBlock;
import net.minecraft.world.level.block.TrapDoorBlock;
import net.minecraft.world.level.block.WallHangingSignBlock;
import net.minecraft.world.level.block.WallSignBlock;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.FenceBlock;
import net.minecraft.world.level.block.FenceGateBlock;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.WallBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.level.block.SaplingBlock;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;
import com.kyzanaa.heavendimensionon.world.ModTreeGrowers;

public final class ModBlocks {
	private ModBlocks() {}

	public static final Block HEAVEN_GRASS_BLOCK = register("heaven_grass_block", new Block(
			BlockBehaviour.Properties.of()
					.mapColor(MapColor.COLOR_LIGHT_BLUE)
					.strength(0.6F)
					.sound(SoundType.GRASS)
					.randomTicks()));

	public static final Block HEAVEN_DIRT = register("heaven_dirt", new Block(
			BlockBehaviour.Properties.of()
					.mapColor(MapColor.COLOR_LIGHT_GRAY)
					.strength(0.5F)
					.sound(SoundType.GRAVEL)));

	public static final Block HEAVEN_STONE = register("heaven_stone", new Block(
			BlockBehaviour.Properties.of()
					.mapColor(MapColor.SNOW)
					.instrument(NoteBlockInstrument.BASEDRUM)
					.requiresCorrectToolForDrops()
					.strength(1.5F, 6.0F)
					.sound(SoundType.STONE)));

	public static final Block TURQUOISE_LOG = register("turquoise_log", new RotatedPillarBlock(
			BlockBehaviour.Properties.of()
					.mapColor(MapColor.WARPED_STEM)
					.instrument(NoteBlockInstrument.BASS)
					.strength(2.0F)
					.sound(SoundType.WOOD)
					.ignitedByLava()));

	public static final Block TURQUOISE_PLANKS = register("turquoise_planks", new Block(
			BlockBehaviour.Properties.of()
					.mapColor(MapColor.COLOR_CYAN)
					.instrument(NoteBlockInstrument.BASS)
					.strength(2.0F, 3.0F)
					.sound(SoundType.WOOD)
					.ignitedByLava()));

	/** Tarifsiz dekor blogu: yalnizca olusturulan yapilardan (kopru, tapinak, Saturn halkasi koyu) toplanir. */
	public static final Block GILDED_HEAVEN_PLANKS = register("gilded_heaven_planks", new Block(
			BlockBehaviour.Properties.ofFullCopy(TURQUOISE_PLANKS)));

	// --- Turkuaz ahsap dekorasyon bloklari (turquoise_planks ozelliklerini kopyalar) ---------
	public static final Block TURQUOISE_STAIRS = register("turquoise_stairs", new StairBlock(
			TURQUOISE_PLANKS.defaultBlockState(), BlockBehaviour.Properties.ofFullCopy(TURQUOISE_PLANKS)));

	public static final Block TURQUOISE_SLAB = register("turquoise_slab", new SlabBlock(
			BlockBehaviour.Properties.ofFullCopy(TURQUOISE_PLANKS)));

	public static final Block TURQUOISE_FENCE = register("turquoise_fence", new FenceBlock(
			BlockBehaviour.Properties.ofFullCopy(TURQUOISE_PLANKS).forceSolidOn()));

	public static final Block TURQUOISE_FENCE_GATE = register("turquoise_fence_gate", new FenceGateBlock(
			ModWoodTypes.TURQUOISE, BlockBehaviour.Properties.ofFullCopy(TURQUOISE_PLANKS).forceSolidOn()));

	// --- Turkuaz ahsap ailesinin geri kalani --------------------------------------------------
	public static final Block TURQUOISE_WOOD = register("turquoise_wood", new RotatedPillarBlock(
			BlockBehaviour.Properties.ofFullCopy(TURQUOISE_LOG)));
	public static final Block STRIPPED_TURQUOISE_LOG = register("stripped_turquoise_log", new RotatedPillarBlock(
			BlockBehaviour.Properties.ofFullCopy(TURQUOISE_LOG)));
	public static final Block STRIPPED_TURQUOISE_WOOD = register("stripped_turquoise_wood", new RotatedPillarBlock(
			BlockBehaviour.Properties.ofFullCopy(TURQUOISE_LOG)));

	public static final Block TURQUOISE_DOOR = register("turquoise_door", new DoorBlock(
			ModWoodTypes.TURQUOISE_SET,
			BlockBehaviour.Properties.of()
					.mapColor(MapColor.COLOR_CYAN)
					.instrument(NoteBlockInstrument.BASS)
					.strength(3.0F)
					.noOcclusion()
					.ignitedByLava()
					.pushReaction(PushReaction.DESTROY)));

	public static final Block TURQUOISE_TRAPDOOR = register("turquoise_trapdoor", new TrapDoorBlock(
			ModWoodTypes.TURQUOISE_SET,
			BlockBehaviour.Properties.of()
					.mapColor(MapColor.COLOR_CYAN)
					.instrument(NoteBlockInstrument.BASS)
					.strength(3.0F)
					.noOcclusion()
					.isValidSpawn((state, level, pos, type) -> false)
					.ignitedByLava()));

	public static final Block TURQUOISE_PRESSURE_PLATE = register("turquoise_pressure_plate", new PressurePlateBlock(
			ModWoodTypes.TURQUOISE_SET,
			BlockBehaviour.Properties.of()
					.mapColor(MapColor.COLOR_CYAN)
					.forceSolidOn()
					.instrument(NoteBlockInstrument.BASS)
					.noCollission()
					.strength(0.5F)
					.ignitedByLava()
					.pushReaction(PushReaction.DESTROY)));

	public static final Block TURQUOISE_BUTTON = register("turquoise_button", new ButtonBlock(
			ModWoodTypes.TURQUOISE_SET, 30,
			BlockBehaviour.Properties.of()
					.noCollission()
					.strength(0.5F)
					.pushReaction(PushReaction.DESTROY)));

	public static final Block TURQUOISE_SIGN = register("turquoise_sign", new StandingSignBlock(
			ModWoodTypes.TURQUOISE,
			BlockBehaviour.Properties.of()
					.mapColor(MapColor.COLOR_CYAN)
					.forceSolidOn()
					.instrument(NoteBlockInstrument.BASS)
					.noCollission()
					.strength(1.0F)
					.ignitedByLava()));

	public static final Block TURQUOISE_WALL_SIGN = register("turquoise_wall_sign", new WallSignBlock(
			ModWoodTypes.TURQUOISE,
			BlockBehaviour.Properties.of()
					.mapColor(MapColor.COLOR_CYAN)
					.forceSolidOn()
					.instrument(NoteBlockInstrument.BASS)
					.noCollission()
					.strength(1.0F)
					.dropsLike(TURQUOISE_SIGN)
					.ignitedByLava()));

	public static final Block TURQUOISE_HANGING_SIGN = register("turquoise_hanging_sign", new CeilingHangingSignBlock(
			ModWoodTypes.TURQUOISE,
			BlockBehaviour.Properties.of()
					.mapColor(MapColor.COLOR_CYAN)
					.forceSolidOn()
					.instrument(NoteBlockInstrument.BASS)
					.noCollission()
					.strength(1.0F)
					.ignitedByLava()));

	public static final Block TURQUOISE_WALL_HANGING_SIGN = register("turquoise_wall_hanging_sign", new WallHangingSignBlock(
			ModWoodTypes.TURQUOISE,
			BlockBehaviour.Properties.of()
					.mapColor(MapColor.COLOR_CYAN)
					.forceSolidOn()
					.instrument(NoteBlockInstrument.BASS)
					.noCollission()
					.strength(1.0F)
					.dropsLike(TURQUOISE_HANGING_SIGN)
					.ignitedByLava()));

	public static final Block HEAVEN_LEAVES = register("heaven_leaves", new LeavesBlock(
			BlockBehaviour.Properties.of()
					.mapColor(MapColor.GOLD)
					.strength(0.2F)
					.randomTicks()
					.sound(SoundType.AZALEA_LEAVES)
					.lightLevel(state -> 4)
					.noOcclusion()
					.isValidSpawn((state, level, pos, type) -> false)
					.isSuffocating((state, level, pos) -> false)
					.isViewBlocking((state, level, pos) -> false)
					.isRedstoneConductor((state, level, pos) -> false)
					.ignitedByLava()
					.pushReaction(PushReaction.DESTROY)));

	public static final Block CLOUD_BLOCK = register("cloud_block", new CloudBlock(
			BlockBehaviour.Properties.of()
					.mapColor(MapColor.SNOW)
					.strength(0.3F)
					.sound(SoundType.WOOL)
					.noOcclusion()
					.isValidSpawn((state, level, pos, type) -> false)
					.isSuffocating((state, level, pos) -> false)
					.isViewBlocking((state, level, pos) -> false)
					.isRedstoneConductor((state, level, pos) -> false)));

	public static final Block TURQUOISE_SAPLING = register("turquoise_sapling", new SaplingBlock(
			ModTreeGrowers.TURQUOISE,
			BlockBehaviour.Properties.of()
					.mapColor(MapColor.COLOR_CYAN)
					.noCollission()
					.randomTicks()
					.instabreak()
					.sound(SoundType.GRASS)
					.pushReaction(PushReaction.DESTROY)));

	/** Portal blogu envanter esyasi olmayan, kirilamayan, yari saydam bir bloktur. */
	public static final Block HEAVEN_PORTAL = register("heaven_portal", new HeavenPortalBlock(
			BlockBehaviour.Properties.of()
					.mapColor(MapColor.COLOR_LIGHT_BLUE)
					.noCollission()
					.strength(-1.0F)
					.sound(SoundType.GLASS)
					.lightLevel(state -> 11)
					.pushReaction(PushReaction.BLOCK)
					.noLootTable()));

	// --- Kizil tas tugla ailesi (v1.1) ------------------------------------------------------
	private static BlockBehaviour.Properties crimsonBrick() {
		return BlockBehaviour.Properties.of()
				.mapColor(MapColor.NETHER)
				.instrument(NoteBlockInstrument.BASEDRUM)
				.requiresCorrectToolForDrops()
				.strength(2.0F, 6.0F)
				.sound(SoundType.NETHER_BRICKS);
	}

	public static final Block CRIMSON_STONE_BRICKS = register("crimson_stone_bricks", new Block(crimsonBrick()));
	public static final Block CRACKED_CRIMSON_STONE_BRICKS = register("cracked_crimson_stone_bricks", new Block(crimsonBrick()));
	public static final Block WEATHERED_CRIMSON_STONE_BRICKS = register("weathered_crimson_stone_bricks", new Block(crimsonBrick()));
	public static final Block CHISELED_CRIMSON_STONE_BRICKS = register("chiseled_crimson_stone_bricks", new Block(crimsonBrick()));
	public static final Block CRIMSON_STONE_BRICK_SLAB = register("crimson_stone_brick_slab", new SlabBlock(
			BlockBehaviour.Properties.ofFullCopy(CRIMSON_STONE_BRICKS)));
	public static final Block CRIMSON_STONE_BRICK_STAIRS = register("crimson_stone_brick_stairs", new StairBlock(
			CRIMSON_STONE_BRICKS.defaultBlockState(), BlockBehaviour.Properties.ofFullCopy(CRIMSON_STONE_BRICKS)));
	public static final Block CRIMSON_STONE_BRICK_WALL = register("crimson_stone_brick_wall", new WallBlock(
			BlockBehaviour.Properties.ofFullCopy(CRIMSON_STONE_BRICKS).forceSolidOn()));

	/** Kule lambasi: sondur baslar, kule uyaninca yanar. */
	public static final Block CRIMSON_TOWER_LAMP = register("crimson_tower_lamp", new CrimsonTowerLampBlock(
			BlockBehaviour.Properties.of()
					.mapColor(MapColor.NETHER)
					.requiresCorrectToolForDrops()
					.strength(1.5F, 6.0F)
					.sound(SoundType.NETHER_BRICKS)
					.lightLevel(state -> state.getValue(CrimsonTowerLampBlock.LIT) ? 14 : 0)));

	/** Kule denetleyicisi: kirilmaz, esya birakmaz (yapi icinde kolon tabani gibi gorunur). */
	public static final Block CRIMSON_TOWER_CORE = register("crimson_tower_core", new CrimsonTowerCoreBlock(
			BlockBehaviour.Properties.of()
					.mapColor(MapColor.NETHER)
					.instrument(NoteBlockInstrument.BASEDRUM)
					.strength(-1.0F, 3600000.0F)
					.sound(SoundType.NETHER_BRICKS)
					.pushReaction(PushReaction.BLOCK)
					.noLootTable()));

	// --- Celestite (v1.3) ---
	public static final Block CELESTITE_ORE = register("celestite_ore", new DropExperienceBlock(UniformInt.of(3, 7),
			BlockBehaviour.Properties.of()
					.mapColor(MapColor.SNOW)
					.instrument(NoteBlockInstrument.BASEDRUM)
					.requiresCorrectToolForDrops()
					.strength(3.0F, 3.0F)
					.sound(SoundType.STONE)));
	public static final Block CELESTITE_BLOCK = register("celestite_block", new Block(
			BlockBehaviour.Properties.of()
					.mapColor(MapColor.DIAMOND)
					.instrument(NoteBlockInstrument.CHIME)
					.requiresCorrectToolForDrops()
					.strength(5.0F, 6.0F)
					.sound(SoundType.AMETHYST)));

	private static Block register(String name, Block block) {
		return Registry.register(BuiltInRegistries.BLOCK, HeavenDimension.id(name), block);
	}

	/** Sinifin yuklenmesini (ve bloklarin kaydini) tetikler. */
	public static void register() {
		// Tabela bloklarini vanilla tabela blok varligi turlerine tanit.
		((net.fabricmc.fabric.api.object.builder.v1.block.entity.FabricBlockEntityType) BlockEntityType.SIGN)
				.addSupportedBlock(TURQUOISE_SIGN);
		((net.fabricmc.fabric.api.object.builder.v1.block.entity.FabricBlockEntityType) BlockEntityType.SIGN)
				.addSupportedBlock(TURQUOISE_WALL_SIGN);
		((net.fabricmc.fabric.api.object.builder.v1.block.entity.FabricBlockEntityType) BlockEntityType.HANGING_SIGN)
				.addSupportedBlock(TURQUOISE_HANGING_SIGN);
		((net.fabricmc.fabric.api.object.builder.v1.block.entity.FabricBlockEntityType) BlockEntityType.HANGING_SIGN)
				.addSupportedBlock(TURQUOISE_WALL_HANGING_SIGN);

		// Kabuk soyma (balta).
		StrippableBlockRegistry.register(TURQUOISE_LOG, STRIPPED_TURQUOISE_LOG);
		StrippableBlockRegistry.register(TURQUOISE_WOOD, STRIPPED_TURQUOISE_WOOD);

		// Yanicilik (vanilla ahsap degerleri).
		FlammableBlockRegistry flammable = FlammableBlockRegistry.getDefaultInstance();
		flammable.add(TURQUOISE_LOG, 5, 5);
		flammable.add(TURQUOISE_WOOD, 5, 5);
		flammable.add(STRIPPED_TURQUOISE_LOG, 5, 5);
		flammable.add(STRIPPED_TURQUOISE_WOOD, 5, 5);
		flammable.add(TURQUOISE_PLANKS, 5, 20);
		flammable.add(TURQUOISE_SLAB, 5, 20);
		flammable.add(TURQUOISE_STAIRS, 5, 20);
		flammable.add(TURQUOISE_FENCE, 5, 20);
		flammable.add(TURQUOISE_FENCE_GATE, 5, 20);
		HeavenDimension.LOGGER.info("Cennet bloklari kaydedildi.");
	}
}
