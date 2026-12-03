package com.kyzanaa.heavendimensionon;

import com.kyzanaa.heavendimensionon.block.ModBlockEntities;
import com.kyzanaa.heavendimensionon.block.ModBlocks;
import com.kyzanaa.heavendimensionon.entity.ModEntities;
import com.kyzanaa.heavendimensionon.item.ModItemGroups;
import com.kyzanaa.heavendimensionon.item.ModItems;
import com.kyzanaa.heavendimensionon.portal.HeavenPortalHandler;
import com.kyzanaa.heavendimensionon.villager.ModVillagers;
import com.kyzanaa.heavendimensionon.world.structure.ModStructures;
import com.kyzanaa.heavendimensionon.world.structure.SummitChestProtection;
import net.fabricmc.api.ModInitializer;

import net.minecraft.resources.ResourceLocation;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class HeavenDimension implements ModInitializer {
	public static final String MOD_ID = "heavendimension";

	// This logger is used to write text to the console and the log file.
	// It is considered best practice to use your mod id as the logger's name.
	// That way, it's clear which mod wrote info, warnings, and errors.
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	@Override
	public void onInitialize() {
		// Sira onemli: bloklar -> canlilar -> esyalar (BlockItem, yumurtalar) -> yaratici sekme -> portal olayi.
		ModBlocks.register();
		ModBlockEntities.register();
		ModEntities.register();
		ModStructures.register();
		SummitChestProtection.register();
		ModItems.register();
		ModItemGroups.register();
		ModVillagers.register();
		HeavenPortalHandler.register();

		LOGGER.info("Heaven Dimension yuklendi.");
	}

	public static ResourceLocation id(String path) {
		return ResourceLocation.fromNamespaceAndPath(MOD_ID, path);
	}
}
