package com.kyzanaa.heavendimensionon.world.structure;

import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.block.entity.BlockEntity;

/** Vanilla spawner blok varligini NBT uzerinden ayarlar (1.21.1'de aralik icin ayarlayici yoktur). */
public final class TowerSpawners {
	private TowerSpawners() {}

	/** Spawner'i verilen canliya ayarlar; range = 0 -> uykuda (hicbir oyuncu o kadar yakin olamaz). */
	public static void configure(BlockEntity spawner, EntityType<?> type, int range, HolderLookup.Provider registries) {
		CompoundTag tag = spawner.saveWithFullMetadata(registries);
		CompoundTag entity = new CompoundTag();
		entity.putString("id", BuiltInRegistries.ENTITY_TYPE.getKey(type).toString());
		// Cennet boyutunun karanlik kurali yuzunden (isik siniri 0) lambali katlarda spawn olmasin diye isik kurali gevsetilir.
		CompoundTag light = new CompoundTag();
		light.putInt("min_inclusive", 0);
		light.putInt("max_inclusive", 15);
		CompoundTag rules = new CompoundTag();
		rules.put("block_light_limit", light.copy());
		rules.put("sky_light_limit", light.copy());
		CompoundTag spawnData = new CompoundTag();
		spawnData.put("entity", entity);
		spawnData.put("custom_spawn_rules", rules);
		tag.put("SpawnData", spawnData);
		tag.remove("SpawnPotentials");
		tag.putShort("RequiredPlayerRange", (short) range);
		tag.putShort("SpawnRange", (short) 5);
		tag.putShort("SpawnCount", (short) 2);
		tag.putShort("MaxNearbyEntities", (short) 6);
		tag.putShort("MinSpawnDelay", (short) 200);
		tag.putShort("MaxSpawnDelay", (short) 500);
		spawner.loadWithComponents(tag, registries);
		spawner.setChanged();
	}

	/** Mevcut spawner'in yalnizca oyuncu menzilini degistirir (uyandirma). */
	public static void setRange(BlockEntity spawner, int range, HolderLookup.Provider registries) {
		CompoundTag tag = spawner.saveWithFullMetadata(registries);
		tag.putShort("RequiredPlayerRange", (short) range);
		spawner.loadWithComponents(tag, registries);
		spawner.setChanged();
	}
}
