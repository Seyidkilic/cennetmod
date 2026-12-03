package com.kyzanaa.heavendimensionon.item;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/** Sag tik: 10 sn bekleme, melodi, 10 blok icindeki oyunculara 15 sn Yenilenme II. */
public class LightHornItem extends Item {
	private static final int COOLDOWN_TICKS = 200;
	private static final double RANGE = 10.0D;
	private static final int EFFECT_TICKS = 300;

	public LightHornItem(Properties properties) {
		super(properties);
	}

	@Override
	public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
		ItemStack stack = player.getItemInHand(hand);
		if (player.getCooldowns().isOnCooldown(this)) {
			return InteractionResultHolder.fail(stack);
		}
		player.getCooldowns().addCooldown(this, COOLDOWN_TICKS);

		if (!level.isClientSide()) {
			double x = player.getX();
			double y = player.getY();
			double z = player.getZ();
			// Melodi: uc notalik akor (cini + zil) ve parilti sesi.
			level.playSound(null, x, y, z, SoundEvents.NOTE_BLOCK_CHIME, SoundSource.PLAYERS, 3.0F, 0.84F);
			level.playSound(null, x, y, z, SoundEvents.NOTE_BLOCK_CHIME, SoundSource.PLAYERS, 3.0F, 1.0F);
			level.playSound(null, x, y, z, SoundEvents.NOTE_BLOCK_BELL, SoundSource.PLAYERS, 3.0F, 1.26F);
			level.playSound(null, x, y, z, SoundEvents.NOTE_BLOCK_BELL, SoundSource.PLAYERS, 3.0F, 1.68F);
			level.playSound(null, x, y, z, SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 2.0F, 1.2F);

			for (Player nearby : level.getEntitiesOfClass(Player.class, player.getBoundingBox().inflate(RANGE))) {
				if (nearby.distanceToSqr(player) <= RANGE * RANGE) {
					nearby.addEffect(new MobEffectInstance(MobEffects.REGENERATION, EFFECT_TICKS, 1));
				}
			}
			if (level instanceof ServerLevel serverLevel) {
				serverLevel.sendParticles(ParticleTypes.NOTE, x, y + 1.8D, z, 12, 1.5D, 0.6D, 1.5D, 1.0D);
				serverLevel.sendParticles(ParticleTypes.END_ROD, x, y + 1.0D, z, 20, 2.0D, 1.0D, 2.0D, 0.03D);
			}
		}
		return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
	}
}
