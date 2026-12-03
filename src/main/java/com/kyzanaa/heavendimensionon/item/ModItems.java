package com.kyzanaa.heavendimensionon.item;

import com.kyzanaa.heavendimensionon.HeavenDimension;
import com.kyzanaa.heavendimensionon.block.ModBlocks;
import com.kyzanaa.heavendimensionon.entity.ModEntities;
import com.kyzanaa.heavendimensionon.world.structure.CrimsonCapitalIslandPiece;
import java.util.List;
import java.util.Optional;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Rarity;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.HoeItem;
import net.minecraft.world.item.PickaxeItem;
import net.minecraft.world.item.ShovelItem;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.HangingSignItem;
import net.minecraft.world.item.SignItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraft.world.level.block.Block;

public final class ModItems {
	private ModItems() {}

	// --- Blok esyalari -----------------------------------------------------
	public static final Item HEAVEN_GRASS_BLOCK = registerBlockItem("heaven_grass_block", ModBlocks.HEAVEN_GRASS_BLOCK);
	public static final Item HEAVEN_DIRT = registerBlockItem("heaven_dirt", ModBlocks.HEAVEN_DIRT);
	public static final Item HEAVEN_STONE = registerBlockItem("heaven_stone", ModBlocks.HEAVEN_STONE);
	public static final Item TURQUOISE_LOG = registerBlockItem("turquoise_log", ModBlocks.TURQUOISE_LOG);
	public static final Item TURQUOISE_PLANKS = registerBlockItem("turquoise_planks", ModBlocks.TURQUOISE_PLANKS);
	public static final Item GILDED_HEAVEN_PLANKS = registerBlockItem("gilded_heaven_planks", ModBlocks.GILDED_HEAVEN_PLANKS);
	public static final Item TURQUOISE_STAIRS = registerBlockItem("turquoise_stairs", ModBlocks.TURQUOISE_STAIRS);
	public static final Item TURQUOISE_SLAB = registerBlockItem("turquoise_slab", ModBlocks.TURQUOISE_SLAB);
	public static final Item TURQUOISE_FENCE = registerBlockItem("turquoise_fence", ModBlocks.TURQUOISE_FENCE);
	public static final Item TURQUOISE_FENCE_GATE = registerBlockItem("turquoise_fence_gate", ModBlocks.TURQUOISE_FENCE_GATE);
	public static final Item TURQUOISE_WOOD = registerBlockItem("turquoise_wood", ModBlocks.TURQUOISE_WOOD);
	public static final Item STRIPPED_TURQUOISE_LOG = registerBlockItem("stripped_turquoise_log", ModBlocks.STRIPPED_TURQUOISE_LOG);
	public static final Item STRIPPED_TURQUOISE_WOOD = registerBlockItem("stripped_turquoise_wood", ModBlocks.STRIPPED_TURQUOISE_WOOD);
	public static final Item TURQUOISE_DOOR = registerBlockItem("turquoise_door", ModBlocks.TURQUOISE_DOOR);
	public static final Item TURQUOISE_TRAPDOOR = registerBlockItem("turquoise_trapdoor", ModBlocks.TURQUOISE_TRAPDOOR);
	public static final Item TURQUOISE_PRESSURE_PLATE = registerBlockItem("turquoise_pressure_plate", ModBlocks.TURQUOISE_PRESSURE_PLATE);
	public static final Item TURQUOISE_BUTTON = registerBlockItem("turquoise_button", ModBlocks.TURQUOISE_BUTTON);
	public static final Item TURQUOISE_SIGN = register("turquoise_sign", new SignItem(
			new Item.Properties().stacksTo(16), ModBlocks.TURQUOISE_SIGN, ModBlocks.TURQUOISE_WALL_SIGN));
	public static final Item TURQUOISE_HANGING_SIGN = register("turquoise_hanging_sign", new HangingSignItem(
			ModBlocks.TURQUOISE_HANGING_SIGN, ModBlocks.TURQUOISE_WALL_HANGING_SIGN, new Item.Properties().stacksTo(16)));
	public static final Item TURQUOISE_BOAT = register("turquoise_boat", new TurquoiseBoatItem(false, new Item.Properties().stacksTo(1)));
	public static final Item TURQUOISE_CHEST_BOAT = register("turquoise_chest_boat", new TurquoiseBoatItem(true, new Item.Properties().stacksTo(1)));
	public static final Item HEAVEN_LEAVES = registerBlockItem("heaven_leaves", ModBlocks.HEAVEN_LEAVES);
	public static final Item CLOUD_BLOCK = registerBlockItem("cloud_block", ModBlocks.CLOUD_BLOCK);
	public static final Item TURQUOISE_SAPLING = registerBlockItem("turquoise_sapling", ModBlocks.TURQUOISE_SAPLING);

	// --- Kizil tas tugla ailesi (v1.1) ---
	public static final Item CRIMSON_STONE_BRICKS = registerBlockItem("crimson_stone_bricks", ModBlocks.CRIMSON_STONE_BRICKS);
	public static final Item CRACKED_CRIMSON_STONE_BRICKS = registerBlockItem("cracked_crimson_stone_bricks", ModBlocks.CRACKED_CRIMSON_STONE_BRICKS);
	public static final Item WEATHERED_CRIMSON_STONE_BRICKS = registerBlockItem("weathered_crimson_stone_bricks", ModBlocks.WEATHERED_CRIMSON_STONE_BRICKS);
	public static final Item CHISELED_CRIMSON_STONE_BRICKS = registerBlockItem("chiseled_crimson_stone_bricks", ModBlocks.CHISELED_CRIMSON_STONE_BRICKS);
	public static final Item CRIMSON_STONE_BRICK_SLAB = registerBlockItem("crimson_stone_brick_slab", ModBlocks.CRIMSON_STONE_BRICK_SLAB);
	public static final Item CRIMSON_STONE_BRICK_STAIRS = registerBlockItem("crimson_stone_brick_stairs", ModBlocks.CRIMSON_STONE_BRICK_STAIRS);
	public static final Item CRIMSON_STONE_BRICK_WALL = registerBlockItem("crimson_stone_brick_wall", ModBlocks.CRIMSON_STONE_BRICK_WALL);
	public static final Item CRIMSON_TOWER_LAMP = registerBlockItem("crimson_tower_lamp", ModBlocks.CRIMSON_TOWER_LAMP);

	// --- Celestite (v1.3) ---
	public static final Item CELESTITE_ORE = registerBlockItem("celestite_ore", ModBlocks.CELESTITE_ORE);
	public static final Item CELESTITE_BLOCK = registerBlockItem("celestite_block", ModBlocks.CELESTITE_BLOCK);
	public static final Item CELESTITE_CRYSTAL = register("celestite_crystal", new Item(new Item.Properties()));
	public static final Item CELESTITE_INGOT = register("celestite_ingot", new Item(new Item.Properties()));
	public static final Item CELESTITE_SWORD = register("celestite_sword", new SwordItem(ModToolTiers.CELESTITE,
			new Item.Properties().attributes(SwordItem.createAttributes(ModToolTiers.CELESTITE, 3, -2.4F))));
	public static final Item CELESTITE_PICKAXE = register("celestite_pickaxe", new PickaxeItem(ModToolTiers.CELESTITE,
			new Item.Properties().attributes(PickaxeItem.createAttributes(ModToolTiers.CELESTITE, 1.0F, -2.8F))));
	public static final Item CELESTITE_AXE = register("celestite_axe", new AxeItem(ModToolTiers.CELESTITE,
			new Item.Properties().attributes(AxeItem.createAttributes(ModToolTiers.CELESTITE, 5.0F, -3.0F))));
	public static final Item CELESTITE_SHOVEL = register("celestite_shovel", new ShovelItem(ModToolTiers.CELESTITE,
			new Item.Properties().attributes(ShovelItem.createAttributes(ModToolTiers.CELESTITE, 1.5F, -3.0F))));
	public static final Item CELESTITE_HOE = register("celestite_hoe", new HoeItem(ModToolTiers.CELESTITE,
			new Item.Properties().attributes(HoeItem.createAttributes(ModToolTiers.CELESTITE, -3.0F, 0.0F))));
	public static final Item CELESTITE_HELMET = register("celestite_helmet", new ArmorItem(ModArmorMaterials.CELESTITE,
			ArmorItem.Type.HELMET, new Item.Properties().durability(ArmorItem.Type.HELMET.getDurability(35))));
	public static final Item CELESTITE_CHESTPLATE = register("celestite_chestplate", new ArmorItem(ModArmorMaterials.CELESTITE,
			ArmorItem.Type.CHESTPLATE, new Item.Properties().durability(ArmorItem.Type.CHESTPLATE.getDurability(35))));
	public static final Item CELESTITE_LEGGINGS = register("celestite_leggings", new ArmorItem(ModArmorMaterials.CELESTITE,
			ArmorItem.Type.LEGGINGS, new Item.Properties().durability(ArmorItem.Type.LEGGINGS.getDurability(35))));
	public static final Item CELESTITE_BOOTS = register("celestite_boots", new ArmorItem(ModArmorMaterials.CELESTITE,
			ArmorItem.Type.BOOTS, new Item.Properties().durability(ArmorItem.Type.BOOTS.getDurability(35))));

	// --- Ozel esyalar --------------------------------------------------------
	/** Tatli yemis degerleri (2 aclik, 0.1 doygunluk), her zaman yenilebilir, 0.5 sn: 3 sn Hiz III (%100) + 3 sn Korluk (%10). */
	public static final FoodProperties HEAVEN_CANDY_FOOD = new FoodProperties(
			2, 0.1F, true, 0.5F, Optional.empty(),
			List.of(
					new FoodProperties.PossibleEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 60, 2), 1.0F),
					new FoodProperties.PossibleEffect(new MobEffectInstance(MobEffects.BLINDNESS, 60, 0), 0.1F)));

	public static final Item HEAVEN_CANDY = register("heaven_candy", new Item(new Item.Properties().food(HEAVEN_CANDY_FOOD)));
	public static final Item HEAVEN_FEATHER = register("heaven_feather", new Item(new Item.Properties()));
	public static final Item HEAVEN_BOOTS = register("heaven_boots", new HeavenBootsItem(
			ModArmorMaterials.HEAVEN, new Item.Properties().durability(ArmorItem.Type.BOOTS.getDurability(25))));
	public static final Item CLOUD_BRIDGE_ORB = register("cloud_bridge_orb", new CloudBridgeOrbItem(new Item.Properties().stacksTo(16)));
	/** Boss'un biraktigi anahtar: zirve sandigi bu ada sahip esya ile acilir (vanilla kilit kurali). */
	public static final Item CRIMSON_WARDEN_KEY = register("crimson_warden_key", new Item(new Item.Properties().stacksTo(1)
			.rarity(Rarity.EPIC)
			.component(DataComponents.CUSTOM_NAME, Component.literal(CrimsonCapitalIslandPiece.KEY_NAME).withStyle(style -> style.withItalic(false).withColor(0xFF5A5A)))));
	public static final Item LIGHT_HORN = register("light_horn", new LightHornItem(new Item.Properties().stacksTo(1)));

	// --- Yumurtalar --------------------------------------------------------
	public static final Item CLOUD_SHEEP_SPAWN_EGG = register("cloud_sheep_spawn_egg",
			new SpawnEggItem(ModEntities.CLOUD_SHEEP, 0xFFFFFF, 0xFFD65A, new Item.Properties()));
	public static final Item HEAVEN_BIRD_SPAWN_EGG = register("heaven_bird_spawn_egg",
			new SpawnEggItem(ModEntities.HEAVEN_BIRD, 0x40E0D0, 0xFFD65A, new Item.Properties()));
	public static final Item LIGHT_DEER_SPAWN_EGG = register("light_deer_spawn_egg",
			new SpawnEggItem(ModEntities.LIGHT_DEER, 0xF2F6FF, 0xFFD65A, new Item.Properties()));
	public static final Item CRIMSON_WARDEN_SPAWN_EGG = register("crimson_warden_spawn_egg",
			new SpawnEggItem(ModEntities.CRIMSON_TOWER_BOSS, 0x5A1420, 0xFF6A3C, new Item.Properties()));
	public static final Item GOLDEN_SKY_GOLEM_SPAWN_EGG = register("golden_sky_golem_spawn_egg",
			new SpawnEggItem(ModEntities.GOLDEN_SKY_GOLEM, 0xE8B830, 0xAAF0FF, new Item.Properties()));

	private static <T extends Item> T register(String name, T item) {
		return Registry.register(BuiltInRegistries.ITEM, HeavenDimension.id(name), item);
	}

	private static Item registerBlockItem(String name, Block block) {
		return register(name, new BlockItem(block, new Item.Properties()));
	}

	/** Sinifin yuklenmesini (ve esyalarin kaydini) tetikler. */
	public static void register() {
		HeavenDimension.LOGGER.info("Cennet esyalari kaydedildi.");
	}
}
