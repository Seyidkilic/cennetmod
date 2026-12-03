package com.kyzanaa.heavendimensionon.item;

import com.kyzanaa.heavendimensionon.HeavenDimension;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.block.Block;

/**
 * Celestite arac seviyesi: elmasin biraz ustu, netheritin biraz alti (elmas 1561/8.0/3.0/10, netherit 2031/9.0/4.0/15).
 * Pasif efekt, hiz bonusu veya ucus YOK; yalnizca sayisal degerler.
 */
public final class ModToolTiers {
	private ModToolTiers() {}

	/** Netherit gibi her blogu kirabilir (etiket bos); dosya: data/heavendimension/tags/block/incorrect_for_celestite_tool.json */
	public static final TagKey<Block> INCORRECT_FOR_CELESTITE = TagKey.create(Registries.BLOCK, HeavenDimension.id("incorrect_for_celestite_tool"));

	public static final Tier CELESTITE = new Tier() {
		@Override
		public int getUses() {
			return 1800;
		}

		@Override
		public float getSpeed() {
			return 8.5F;
		}

		@Override
		public float getAttackDamageBonus() {
			return 3.5F;
		}

		@Override
		public TagKey<Block> getIncorrectBlocksForDrops() {
			return INCORRECT_FOR_CELESTITE;
		}

		@Override
		public int getEnchantmentValue() {
			return 22;
		}

		@Override
		public Ingredient getRepairIngredient() {
			return Ingredient.of(ModItems.CELESTITE_INGOT);
		}
	};
}
