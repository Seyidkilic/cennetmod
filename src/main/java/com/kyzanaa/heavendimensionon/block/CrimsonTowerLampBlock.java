package com.kyzanaa.heavendimensionon.block;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;

/** Kizil kule lambasi: redstone'a bagli degildir; kule uyanana kadar sondur, uyaninca yanar (LIT). */
public class CrimsonTowerLampBlock extends Block {
	public static final BooleanProperty LIT = BlockStateProperties.LIT;

	public CrimsonTowerLampBlock(Properties properties) {
		super(properties);
		this.registerDefaultState(this.stateDefinition.any().setValue(LIT, false));
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(LIT);
	}
}
