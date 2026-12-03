package com.kyzanaa.heavendimensionon.entity;

import com.kyzanaa.heavendimensionon.item.ModItems;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.Parrot;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.gameevent.GameEvent;

/** Ucan, tavuk gibi periyodik olarak heaven_feather birakan turkuaz-altin kus. */
public class HeavenBirdEntity extends Parrot {
	private int featherTime;

	public HeavenBirdEntity(EntityType<? extends HeavenBirdEntity> type, Level level) {
		super(type, level);
		this.featherTime = this.nextFeatherTime();
	}

	private int nextFeatherTime() {
		return this.random.nextInt(6000) + 6000;
	}

	@Override
	public void aiStep() {
		super.aiStep();
		if (!this.level().isClientSide && this.isAlive() && !this.isBaby() && --this.featherTime <= 0) {
			this.playSound(SoundEvents.CHICKEN_EGG, 1.0F, (this.random.nextFloat() - this.random.nextFloat()) * 0.2F + 1.0F);
			this.spawnAtLocation(ModItems.HEAVEN_FEATHER);
			this.gameEvent(GameEvent.ENTITY_PLACE);
			this.featherTime = this.nextFeatherTime();
		}
	}

	/** Papagan varsayilan olarak null dondurur; ureme olursa yavru kendi turu olur. */
	@Override
	public AgeableMob getBreedOffspring(ServerLevel level, AgeableMob otherParent) {
		return ModEntities.HEAVEN_BIRD.create(level);
	}

	@Override
	public void addAdditionalSaveData(CompoundTag tag) {
		super.addAdditionalSaveData(tag);
		tag.putInt("FeatherTime", this.featherTime);
	}

	@Override
	public void readAdditionalSaveData(CompoundTag tag) {
		super.readAdditionalSaveData(tag);
		if (tag.contains("FeatherTime")) {
			this.featherTime = tag.getInt("FeatherTime");
		}
	}
}
