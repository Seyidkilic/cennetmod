package com.kyzanaa.heavendimensionon.portal;

import com.kyzanaa.heavendimensionon.block.HeavenPortalBlock;
import com.kyzanaa.heavendimensionon.block.ModBlocks;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Isiktasi (Blocks.GLOWSTONE) cerceve algilama.
 * Ic bosluk en az 2x3, en fazla 21x21; dis olcu en az 4x5. Koselerin isiktasi olmasi gerekmez.
 */
public record HeavenPortalFrame(Direction.Axis axis, BlockPos bottomLeft, int width, int height) {
	public static final int MIN_WIDTH = 2;
	public static final int MIN_HEIGHT = 3;
	public static final int MAX_SIZE = 21;
	/** Block.UPDATE_CLIENTS (2) | Block.UPDATE_KNOWN_SHAPE (16): komsu guncellemesi yok. */
	public static final int FILL_FLAGS = 18;

	/**
	 * Sert (strict) arama: ic bosluk tamamen hava olmali (portal yakilabilir).
	 * @param interiorCell cercevenin ICINDEKI herhangi bir hucre (taban, yan duvar ya da tavan komsusu).
	 */
	public static Optional<HeavenPortalFrame> find(Level level, BlockPos interiorCell) {
		return search(level, interiorCell, true);
	}

	/**
	 * Gevsek (lax) arama: cerceve halkasi tamam ama icinde baska bloklar olabilir.
	 * Su dokulmesini engellemek icin kullanilir.
	 */
	public static Optional<HeavenPortalFrame> findObstructed(Level level, BlockPos interiorCell) {
		return search(level, interiorCell, false);
	}

	private static Optional<HeavenPortalFrame> search(Level level, BlockPos cell, boolean strict) {
		if (!isInside(level, cell, strict)) {
			return Optional.empty();
		}
		// Herhangi bir ic hucreden tabana in.
		BlockPos start = cell;
		for (int i = 0; i <= MAX_SIZE + 1 && !isFrame(level, start.below()); i++) {
			BlockPos below = start.below();
			if (!isInside(level, below, strict)) {
				return Optional.empty();
			}
			start = below;
		}
		if (!isFrame(level, start.below())) {
			return Optional.empty();
		}
		for (Direction.Axis axis : new Direction.Axis[] {Direction.Axis.X, Direction.Axis.Z}) {
			Optional<HeavenPortalFrame> frame = check(level, start, axis, strict);
			if (frame.isPresent() && frame.get().contains(cell)) {
				return frame;
			}
		}
		return Optional.empty();
	}

	/** Verilen konum cercevenin ic bosluk dikdortgeni icinde mi? */
	public boolean contains(BlockPos pos) {
		int dy = pos.getY() - bottomLeft.getY();
		int d = axis == Direction.Axis.X ? pos.getX() - bottomLeft.getX() : pos.getZ() - bottomLeft.getZ();
		int other = axis == Direction.Axis.X ? pos.getZ() - bottomLeft.getZ() : pos.getX() - bottomLeft.getX();
		return other == 0 && d >= 0 && d < width && dy >= 0 && dy < height;
	}

	private static Optional<HeavenPortalFrame> check(Level level, BlockPos start, Direction.Axis axis, boolean strict) {
		Direction right = Direction.get(Direction.AxisDirection.POSITIVE, axis);
		Direction left = right.getOpposite();

		if (!isInside(level, start, strict) || !isFrame(level, start.below())) {
			return Optional.empty();
		}

		// Sol kenara kadar yuru.
		BlockPos bottomLeft = start;
		for (int i = 0; i < MAX_SIZE; i++) {
			BlockPos next = bottomLeft.relative(left);
			if (isInside(level, next, strict) && isFrame(level, next.below())) {
				bottomLeft = next;
			} else {
				break;
			}
		}
		if (!isFrame(level, bottomLeft.relative(left))) {
			return Optional.empty();
		}

		// Genislik.
		int width = 0;
		while (width <= MAX_SIZE) {
			BlockPos cell = bottomLeft.relative(right, width);
			if (isInside(level, cell, strict) && isFrame(level, cell.below())) {
				width++;
			} else {
				break;
			}
		}
		if (width < MIN_WIDTH || width > MAX_SIZE || !isFrame(level, bottomLeft.relative(right, width))) {
			return Optional.empty();
		}

		// Yukseklik: ust satir tamamen cerceve olana kadar.
		int height = 0;
		while (true) {
			if (height > MAX_SIZE) {
				return Optional.empty();
			}
			boolean allFrame = true;
			boolean allInside = true;
			for (int i = 0; i < width; i++) {
				BlockPos cell = bottomLeft.above(height).relative(right, i);
				if (!isFrame(level, cell)) {
					allFrame = false;
				}
				if (!isInside(level, cell, strict)) {
					allInside = false;
				}
			}
			if (allFrame) {
				break;
			}
			if (!allInside) {
				return Optional.empty();
			}
			if (!isFrame(level, bottomLeft.above(height).relative(left))
					|| !isFrame(level, bottomLeft.above(height).relative(right, width))) {
				return Optional.empty();
			}
			height++;
		}
		if (height < MIN_HEIGHT) {
			return Optional.empty();
		}
		return Optional.of(new HeavenPortalFrame(axis, bottomLeft, width, height));
	}

	private static boolean isInside(Level level, BlockPos pos, boolean strict) {
		BlockState state = level.getBlockState(pos);
		return strict ? state.isAir() : !state.is(Blocks.GLOWSTONE);
	}

	private static boolean isFrame(Level level, BlockPos pos) {
		return level.getBlockState(pos).is(Blocks.GLOWSTONE);
	}

	/** Cercevenin icini heaven_portal bloklariyla doldurur. Komsu guncellemesi yapilmaz (bayrak 18). */
	public void fill(Level level) {
		Direction right = Direction.get(Direction.AxisDirection.POSITIVE, axis);
		BlockState portal = ModBlocks.HEAVEN_PORTAL.defaultBlockState().setValue(HeavenPortalBlock.AXIS, axis);
		for (int i = 0; i < width; i++) {
			for (int j = 0; j < height; j++) {
				level.setBlock(bottomLeft.relative(right, i).above(j), portal, FILL_FLAGS);
			}
		}
	}

}
