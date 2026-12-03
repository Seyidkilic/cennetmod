package com.kyzanaa.heavendimensionon.entity;

import com.kyzanaa.heavendimensionon.item.ModItems;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.Sheep;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.phys.Vec3;

/** Beyaz-altin, yavas dusen, makasla kirkilinca 2-4 cloud_block veren barisci koyun. */
public class CloudSheepEntity extends Sheep {
	private static final double MAX_FALL_SPEED = -0.08D;

	public CloudSheepEntity(EntityType<? extends CloudSheepEntity> type, Level level) {
		super(type, level);
	}

	@Override
	public void aiStep() {
		super.aiStep();
		// Yavas dusus.
		Vec3 motion = this.getDeltaMovement();
		if (!this.onGround() && motion.y < MAX_FALL_SPEED) {
			this.setDeltaMovement(motion.x, MAX_FALL_SPEED, motion.z);
		}
		this.fallDistance = 0.0F;
		// Cennet cimi vanilla cim olmadigi icin yun kendiliginden uzar (ortalama ~5 dk).
		if (!this.level().isClientSide && this.isSheared() && this.getRandom().nextInt(6000) == 0) {
			this.setSheared(false);
		}
	}

	@Override
	public boolean causeFallDamage(float fallDistance, float multiplier, DamageSource source) {
		return false;
	}

	@Override
	public void shear(SoundSource source) {
		this.level().playSound(null, this, SoundEvents.SHEEP_SHEAR, source, 1.0F, 1.0F);
		this.setSheared(true);
		int count = 2 + this.getRandom().nextInt(3);
		for (int i = 0; i < count; i++) {
			ItemEntity drop = this.spawnAtLocation(ModItems.CLOUD_BLOCK, 1);
			if (drop != null) {
				drop.setDeltaMovement(drop.getDeltaMovement().add(
						(this.getRandom().nextFloat() - this.getRandom().nextFloat()) * 0.1F,
						this.getRandom().nextFloat() * 0.05F,
						(this.getRandom().nextFloat() - this.getRandom().nextFloat()) * 0.1F));
			}
		}
		// 25% ihtimalle 1-2 altin parcasi.
		if (this.getRandom().nextFloat() < 0.25F) {
			this.spawnAtLocation(new ItemStack(Items.GOLD_NUGGET, 1 + this.getRandom().nextInt(2)));
		}
	}

	@Override
	public ResourceKey<LootTable> getDefaultLootTable() {
		// Vanilla yun/et mirasi yok: data/heavendimension/loot_table/entities/cloud_sheep.json (1-2 cloud_block)
		return this.getType().getDefaultLootTable();
	}

	@Override
	public Sheep getBreedOffspring(ServerLevel level, AgeableMob otherParent) {
		// Yavru her zaman Bulut Koyunu (vanilla Sheep degil).
		return ModEntities.CLOUD_SHEEP.create(level);
	}
}
