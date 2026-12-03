package com.kyzanaa.heavendimensionon.block;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.HalfTransparentBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/**
 * Yari saydam bulut blogu: dusme hasarini sifirlar ve hafifce ziplatir.
 */
public class CloudBlock extends HalfTransparentBlock {
	/** Slime blogu 1.0 kullanir; bulut daha yumusak ziplatir. */
	private static final double BOUNCE_FACTOR = 0.45D;

	public CloudBlock(Properties properties) {
		super(properties);
	}

	@Override
	public void fallOn(Level level, BlockState state, BlockPos pos, Entity entity, float fallDistance) {
		if (entity.isSuppressingBounce()) {
			super.fallOn(level, state, pos, entity, fallDistance);
		} else {
			// Dusme hasari carpani 0 -> hasar yok.
			entity.causeFallDamage(fallDistance, 0.0F, level.damageSources().fall());
		}
	}

	@Override
	public void updateEntityAfterFallOn(BlockGetter level, Entity entity) {
		if (entity.isSuppressingBounce()) {
			super.updateEntityAfterFallOn(level, entity);
		} else {
			Vec3 motion = entity.getDeltaMovement();
			if (motion.y < 0.0D) {
				double factor = entity instanceof LivingEntity ? BOUNCE_FACTOR : BOUNCE_FACTOR * 0.8D;
				entity.setDeltaMovement(motion.x, -motion.y * factor, motion.z);
			}
		}
	}
}
