package com.kyzanaa.heavendimensionon.block;

import com.kyzanaa.heavendimensionon.HeavenDimension;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.entity.BlockEntityType;

public final class ModBlockEntities {
	private ModBlockEntities() {}

	public static final BlockEntityType<CrimsonTowerCoreBlockEntity> CRIMSON_TOWER_CORE = Registry.register(
			BuiltInRegistries.BLOCK_ENTITY_TYPE, HeavenDimension.id("crimson_tower_core"),
			BlockEntityType.Builder.of(CrimsonTowerCoreBlockEntity::new, ModBlocks.CRIMSON_TOWER_CORE).build(null));

	/** Sinifin yuklenmesini (ve kaydi) tetikler. */
	public static void register() {
		HeavenDimension.LOGGER.info("Cennet blok varliklari kaydedildi.");
	}
}
