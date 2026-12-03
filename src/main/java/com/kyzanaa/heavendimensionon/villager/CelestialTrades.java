package com.kyzanaa.heavendimensionon.villager;

import com.kyzanaa.heavendimensionon.item.ModItems;
import java.util.List;
import java.util.Optional;
import java.util.function.Function;
import net.fabricmc.fabric.api.object.builder.v1.trade.TradeOfferHelper;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.npc.VillagerProfession;
import net.minecraft.world.entity.npc.VillagerTrades;
import net.minecraft.world.item.EnchantedBookItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.Potion;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentInstance;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.item.trading.ItemCost;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.level.ItemLike;

/**
 * Goksel koylu ticaret havuzlari. Vanilla davranisi: her seviyede havuzdan 2 rastgele takas secilir
 * ({@code Villager.updateTrades}), yani ayni meslekteki iki koylu farkli takaslar sunar. Her takasin maxUses degeri sinirlidir;
 * hicbir takas celestite kristali veya altin GERI VERMEZ (sonsuz dongu yok). Para birimi: celestite kristali (alt seviyelerde altin).
 */
final class CelestialTrades {
	private CelestialTrades() {}

	private static final float MULT = 0.05F;

	private record Listing(ItemCost a, Optional<ItemCost> b, Function<Entity, ItemStack> result, int maxUses, int xp) implements VillagerTrades.ItemListing {
		@Override
		public MerchantOffer getOffer(Entity trader, RandomSource random) {
			return new MerchantOffer(this.a, this.b, this.result.apply(trader), this.maxUses, this.xp, MULT);
		}
	}

	private static ItemCost crystal(int n) {
		return new ItemCost(ModItems.CELESTITE_CRYSTAL, n);
	}

	private static ItemCost gold(int n) {
		return new ItemCost(Items.GOLD_INGOT, n);
	}

	/** n kristal -> esya (count adet). */
	private static VillagerTrades.ItemListing c(int n, ItemLike out, int count, int uses, int xp) {
		return new Listing(crystal(n), Optional.empty(), e -> new ItemStack(out, count), uses, xp);
	}

	/** n altin -> esya. */
	private static VillagerTrades.ItemListing g(int n, ItemLike out, int count, int uses, int xp) {
		return new Listing(gold(n), Optional.empty(), e -> new ItemStack(out, count), uses, xp);
	}

	private static VillagerTrades.ItemListing potion(int n, Holder<Potion> potion, int uses, int xp) {
		return new Listing(crystal(n), Optional.empty(), e -> PotionContents.createItemStack(Items.POTION, potion), uses, xp);
	}

	/** n kristal + 1 kitap -> buyulu kitap. */
	private static VillagerTrades.ItemListing book(int n, ResourceKey<Enchantment> key, int level, int uses, int xp) {
		return new Listing(crystal(n), Optional.of(new ItemCost(Items.BOOK, 1)), e -> {
			Holder<Enchantment> holder = e.level().registryAccess().registryOrThrow(Registries.ENCHANTMENT).getHolderOrThrow(key);
			return EnchantedBookItem.createForEnchantment(new EnchantmentInstance(holder, level));
		}, uses, xp);
	}

	private static void add(VillagerProfession profession, int level, VillagerTrades.ItemListing... pool) {
		TradeOfferHelper.registerVillagerOffers(profession, level, factories -> factories.addAll(List.of(pool)));
	}

	static void register() {
		// ---------------- Gokyuzu Demircisi ----------------
		VillagerProfession smith = ModVillagers.SKY_BLACKSMITH;
		add(smith, 1, g(5, Items.IRON_SWORD, 1, 8, 2), g(4, Items.IRON_PICKAXE, 1, 8, 2), g(3, Items.IRON_SHOVEL, 1, 10, 2),
				g(6, Items.IRON_HELMET, 1, 6, 2), c(2, Items.SHIELD, 1, 6, 2));
		add(smith, 2, c(4, Items.IRON_CHESTPLATE, 1, 6, 5), c(3, Items.IRON_LEGGINGS, 1, 6, 5), c(3, Items.IRON_BOOTS, 1, 6, 5),
				c(4, Items.ANVIL, 1, 3, 5), c(2, Items.SMITHING_TABLE, 1, 4, 5));
		add(smith, 3, c(10, Items.DIAMOND_SWORD, 1, 4, 10), c(10, Items.DIAMOND_PICKAXE, 1, 4, 10), c(9, Items.DIAMOND_AXE, 1, 4, 10),
				c(6, Items.DIAMOND_SHOVEL, 1, 4, 10), c(3, Items.GRINDSTONE, 1, 4, 10));
		add(smith, 4, c(16, ModItems.CELESTITE_SHOVEL, 1, 2, 15), c(16, ModItems.CELESTITE_HOE, 1, 2, 15), c(18, ModItems.CELESTITE_AXE, 1, 2, 15),
				c(20, ModItems.CELESTITE_HELMET, 1, 2, 15), c(14, Items.DIAMOND_CHESTPLATE, 1, 3, 15));
		add(smith, 5, c(24, ModItems.CELESTITE_SWORD, 1, 2, 30), c(22, ModItems.CELESTITE_PICKAXE, 1, 2, 30), c(28, ModItems.CELESTITE_CHESTPLATE, 1, 1, 30),
				c(26, ModItems.CELESTITE_LEGGINGS, 1, 1, 30), c(18, ModItems.CELESTITE_BOOTS, 1, 2, 30));

		// ---------------- Simyaci ----------------
		VillagerProfession alchemist = ModVillagers.ALCHEMIST;
		add(alchemist, 1, potion(2, Potions.SLOW_FALLING, 6, 2), potion(3, Potions.HEALING, 6, 2), potion(3, Potions.SWIFTNESS, 6, 2),
				c(2, Items.GLOWSTONE_DUST, 4, 8, 2), c(2, Items.BLAZE_POWDER, 2, 8, 2));
		add(alchemist, 2, potion(4, Potions.REGENERATION, 5, 5), potion(4, Potions.SWIFTNESS, 5, 5), potion(4, Potions.SLOW_FALLING, 5, 5),
				c(3, Items.BLAZE_POWDER, 4, 6, 5), c(4, Items.GLOWSTONE_DUST, 8, 6, 5));
		add(alchemist, 3, potion(5, Potions.STRONG_HEALING, 4, 10), potion(6, Potions.REGENERATION, 4, 10), c(6, Items.ENDER_PEARL, 1, 3, 10),
				potion(5, Potions.LONG_SLOW_FALLING, 4, 10), c(5, Items.GLOWSTONE, 4, 6, 10));
		add(alchemist, 4, c(8, Items.ENDER_PEARL, 2, 3, 15), potion(7, Potions.STRONG_SWIFTNESS, 3, 15), potion(8, Potions.STRONG_REGENERATION, 3, 15),
				potion(7, Potions.LONG_SLOW_FALLING, 3, 15), c(6, Items.BLAZE_POWDER, 8, 4, 15));
		add(alchemist, 5, c(10, Items.ENDER_PEARL, 3, 2, 30), potion(9, Potions.LONG_REGENERATION, 3, 30), potion(10, Potions.STRONG_HEALING, 3, 30),
				potion(8, Potions.LONG_SWIFTNESS, 3, 30), c(9, Items.GLOWSTONE, 8, 3, 30));

		// ---------------- Kutuphaneci ----------------
		VillagerProfession librarian = ModVillagers.CELESTIAL_LIBRARIAN;
		add(librarian, 1, book(6, Enchantments.FEATHER_FALLING, 2, 3, 3), book(6, Enchantments.PROTECTION, 1, 3, 3), book(7, Enchantments.UNBREAKING, 1, 3, 3),
				c(6, Items.BOOKSHELF, 2, 6, 2), c(4, Items.LANTERN, 4, 8, 2));
		add(librarian, 2, book(10, Enchantments.PROTECTION, 2, 3, 6), book(10, Enchantments.UNBREAKING, 2, 3, 6), book(12, Enchantments.EFFICIENCY, 2, 3, 6),
				book(11, Enchantments.FEATHER_FALLING, 3, 3, 6), c(8, Items.BOOKSHELF, 4, 6, 4));
		add(librarian, 3, book(16, Enchantments.EFFICIENCY, 3, 2, 12), book(16, Enchantments.PROTECTION, 3, 2, 12), book(18, Enchantments.UNBREAKING, 3, 2, 12),
				book(18, Enchantments.FORTUNE, 1, 2, 12), c(10, Items.LANTERN, 8, 6, 6));
		add(librarian, 4, book(22, Enchantments.EFFICIENCY, 4, 2, 20), book(22, Enchantments.PROTECTION, 4, 2, 20), book(24, Enchantments.FORTUNE, 2, 2, 20),
				book(20, Enchantments.FEATHER_FALLING, 4, 2, 20), c(14, Items.BOOKSHELF, 8, 4, 10));
		add(librarian, 5, book(28, Enchantments.FORTUNE, 3, 1, 30), book(30, Enchantments.MENDING, 1, 1, 30), book(30, Enchantments.EFFICIENCY, 5, 1, 30),
				book(26, Enchantments.PROTECTION, 4, 1, 30), book(24, Enchantments.UNBREAKING, 3, 1, 30));

		// ---------------- Mimar ----------------
		VillagerProfession architect = ModVillagers.ARCHITECT;
		add(architect, 1, c(2, ModItems.GILDED_HEAVEN_PLANKS, 4, 8, 2), c(2, ModItems.TURQUOISE_PLANKS, 12, 8, 2), c(2, ModItems.TURQUOISE_SLAB, 8, 8, 2),
				c(2, Items.CHISELED_STONE_BRICKS, 6, 8, 2), c(3, ModItems.TURQUOISE_STAIRS, 8, 8, 2));
		add(architect, 2, c(3, ModItems.CRIMSON_STONE_BRICKS, 12, 8, 5), c(3, ModItems.CHISELED_CRIMSON_STONE_BRICKS, 6, 8, 5), c(4, ModItems.TURQUOISE_FENCE, 8, 8, 5),
				c(4, Items.CHISELED_QUARTZ_BLOCK, 4, 6, 5), c(3, ModItems.CRIMSON_STONE_BRICK_STAIRS, 8, 8, 5));
		add(architect, 3, c(5, ModItems.GILDED_HEAVEN_PLANKS, 8, 6, 10), c(5, ModItems.CRIMSON_STONE_BRICK_WALL, 8, 6, 10), c(6, ModItems.TURQUOISE_DOOR, 3, 6, 10),
				c(6, Items.CHISELED_DEEPSLATE, 4, 6, 10), c(5, ModItems.CRIMSON_STONE_BRICK_SLAB, 12, 6, 10));
		add(architect, 4, c(8, ModItems.TURQUOISE_LOG, 16, 6, 15), c(8, Items.CHISELED_POLISHED_BLACKSTONE, 6, 6, 15), c(9, ModItems.GILDED_HEAVEN_PLANKS, 16, 4, 15),
				c(8, ModItems.CRIMSON_STONE_BRICKS, 32, 4, 15), c(7, ModItems.CHISELED_CRIMSON_STONE_BRICKS, 12, 6, 15));
		add(architect, 5, c(12, ModItems.CELESTITE_BLOCK, 1, 2, 30), c(10, ModItems.GILDED_HEAVEN_PLANKS, 32, 3, 30), c(10, ModItems.CHISELED_CRIMSON_STONE_BRICKS, 16, 4, 30),
				c(11, Items.CHISELED_QUARTZ_BLOCK, 16, 3, 30), c(9, ModItems.TURQUOISE_PLANKS, 48, 4, 30));
	}
}
