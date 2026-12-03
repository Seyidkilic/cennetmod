package com.kyzanaa.heavendimensionon.portal;

import com.kyzanaa.heavendimensionon.block.ModBlocks;
import java.util.Optional;
import net.minecraft.network.chat.Component;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;

/** Isiktasi cercevesinin ic yuzlerine (taban, yan duvar, tavan) su kovasiyla sag tiklayinca portali yakar. */
public final class HeavenPortalHandler {
	private HeavenPortalHandler() {}

	public static void register() {
		UseBlockCallback.EVENT.register((player, level, hand, hitResult) -> {
			ItemStack stack = player.getItemInHand(hand);
			if (!stack.is(Items.WATER_BUCKET) || player.isSpectator()) {
				return InteractionResult.PASS;
			}

			BlockPos clicked = hitResult.getBlockPos();
			if (!level.getBlockState(clicked).is(Blocks.GLOWSTONE)) {
				return InteractionResult.PASS;
			}
			// Tiklanan isiktasi yuzunun onundeki hucre: tabanda, yan duvarda ya da tavanda olabilir.
			BlockPos cell = clicked.relative(hitResult.getDirection());

			Optional<HeavenPortalFrame> frame = HeavenPortalFrame.find(level, cell);
			if (frame.isEmpty()) {
				// Cerceve tamam ama icinde baska blok varsa su dokulmesin.
				if (HeavenPortalFrame.findObstructed(level, cell).isPresent()) {
					if (!level.isClientSide() && !level.getBlockState(cell).is(ModBlocks.HEAVEN_PORTAL)) {
						player.displayClientMessage(Component.translatable("message.heavendimension.portal_blocked"), true);
					}
					return InteractionResult.FAIL;
				}
				return InteractionResult.PASS;
			}
			if (level.isClientSide()) {
				return InteractionResult.SUCCESS;
			}

			// Su akmasi iptal: kova kullanilmaz, sadece portal dolar.
			frame.get().fill(level);

			if (!player.getAbilities().instabuild) {
				player.setItemInHand(hand, BucketItem.getEmptySuccessItem(stack, player));
			}

			BlockPos center = frame.get().bottomLeft().above(frame.get().height() / 2);
			level.playSound(null, center, SoundEvents.BUCKET_EMPTY, SoundSource.BLOCKS, 1.0F, 1.0F);
			level.playSound(null, center, SoundEvents.PORTAL_TRIGGER, SoundSource.BLOCKS, 0.6F, 1.4F);
			if (level instanceof ServerLevel serverLevel) {
				Direction right = Direction.get(Direction.AxisDirection.POSITIVE, frame.get().axis());
				for (int i = 0; i < frame.get().width(); i++) {
					for (int j = 0; j < frame.get().height(); j++) {
						BlockPos innerCell = frame.get().bottomLeft().relative(right, i).above(j);
						serverLevel.sendParticles(ParticleTypes.END_ROD,
								innerCell.getX() + 0.5D, innerCell.getY() + 0.5D, innerCell.getZ() + 0.5D, 3, 0.3D, 0.3D, 0.3D, 0.02D);
					}
				}
			}
			return InteractionResult.SUCCESS;
		});
	}
}
