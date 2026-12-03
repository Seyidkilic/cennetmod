package com.kyzanaa.heavendimensionon.item;

import com.kyzanaa.heavendimensionon.HeavenDimension;
import java.util.EnumMap;
import java.util.List;
import net.minecraft.Util;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.crafting.Ingredient;

public final class ModArmorMaterials {
	private ModArmorMaterials() {}

	/** Doku: assets/heavendimension/textures/models/armor/heaven_layer_1.png */
	public static final Holder<ArmorMaterial> HEAVEN = Registry.registerForHolder(
			BuiltInRegistries.ARMOR_MATERIAL,
			HeavenDimension.id("heaven"),
			new ArmorMaterial(
					Util.make(new EnumMap<>(ArmorItem.Type.class), map -> {
						map.put(ArmorItem.Type.BOOTS, 2);
						map.put(ArmorItem.Type.LEGGINGS, 4);
						map.put(ArmorItem.Type.CHESTPLATE, 5);
						map.put(ArmorItem.Type.HELMET, 2);
						map.put(ArmorItem.Type.BODY, 5);
					}),
					15,
					SoundEvents.ARMOR_EQUIP_GOLD,
					() -> Ingredient.of(ModItems.HEAVEN_FEATHER),
					List.of(new ArmorMaterial.Layer(HeavenDimension.id("heaven"))),
					0.0F,
					0.0F));

	/** Celestite: elmasin biraz ustu (dayaniklilik carpani 35, sertlik 2.5), yuksek buyu verimi; efekt yok. Doku: textures/models/armor/celestite_layer_1/2.png */
	public static final Holder<ArmorMaterial> CELESTITE = Registry.registerForHolder(
			BuiltInRegistries.ARMOR_MATERIAL,
			HeavenDimension.id("celestite"),
			new ArmorMaterial(
					Util.make(new EnumMap<>(ArmorItem.Type.class), map -> {
						map.put(ArmorItem.Type.BOOTS, 3);
						map.put(ArmorItem.Type.LEGGINGS, 6);
						map.put(ArmorItem.Type.CHESTPLATE, 8);
						map.put(ArmorItem.Type.HELMET, 3);
						map.put(ArmorItem.Type.BODY, 11);
					}),
					20,
					SoundEvents.ARMOR_EQUIP_DIAMOND,
					() -> Ingredient.of(ModItems.CELESTITE_INGOT),
					List.of(new ArmorMaterial.Layer(HeavenDimension.id("celestite"))),
					2.5F,
					0.0F));
}
