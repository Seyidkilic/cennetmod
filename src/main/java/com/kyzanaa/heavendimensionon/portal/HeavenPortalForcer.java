package com.kyzanaa.heavendimensionon.portal;

import com.kyzanaa.heavendimensionon.ModDimensions;
import com.kyzanaa.heavendimensionon.block.HeavenPortalBlock;
import com.kyzanaa.heavendimensionon.block.ModBlocks;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.portal.DimensionTransition;
import net.minecraft.world.phys.Vec3;

/** Hedef boyutta portal arar; yoksa platform + donus portali insa eder. */
public final class HeavenPortalForcer {
	private HeavenPortalForcer() {}

	/** Cennet boyutuna varista platformun yuksekligi. */
	public static final int HEAVEN_ARRIVAL_Y = 110;
	private static final int SEARCH_RADIUS = 16;
	private static final int SEARCH_HEIGHT = 40;

	public static DimensionTransition createTransition(ServerLevel from, Entity entity, BlockPos portalPos) {
		boolean toHeaven = from.dimension() != ModDimensions.HEAVEN;
		ResourceKey<Level> targetKey = toHeaven ? ModDimensions.HEAVEN : Level.OVERWORLD;
		ServerLevel to = from.getServer().getLevel(targetKey);
		if (to == null) {
			return null;
		}

		// Koordinat olcegi 1:1; dunya sinirina gore kirp.
		BlockPos clamped = to.getWorldBorder().clampToBounds(portalPos.getX(), portalPos.getY(), portalPos.getZ());
		int x = clamped.getX();
		int z = clamped.getZ();
		int y = toHeaven ? HEAVEN_ARRIVAL_Y : to.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);
		y = Mth.clamp(y, to.getMinBuildHeight() + 3, to.getMaxBuildHeight() - 8);
		BlockPos target = new BlockPos(x, y, z);

		Optional<BlockPos> existing = findExistingPortal(to, target);
		Vec3 arrival;
		if (existing.isPresent()) {
			BlockPos p = existing.get();
			arrival = new Vec3(p.getX() + 0.5D, p.getY(), p.getZ() + 0.5D);
		} else {
			arrival = buildArrival(to, target);
		}

		return new DimensionTransition(to, arrival, Vec3.ZERO, entity.getYRot(), entity.getXRot(),
				DimensionTransition.PLAY_PORTAL_SOUND.then(DimensionTransition.PLACE_PORTAL_TICKET));
	}

	private static Optional<BlockPos> findExistingPortal(ServerLevel level, BlockPos target) {
		int minY = Math.max(level.getMinBuildHeight(), target.getY() - SEARCH_HEIGHT);
		int maxY = Math.min(level.getMaxBuildHeight() - 1, target.getY() + SEARCH_HEIGHT);
		BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
		BlockPos best = null;
		double bestDistance = Double.MAX_VALUE;

		for (int dx = -SEARCH_RADIUS; dx <= SEARCH_RADIUS; dx++) {
			for (int dz = -SEARCH_RADIUS; dz <= SEARCH_RADIUS; dz++) {
				for (int y = minY; y <= maxY; y++) {
					cursor.set(target.getX() + dx, y, target.getZ() + dz);
					if (level.getBlockState(cursor).is(ModBlocks.HEAVEN_PORTAL)) {
						double distance = target.distSqr(cursor);
						if (distance < bestDistance) {
							bestDistance = distance;
							best = cursor.immutable();
						}
					}
				}
			}
		}
		if (best == null) {
			return Optional.empty();
		}
		// Portal sutununun en alt blogunu bul.
		BlockPos.MutableBlockPos bottom = best.mutable();
		while (level.getBlockState(bottom.below()).is(ModBlocks.HEAVEN_PORTAL)) {
			bottom.move(Direction.DOWN);
		}
		return Optional.of(bottom.immutable());
	}

	/**
	 * target = portalin sol-alt ic hucresi. Altinda 7x7 cennet cimi platformu, etrafi temizlenmis,
	 * isiktasi cerceveli ve dolu bir donus portali olusturur. Varis noktasini dondurur.
	 */
	private static Vec3 buildArrival(ServerLevel level, BlockPos target) {
		int bx = target.getX();
		int by = target.getY();
		int bz = target.getZ();
		BlockState air = Blocks.AIR.defaultBlockState();
		BlockState platform = ModBlocks.HEAVEN_GRASS_BLOCK.defaultBlockState();
		BlockState glowstone = Blocks.GLOWSTONE.defaultBlockState();
		BlockState portal = ModBlocks.HEAVEN_PORTAL.defaultBlockState().setValue(HeavenPortalBlock.AXIS, Direction.Axis.X);

		// 1) Alani temizle (platformun ustu, 7 blok yukseklik).
		for (int dx = -3; dx <= 4; dx++) {
			for (int dz = -3; dz <= 3; dz++) {
				for (int dy = 0; dy <= 6; dy++) {
					level.setBlock(new BlockPos(bx + dx, by + dy, bz + dz), air, 3);
				}
			}
		}
		// 2) Platform.
		for (int dx = -3; dx <= 4; dx++) {
			for (int dz = -3; dz <= 3; dz++) {
				level.setBlock(new BlockPos(bx + dx, by - 1, bz + dz), platform, 3);
			}
		}
		// 3) Cerceve (dis 4x5): ic hucreler dx 0..1, dy 0..2.
		for (int dx = -1; dx <= 2; dx++) {
			for (int dy = -1; dy <= 3; dy++) {
				boolean edge = dx == -1 || dx == 2 || dy == -1 || dy == 3;
				if (edge) {
					level.setBlock(new BlockPos(bx + dx, by + dy, bz), glowstone, 3);
				}
			}
		}
		// 4) Portal (komsu guncellemesi olmadan).
		for (int dx = 0; dx <= 1; dx++) {
			for (int dy = 0; dy <= 2; dy++) {
				level.setBlock(new BlockPos(bx + dx, by + dy, bz), portal, HeavenPortalFrame.FILL_FLAGS);
			}
		}
		return new Vec3(bx + 1.0D, by, bz + 0.5D);
	}
}
