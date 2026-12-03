package com.kyzanaa.heavendimensionon.entity;

import com.kyzanaa.heavendimensionon.HeavenDimension;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import com.kyzanaa.heavendimensionon.world.structure.CrimsonCapitalIslandPiece;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.SpawnPlacementTypes;
import net.minecraft.world.entity.SpawnPlacements;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.animal.Parrot;
import net.minecraft.world.entity.animal.Sheep;
import net.minecraft.world.entity.animal.horse.AbstractChestedHorse;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureStart;

public final class ModEntities {
	private ModEntities() {}

	public static final EntityType<CloudSheepEntity> CLOUD_SHEEP = register("cloud_sheep",
			EntityType.Builder.of(CloudSheepEntity::new, MobCategory.CREATURE)
					.sized(0.9F, 1.3F)
					.eyeHeight(1.235F)
					.passengerAttachments(1.2375F)
					.clientTrackingRange(10));

	public static final EntityType<HeavenBirdEntity> HEAVEN_BIRD = register("heaven_bird",
			EntityType.Builder.of(HeavenBirdEntity::new, MobCategory.CREATURE)
					.sized(0.5F, 1.0F)
					.passengerAttachments(0.5F)
					.clientTrackingRange(8));

	public static final EntityType<LightDeerEntity> LIGHT_DEER = register("light_deer",
			EntityType.Builder.of(LightDeerEntity::new, MobCategory.CREATURE)
					.sized(0.9F, 1.5F)
					.eyeHeight(1.3F)
					.passengerAttachments(1.1F)
					.clientTrackingRange(10));

	public static final EntityType<CloudBridgeOrbEntity> CLOUD_BRIDGE_ORB = register("cloud_bridge_orb",
			EntityType.Builder.<CloudBridgeOrbEntity>of(CloudBridgeOrbEntity::new, MobCategory.MISC)
					.sized(0.25F, 0.25F)
					.clientTrackingRange(4)
					.updateInterval(10));

	public static final EntityType<TurquoiseBoatEntity> TURQUOISE_BOAT = register("turquoise_boat",
			EntityType.Builder.<TurquoiseBoatEntity>of(TurquoiseBoatEntity::new, MobCategory.MISC)
					.sized(1.375F, 0.5625F)
					.eyeHeight(0.5625F)
					.clientTrackingRange(10));

	public static final EntityType<TurquoiseChestBoatEntity> TURQUOISE_CHEST_BOAT = register("turquoise_chest_boat",
			EntityType.Builder.<TurquoiseChestBoatEntity>of(TurquoiseChestBoatEntity::new, MobCategory.MISC)
					.sized(1.375F, 0.5625F)
					.eyeHeight(0.5625F)
					.clientTrackingRange(10));

	public static final EntityType<CrimsonWardenEntity> CRIMSON_TOWER_BOSS = register("crimson_tower_boss",
			EntityType.Builder.of(CrimsonWardenEntity::new, MobCategory.MONSTER)
					.sized(1.5F, 3.2F)
					.eyeHeight(2.8F)
					.fireImmune()
					.clientTrackingRange(10));

	public static final EntityType<GoldenSkyGolemEntity> GOLDEN_SKY_GOLEM = register("golden_sky_golem",
			EntityType.Builder.of(GoldenSkyGolemEntity::new, MobCategory.MISC)
					.sized(1.4F, 2.7F)
					.clientTrackingRange(10));

	private static <T extends Entity> EntityType<T> register(String name, EntityType.Builder<T> builder) {
		ResourceLocation id = HeavenDimension.id(name);
		return Registry.register(BuiltInRegistries.ENTITY_TYPE, id, builder.build(name));
	}

	private static final ResourceKey<Structure> CAPITAL_STRUCTURE = ResourceKey.create(Registries.STRUCTURE, HeavenDimension.id("crimson_capital_island"));

	/**
	 * Pasif canlilar (bulut koyunu, isik geyigi, cennet kusu) baskent adasinin icinde (kale avlusu) dogal dogmaz;
	 * Saturn halkasinda ve siradan yuzen adalarda normal hayvan kurallari gecerlidir.
	 */
	private static boolean checkPassiveSpawn(EntityType<? extends Animal> type, ServerLevelAccessor level, MobSpawnType reason, BlockPos pos, RandomSource random) {
		if (!Animal.checkAnimalSpawnRules(type, level, reason, pos, random)) return false;
		if (reason != MobSpawnType.NATURAL && reason != MobSpawnType.CHUNK_GENERATION) return true;
		StructureStart start = level.getLevel().structureManager().getStructureWithPieceAt(pos, holder -> holder.is(CAPITAL_STRUCTURE));
		if (!start.isValid()) return true;
		for (var piece : start.getPieces()) {
			if (piece instanceof CrimsonCapitalIslandPiece && piece.getBoundingBox().isInside(pos)) return false;
		}
		return true;
	}

	/** Varsayilan ozellikler ve dogal dogma kurallari. Esyalardan (yumurtalar) once cagrilmali. */
	public static void register() {
		FabricDefaultAttributeRegistry.register(CLOUD_SHEEP, Sheep.createAttributes());
		FabricDefaultAttributeRegistry.register(HEAVEN_BIRD, Parrot.createAttributes());
		FabricDefaultAttributeRegistry.register(LIGHT_DEER, AbstractChestedHorse.createBaseChestedHorseAttributes());

		FabricDefaultAttributeRegistry.register(CRIMSON_TOWER_BOSS, CrimsonWardenEntity.createAttributes());
		FabricDefaultAttributeRegistry.register(GOLDEN_SKY_GOLEM, GoldenSkyGolemEntity.createAttributes());

		// Hayvanlar cennet cimi (minecraft:animals_spawnable_on etiketi) uzerinde dogar.
		SpawnPlacements.register(CLOUD_SHEEP, SpawnPlacementTypes.ON_GROUND,
				Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, ModEntities::checkPassiveSpawn);
		SpawnPlacements.register(HEAVEN_BIRD, SpawnPlacementTypes.ON_GROUND,
				Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, ModEntities::checkPassiveSpawn);
		SpawnPlacements.register(LIGHT_DEER, SpawnPlacementTypes.ON_GROUND,
				Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, ModEntities::checkPassiveSpawn);
	}
}
