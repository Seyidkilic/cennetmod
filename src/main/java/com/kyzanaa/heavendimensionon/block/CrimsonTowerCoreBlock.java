package com.kyzanaa.heavendimensionon.block;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/** Ana kulenin merkez sutununa gomulu, kirilmaz denetleyici blok; yakinlik aktivasyonunu surer. */
public class CrimsonTowerCoreBlock extends BaseEntityBlock {
	public static final MapCodec<CrimsonTowerCoreBlock> CODEC = simpleCodec(CrimsonTowerCoreBlock::new);

	public CrimsonTowerCoreBlock(Properties properties) {
		super(properties);
	}

	@Override
	protected MapCodec<? extends BaseEntityBlock> codec() {
		return CODEC;
	}

	@Override
	protected RenderShape getRenderShape(BlockState state) {
		return RenderShape.MODEL;
	}

	@Override
	public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
		return new CrimsonTowerCoreBlockEntity(pos, state);
	}

	@Override
	public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
		return level.isClientSide ? null : createTickerHelper(type, ModBlockEntities.CRIMSON_TOWER_CORE, CrimsonTowerCoreBlockEntity::serverTick);
	}
}
