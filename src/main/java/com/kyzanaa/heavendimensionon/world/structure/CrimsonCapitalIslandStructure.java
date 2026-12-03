package com.kyzanaa.heavendimensionon.world.structure;

import com.mojang.serialization.MapCodec;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureType;

/** Nadir baskent adasi: noktasi parca merkezi, y sabit (CrimsonCapitalIslandPiece.TOP_Y). */
public class CrimsonCapitalIslandStructure extends Structure {
	public static final MapCodec<CrimsonCapitalIslandStructure> CODEC = simpleCodec(CrimsonCapitalIslandStructure::new);

	protected CrimsonCapitalIslandStructure(StructureSettings settings) {
		super(settings);
	}

	@Override
	protected Optional<GenerationStub> findGenerationPoint(GenerationContext context) {
		ChunkPos chunk = context.chunkPos();
		int cx = chunk.getMiddleBlockX();
		int cz = chunk.getMiddleBlockZ();
		long seed = context.random().nextLong();
		return Optional.of(new GenerationStub(new BlockPos(cx, CrimsonCapitalIslandPiece.TOP_Y, cz),
				builder -> {
					// Sira onemli: once baskent (kendi temizligi), sonra Saturn halkasi + koprular.
					builder.addPiece(new CrimsonCapitalIslandPiece(cx, cz, CrimsonCapitalIslandPiece.TOP_Y, seed));
					builder.addPiece(new SaturnRingPiece(cx, cz, CrimsonCapitalIslandPiece.TOP_Y, seed));
				}));
	}

	@Override
	public StructureType<?> type() {
		return ModStructures.CRIMSON_CAPITAL_ISLAND;
	}
}
