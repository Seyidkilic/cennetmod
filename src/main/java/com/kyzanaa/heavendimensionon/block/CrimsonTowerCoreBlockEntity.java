package com.kyzanaa.heavendimensionon.block;

import com.kyzanaa.heavendimensionon.entity.CrimsonWardenEntity;
import com.kyzanaa.heavendimensionon.world.structure.CrimsonTowerPlan;
import com.kyzanaa.heavendimensionon.world.structure.TowerSpawners;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.core.HolderLookup;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Kule uyanma mantigi. Oyuncu kule merkezine {@link #ACTIVATION_RADIUS} blok (yatay) yaklasinca bir kez:
 * lambalari yakar, kapilari (demir parmaklik izgaralari) acar, kat spawner'larini calistirir ve boss'u dogurur.
 * Konumlar kule tohumundan yeniden uretilir ({@link CrimsonTowerPlan}); disk verisi yalnizca tohum + bayraklardir.
 */
public class CrimsonTowerCoreBlockEntity extends BlockEntity {
	public static final int ACTIVATION_RADIUS = 28;
	private static final int SPAWNER_RANGE = 16;

	private long seed;
	private boolean activated;

	public CrimsonTowerCoreBlockEntity(BlockPos pos, BlockState state) {
		super(ModBlockEntities.CRIMSON_TOWER_CORE, pos, state);
	}

	public void setSeed(long seed) {
		this.seed = seed;
		this.setChanged();
	}

	@Override
	protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
		super.saveAdditional(tag, registries);
		tag.putLong("TowerSeed", this.seed);
		tag.putBoolean("Activated", this.activated);
	}

	@Override
	protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
		super.loadAdditional(tag, registries);
		this.seed = tag.getLong("TowerSeed");
		this.activated = tag.getBoolean("Activated");
	}

	public static void serverTick(Level level, BlockPos pos, BlockState state, CrimsonTowerCoreBlockEntity core) {
		if (core.activated || level.getGameTime() % 20L != 0L || !(level instanceof ServerLevel serverLevel)) {
			return;
		}
		double cx = pos.getX() + 0.5;
		double cz = pos.getZ() + 0.5;
		for (ServerPlayer player : serverLevel.players()) {
			if (player.isSpectator()) {
				continue;
			}
			double dx = player.getX() - cx;
			double dz = player.getZ() - cz;
			if (dx * dx + dz * dz <= (double) ACTIVATION_RADIUS * ACTIVATION_RADIUS && Math.abs(player.getY() - pos.getY()) <= 96.0) {
				core.activate(serverLevel);
				return;
			}
		}
	}

	private void activate(ServerLevel level) {
		CrimsonTowerPlan plan = CrimsonTowerPlan.create(this.seed, this.worldPosition.below());
		// Yuklu olmayan parca varsa sonraki denetimde tekrar dene (kismi uyanma olmasin).
		for (BlockPos p : plan.lamps) {
			if (!level.hasChunkAt(p)) return;
		}
		for (BlockPos p : plan.gates) {
			if (!level.hasChunkAt(p)) return;
		}
		for (CrimsonTowerPlan.SpawnerSpec s : plan.spawners) {
			if (!level.hasChunkAt(s.pos())) return;
		}

		for (BlockPos p : plan.lamps) {
			BlockState s = level.getBlockState(p);
			if (s.is(ModBlocks.CRIMSON_TOWER_LAMP)) {
				level.setBlock(p, s.setValue(CrimsonTowerLampBlock.LIT, true), 3);
			}
		}
		for (BlockPos p : plan.gates) {
			if (level.getBlockState(p).is(Blocks.IRON_BARS)) {
				level.setBlock(p, Blocks.AIR.defaultBlockState(), 3);
			}
		}
		for (CrimsonTowerPlan.SpawnerSpec s : plan.spawners) {
			if (level.getBlockEntity(s.pos()) != null && level.getBlockState(s.pos()).is(Blocks.SPAWNER)) {
				TowerSpawners.setRange(level.getBlockEntity(s.pos()), SPAWNER_RANGE, level.registryAccess());
			}
		}
		CrimsonWardenEntity.spawnAt(level, plan.bossPos, plan.corePos);

		this.activated = true;
		this.setChanged();
		level.playSound(null, this.worldPosition, SoundEvents.WITHER_SPAWN, SoundSource.HOSTILE, 0.5F, 0.6F);
		for (ServerPlayer player : level.players()) {
			if (player.distanceToSqr(this.worldPosition.getX(), this.worldPosition.getY(), this.worldPosition.getZ()) < 80.0 * 80.0) {
				player.displayClientMessage(Component.translatable("message.heavendimension.tower_awakens"), true);
			}
		}
	}
}
