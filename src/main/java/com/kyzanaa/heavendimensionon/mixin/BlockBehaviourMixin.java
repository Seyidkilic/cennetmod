package com.kyzanaa.heavendimensionon.mixin;

import com.kyzanaa.heavendimensionon.world.structure.SummitChestProtection;
import java.util.function.BiConsumer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Kilitli zirve sandigi patlamada yok olmasin (varsayilan onExplosionHit blogu siler). */
@Mixin(BlockBehaviour.class)
public abstract class BlockBehaviourMixin {
	@Inject(method = "onExplosionHit", at = @At("HEAD"), cancellable = true)
	private void heavendimension$protectLockedSummitChest(BlockState state, Level level, BlockPos pos, Explosion explosion,
			BiConsumer<ItemStack, BlockPos> dropConsumer, CallbackInfo ci) {
		if (SummitChestProtection.isLocked(level, pos)) {
			ci.cancel();
		}
	}
}
