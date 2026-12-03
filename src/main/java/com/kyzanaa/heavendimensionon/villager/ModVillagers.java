package com.kyzanaa.heavendimensionon.villager;

import com.google.common.collect.ImmutableSet;
import com.kyzanaa.heavendimensionon.HeavenDimension;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.npc.VillagerProfession;
import net.minecraft.world.entity.npc.VillagerType;

/**
 * Goksel koylu: ozel koylu tipi + 4 meslek. Meslekler is blogu/POI kullanmaz (Saturn Koyu'nde dogrudan olusturulur);
 * boylece oyuncu bunlari baska bir mesleğe donusturemez ve issiz koylu bu mesleklere gecemez.
 * Dokular: textures/entity/villager/type/celestial.png, textures/entity/villager/profession/&lt;meslek&gt;.png
 * ve textures/entity/villager/profession_level/*.png (bkz. client mixin).
 */
public final class ModVillagers {
	private ModVillagers() {}

	public static final VillagerType CELESTIAL = Registry.register(BuiltInRegistries.VILLAGER_TYPE, HeavenDimension.id("celestial"), new VillagerType("celestial"));

	public static final VillagerProfession SKY_BLACKSMITH = profession("sky_blacksmith");
	public static final VillagerProfession ALCHEMIST = profession("alchemist");
	public static final VillagerProfession CELESTIAL_LIBRARIAN = profession("celestial_librarian");
	public static final VillagerProfession ARCHITECT = profession("architect");

	public static final VillagerProfession[] PROFESSIONS = {SKY_BLACKSMITH, ALCHEMIST, CELESTIAL_LIBRARIAN, ARCHITECT};

	private static VillagerProfession profession(String name) {
		return Registry.register(BuiltInRegistries.VILLAGER_PROFESSION, HeavenDimension.id(name),
				new VillagerProfession(name, holder -> false, holder -> false, ImmutableSet.of(), ImmutableSet.of(), null));
	}

	/** Sinifin yuklenmesini ve ticaret havuzlarinin kaydini tetikler. */
	public static void register() {
		CelestialTrades.register();
		HeavenDimension.LOGGER.info("Goksel koylu meslekleri kaydedildi.");
	}
}
