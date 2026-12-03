package com.kyzanaa.heavendimensionon.block;

import com.kyzanaa.heavendimensionon.HeavenDimension;
import net.fabricmc.fabric.api.object.builder.v1.block.type.BlockSetTypeBuilder;
import net.fabricmc.fabric.api.object.builder.v1.block.type.WoodTypeBuilder;
import net.minecraft.world.level.block.state.properties.BlockSetType;
import net.minecraft.world.level.block.state.properties.WoodType;

/** Turkuaz ahsabin ozel BlockSetType / WoodType kayitlari (Oak'tan kopya, ozel kimlikle). */
public final class ModWoodTypes {
	private ModWoodTypes() {}

	public static final BlockSetType TURQUOISE_SET = BlockSetTypeBuilder.copyOf(BlockSetType.OAK)
			.register(HeavenDimension.id("turquoise"));

	public static final WoodType TURQUOISE = WoodTypeBuilder.copyOf(WoodType.OAK)
			.register(HeavenDimension.id("turquoise"), TURQUOISE_SET);
}
