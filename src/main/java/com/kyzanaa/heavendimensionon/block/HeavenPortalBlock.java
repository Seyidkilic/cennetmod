package com.kyzanaa.heavendimensionon.block;

import com.kyzanaa.heavendimensionon.portal.HeavenPortalForcer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Portal;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.portal.DimensionTransition;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * Isiktasi cercevesinin icini dolduran yari saydam portal blogu.
 * Overworld <-> heavendimension:heaven arasinda cift yonlu isinlar.
 */
public class HeavenPortalBlock extends Block implements Portal {
	public static final EnumProperty<Direction.Axis> AXIS = BlockStateProperties.HORIZONTAL_AXIS;
	protected static final VoxelShape X_AXIS_SHAPE = Block.box(0.0D, 0.0D, 6.0D, 16.0D, 16.0D, 10.0D);
	protected static final VoxelShape Z_AXIS_SHAPE = Block.box(6.0D, 0.0D, 0.0D, 10.0D, 16.0D, 16.0D);

	/** Hayatta kalma modunda portalin icinde beklenecek sure (tick). */
	private static final int SURVIVAL_DELAY_TICKS = 40;

	public HeavenPortalBlock(Properties properties) {
		super(properties);
		this.registerDefaultState(this.stateDefinition.any().setValue(AXIS, Direction.Axis.X));
	}

	@Override
	protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
		return state.getValue(AXIS) == Direction.Axis.Z ? Z_AXIS_SHAPE : X_AXIS_SHAPE;
	}

	@Override
	protected BlockState updateShape(BlockState state, Direction direction, BlockState neighborState,
			LevelAccessor level, BlockPos pos, BlockPos neighborPos) {
		Direction.Axis portalAxis = state.getValue(AXIS);
		boolean perpendicularHorizontal = direction.getAxis().isHorizontal() && direction.getAxis() != portalAxis;
		if (perpendicularHorizontal || neighborState.is(this) || neighborState.is(Blocks.GLOWSTONE)) {
			return super.updateShape(state, direction, neighborState, level, pos, neighborPos);
		}
		// Cerceveden bir isiktasi kirildi (veya cerceve bozuldu): bagli portal bloklari zincirleme silinir.
		return Blocks.AIR.defaultBlockState();
	}

	@Override
	protected void entityInside(BlockState state, Level level, BlockPos pos, Entity entity) {
		if (entity.canUsePortal(false)) {
			entity.setAsInsidePortal(this, pos);
		}
	}

	@Override
	public int getPortalTransitionTime(ServerLevel level, Entity entity) {
		if (entity instanceof Player player) {
			return player.getAbilities().invulnerable ? 1 : SURVIVAL_DELAY_TICKS;
		}
		return 0;
	}

	@Override
	public DimensionTransition getPortalDestination(ServerLevel level, Entity entity, BlockPos pos) {
		return HeavenPortalForcer.createTransition(level, entity, pos);
	}

	@Override
	public Portal.Transition getLocalTransition() {
		return Portal.Transition.CONFUSION;
	}

	@Override
	public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
		if (random.nextInt(100) == 0) {
			level.playLocalSound(pos.getX() + 0.5D, pos.getY() + 0.5D, pos.getZ() + 0.5D,
					SoundEvents.PORTAL_AMBIENT, SoundSource.BLOCKS, 0.5F, random.nextFloat() * 0.4F + 0.8F, false);
		}
		for (int i = 0; i < 2; i++) {
			double x = pos.getX() + random.nextDouble();
			double y = pos.getY() + random.nextDouble();
			double z = pos.getZ() + random.nextDouble();
			double vy = 0.01D + random.nextDouble() * 0.03D;
			level.addParticle(random.nextBoolean() ? ParticleTypes.END_ROD : ParticleTypes.GLOW, x, y, z, 0.0D, vy, 0.0D);
		}
	}

	@Override
	protected BlockState rotate(BlockState state, Rotation rotation) {
		if (rotation == Rotation.COUNTERCLOCKWISE_90 || rotation == Rotation.CLOCKWISE_90) {
			Direction.Axis axis = state.getValue(AXIS);
			if (axis == Direction.Axis.Z) {
				return state.setValue(AXIS, Direction.Axis.X);
			}
			if (axis == Direction.Axis.X) {
				return state.setValue(AXIS, Direction.Axis.Z);
			}
		}
		return state;
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(AXIS);
	}
}
