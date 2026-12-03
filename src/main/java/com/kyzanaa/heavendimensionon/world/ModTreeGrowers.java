package com.kyzanaa.heavendimensionon.world;

import com.kyzanaa.heavendimensionon.HeavenDimension;
import java.util.Optional;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.block.grower.TreeGrower;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;

public final class ModTreeGrowers {
	private ModTreeGrowers() {}

	/** data/heavendimension/worldgen/configured_feature/turquoise_tree.json */
	public static final ResourceKey<ConfiguredFeature<?, ?>> TURQUOISE_TREE =
			ResourceKey.create(Registries.CONFIGURED_FEATURE, HeavenDimension.id("turquoise_tree"));

	public static final TreeGrower TURQUOISE = new TreeGrower(
			"turquoise", Optional.empty(), Optional.of(TURQUOISE_TREE), Optional.empty());
}
