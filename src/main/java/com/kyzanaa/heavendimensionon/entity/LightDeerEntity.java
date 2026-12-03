package com.kyzanaa.heavendimensionon.entity;

import com.kyzanaa.heavendimensionon.item.ModItems;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.horse.Donkey;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

/**
 * Beyaz-altin boynuz dokulu, parilti partikullu barisci gecik (ozel kubik LightDeerModel; mantik Donkey uzerinde).
 * Binilemez/evcillestirilemez. Bos elle sag tiklaninca (uzun bekleme suresiyle) veya
 * nadiren kendiliginden yere light_horn birakir.
 */
public class LightDeerEntity extends Donkey {
	/** Bos elle etkilesim bekleme suresi: 20 dakika. */
	private static final int HORN_COOLDOWN_TICKS = 24000;
	/** Kendiliginden dusurme sansi: her tick 1 / 48000 (ortalama ~40 dk). */
	private static final int PASSIVE_DROP_ODDS = 48000;

	private int hornCooldown;

	public LightDeerEntity(EntityType<? extends LightDeerEntity> type, Level level) {
		super(type, level);
	}

	@Override
	public void aiStep() {
		super.aiStep();
		if (this.level().isClientSide) {
			if (this.random.nextInt(5) == 0) {
				this.level().addParticle(ParticleTypes.END_ROD,
						this.getRandomX(0.6D), this.getRandomY(), this.getRandomZ(0.6D), 0.0D, 0.01D, 0.0D);
			}
			return;
		}
		if (this.hornCooldown > 0) {
			this.hornCooldown--;
		} else if (this.isAlive() && !this.isBaby() && this.random.nextInt(PASSIVE_DROP_ODDS) == 0) {
			this.dropHorn();
		}
	}

	/** Yavru esek/katir degil, Isik Geyigi dogar (nitelikler ebeveynlerden miras alinir). */
	@Override
	public AgeableMob getBreedOffspring(ServerLevel level, AgeableMob otherParent) {
		LightDeerEntity baby = ModEntities.LIGHT_DEER.create(level);
		if (baby != null) {
			this.setOffspringAttributes(otherParent, baby);
		}
		return baby;
	}

	private void dropHorn() {
		this.spawnAtLocation(ModItems.LIGHT_HORN);
		this.hornCooldown = HORN_COOLDOWN_TICKS;
		this.playSound(SoundEvents.AMETHYST_BLOCK_CHIME, 1.0F, 1.0F);
		if (this.level() instanceof ServerLevel serverLevel) {
			serverLevel.sendParticles(ParticleTypes.HEART, this.getX(), this.getY() + 1.2D, this.getZ(), 6, 0.4D, 0.4D, 0.4D, 0.02D);
		}
	}

	@Override
	public InteractionResult mobInteract(Player player, InteractionHand hand) {
		// Dolu elle: hicbir sey yapma (binme, sandik, evcillestirme yok).
		if (!player.getItemInHand(hand).isEmpty()) {
			return InteractionResult.PASS;
		}
		if (!this.level().isClientSide) {
			if (this.isBaby()) {
				return InteractionResult.CONSUME;
			}
			if (this.hornCooldown > 0) {
				player.displayClientMessage(Component.translatable("message.heavendimension.light_deer_resting"), true);
			} else {
				this.dropHorn();
			}
		}
		return InteractionResult.sidedSuccess(this.level().isClientSide);
	}

	@Override
	public void addAdditionalSaveData(CompoundTag tag) {
		super.addAdditionalSaveData(tag);
		tag.putInt("HornCooldown", this.hornCooldown);
	}

	@Override
	public void readAdditionalSaveData(CompoundTag tag) {
		super.readAdditionalSaveData(tag);
		this.hornCooldown = tag.getInt("HornCooldown");
	}
}
