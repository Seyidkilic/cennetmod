package com.kyzanaa.heavendimensionon.world.structure;

import com.kyzanaa.heavendimensionon.item.ModItems;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.ChestBlockEntity;

/**
 * Kilitli zirve sandigi korumasi: kilit (vanilla "Lock" etiketi = anahtar adi) duruyorken sandik oyuncu tarafindan
 * (el, arac, yaraticı mod dahil) kirilamaz; patlamalar icin BlockBehaviourMixin ayni denetimi kullanir.
 * Kilit, Kizil Muhafiz Anahtari ile sandiga sag tiklaninca kalkar; ancak o zaman sandik kirilabilir.
 */
public final class SummitChestProtection {
	private SummitChestProtection() {}

	public static boolean isLocked(Level level, BlockPos pos) {
		if (!level.getBlockState(pos).is(Blocks.CHEST)) return false;
		BlockEntity be = level.getBlockEntity(pos);
		if (!(be instanceof ChestBlockEntity)) return false;
		CompoundTag tag = be.saveWithoutMetadata(level.registryAccess());
		return CrimsonCapitalIslandPiece.KEY_NAME.equals(tag.getString("Lock"));
	}

	public static void register() {
		PlayerBlockBreakEvents.BEFORE.register((level, player, pos, state, be) -> {
			if (isLocked(level, pos)) {
				if (!level.isClientSide) player.displayClientMessage(Component.translatable("message.heavendimension.chest_locked"), true);
				return false;
			}
			return true;
		});
		UseBlockCallback.EVENT.register((player, level, hand, hit) -> {
			ItemStack held = player.getItemInHand(hand);
			if (level.isClientSide || !held.is(ModItems.CRIMSON_WARDEN_KEY) || !isLocked(level, hit.getBlockPos())) {
				return InteractionResult.PASS;
			}
			BlockEntity be = level.getBlockEntity(hit.getBlockPos());
			CompoundTag tag = be.saveWithFullMetadata(level.registryAccess());
			tag.remove("Lock");
			be.loadWithComponents(tag, level.registryAccess());
			be.setChanged();
			if (!player.getAbilities().instabuild) held.shrink(1);
			player.displayClientMessage(Component.translatable("message.heavendimension.chest_unlocked"), true);
			return InteractionResult.PASS; // sandik ayni tiklamayla acilir
		});
	}
}
