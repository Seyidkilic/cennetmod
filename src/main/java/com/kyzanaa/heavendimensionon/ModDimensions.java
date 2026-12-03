package com.kyzanaa.heavendimensionon;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;

public final class ModDimensions {
	private ModDimensions() {}

	/** heavendimension:heaven (data/heavendimension/dimension/heaven.json) */
	public static final ResourceKey<Level> HEAVEN = ResourceKey.create(Registries.DIMENSION, HeavenDimension.id("heaven"));
}
