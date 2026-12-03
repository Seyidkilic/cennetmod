package com.kyzanaa.heavendimensionon.item;

import com.kyzanaa.heavendimensionon.HeavenDimension;
import com.kyzanaa.heavendimensionon.block.ModBlocks;
import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;

public final class ModItemGroups {
	private ModItemGroups() {}

	public static final ResourceKey<CreativeModeTab> HEAVEN_DIMENSION_TAB_KEY =
			ResourceKey.create(Registries.CREATIVE_MODE_TAB, HeavenDimension.id("heaven_dimension"));

	public static final CreativeModeTab HEAVEN_DIMENSION_TAB = Registry.register(
			BuiltInRegistries.CREATIVE_MODE_TAB,
			HEAVEN_DIMENSION_TAB_KEY,
			FabricItemGroup.builder()
					.title(Component.translatable("itemGroup.heavendimension.heaven_dimension"))
					.icon(() -> new ItemStack(ModBlocks.HEAVEN_GRASS_BLOCK))
					.displayItems((parameters, output) -> {
						// Bloklar
						output.accept(ModItems.HEAVEN_GRASS_BLOCK);
						output.accept(ModItems.HEAVEN_DIRT);
						output.accept(ModItems.HEAVEN_STONE);
						output.accept(ModItems.TURQUOISE_LOG);
						output.accept(ModItems.TURQUOISE_WOOD);
						output.accept(ModItems.STRIPPED_TURQUOISE_LOG);
						output.accept(ModItems.STRIPPED_TURQUOISE_WOOD);
						output.accept(ModItems.TURQUOISE_PLANKS);
						output.accept(ModItems.GILDED_HEAVEN_PLANKS);
						output.accept(ModItems.TURQUOISE_STAIRS);
						output.accept(ModItems.TURQUOISE_SLAB);
						output.accept(ModItems.TURQUOISE_FENCE);
						output.accept(ModItems.TURQUOISE_FENCE_GATE);
						output.accept(ModItems.TURQUOISE_DOOR);
						output.accept(ModItems.TURQUOISE_TRAPDOOR);
						output.accept(ModItems.TURQUOISE_PRESSURE_PLATE);
						output.accept(ModItems.TURQUOISE_BUTTON);
						output.accept(ModItems.TURQUOISE_SIGN);
						output.accept(ModItems.TURQUOISE_HANGING_SIGN);
						output.accept(ModItems.TURQUOISE_BOAT);
						output.accept(ModItems.TURQUOISE_CHEST_BOAT);
						output.accept(ModItems.HEAVEN_LEAVES);
						output.accept(ModItems.TURQUOISE_SAPLING);
						output.accept(ModItems.CLOUD_BLOCK);
						output.accept(ModItems.CRIMSON_STONE_BRICKS);
						output.accept(ModItems.CRACKED_CRIMSON_STONE_BRICKS);
						output.accept(ModItems.WEATHERED_CRIMSON_STONE_BRICKS);
						output.accept(ModItems.CHISELED_CRIMSON_STONE_BRICKS);
						output.accept(ModItems.CRIMSON_STONE_BRICK_SLAB);
						output.accept(ModItems.CRIMSON_STONE_BRICK_STAIRS);
						output.accept(ModItems.CRIMSON_STONE_BRICK_WALL);
						output.accept(ModItems.CRIMSON_TOWER_LAMP);
						// Celestite
						output.accept(ModItems.CELESTITE_ORE);
						output.accept(ModItems.CELESTITE_BLOCK);
						output.accept(ModItems.CELESTITE_CRYSTAL);
						output.accept(ModItems.CELESTITE_INGOT);
						output.accept(ModItems.CELESTITE_SWORD);
						output.accept(ModItems.CELESTITE_PICKAXE);
						output.accept(ModItems.CELESTITE_AXE);
						output.accept(ModItems.CELESTITE_SHOVEL);
						output.accept(ModItems.CELESTITE_HOE);
						output.accept(ModItems.CELESTITE_HELMET);
						output.accept(ModItems.CELESTITE_CHESTPLATE);
						output.accept(ModItems.CELESTITE_LEGGINGS);
						output.accept(ModItems.CELESTITE_BOOTS);
						// Esyalar
						output.accept(ModItems.HEAVEN_CANDY);
						output.accept(ModItems.HEAVEN_FEATHER);
						output.accept(ModItems.HEAVEN_BOOTS);
						output.accept(ModItems.CLOUD_BRIDGE_ORB);
						output.accept(ModItems.LIGHT_HORN);
						output.accept(ModItems.CRIMSON_WARDEN_KEY);
						// Yumurtalar
						output.accept(ModItems.CLOUD_SHEEP_SPAWN_EGG);
						output.accept(ModItems.HEAVEN_BIRD_SPAWN_EGG);
						output.accept(ModItems.LIGHT_DEER_SPAWN_EGG);
						output.accept(ModItems.CRIMSON_WARDEN_SPAWN_EGG);
						output.accept(ModItems.GOLDEN_SKY_GOLEM_SPAWN_EGG);
					})
					.build());

	/** Sinifin yuklenmesini (ve sekmenin kaydini) tetikler. */
	public static void register() {
		HeavenDimension.LOGGER.info("Cennet yaratici sekmesi kaydedildi.");
	}
}
