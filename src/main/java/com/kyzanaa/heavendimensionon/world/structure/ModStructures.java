package com.kyzanaa.heavendimensionon.world.structure;

import com.kyzanaa.heavendimensionon.HeavenDimension;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.levelgen.structure.StructureType;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceType;

public final class ModStructures {
	private ModStructures() {}

	public static final StructureType<CrimsonCapitalIslandStructure> CRIMSON_CAPITAL_ISLAND = Registry.register(
			BuiltInRegistries.STRUCTURE_TYPE, HeavenDimension.id("crimson_capital_island"),
			(StructureType<CrimsonCapitalIslandStructure>) () -> CrimsonCapitalIslandStructure.CODEC);

	public static final StructurePieceType CAPITAL_ISLAND_PIECE = Registry.register(
			BuiltInRegistries.STRUCTURE_PIECE, HeavenDimension.id("crimson_capital_island_piece"),
			(StructurePieceType.ContextlessType) CrimsonCapitalIslandPiece::new);

	public static final StructurePieceType SATURN_RING_PIECE = Registry.register(
			BuiltInRegistries.STRUCTURE_PIECE, HeavenDimension.id("saturn_ring_piece"),
			(StructurePieceType.ContextlessType) SaturnRingPiece::new);

	/** Sinifin yuklenmesini (ve kaydi) tetikler. */
	public static void register() {
		HeavenDimension.LOGGER.info("Cennet yapilari kaydedildi.");
	}
}
