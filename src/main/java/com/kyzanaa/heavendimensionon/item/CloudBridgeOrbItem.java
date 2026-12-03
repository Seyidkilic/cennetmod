package com.kyzanaa.heavendimensionon.item;

import com.kyzanaa.heavendimensionon.entity.CloudBridgeOrbEntity;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/**
 * Kartopu gibi firlatilir ve bakis dogrultusunda parabolik bir yay cizer (yercekimi orb tarafinda).
 * Ilk firlatma acisi yukari en fazla 45, asagi en fazla 30 derece ile sinirlidir; boylece yay
 * her zaman yurunebilir/ziplanabilir bir egimle baslar.
 */
public class CloudBridgeOrbItem extends Item {
	private static final float SPEED = 1.5F;
	/** Firlatma acisi sinirlari (derece, xRot: negatif = yukari). */
	private static final float MAX_UP_DEGREES = 45.0F;
	private static final float MAX_DOWN_DEGREES = 30.0F;

	public CloudBridgeOrbItem(Properties properties) {
		super(properties);
	}

	@Override
	public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
		ItemStack stack = player.getItemInHand(hand);
		level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.SNOWBALL_THROW,
				SoundSource.NEUTRAL, 0.5F, 0.4F / (level.getRandom().nextFloat() * 0.4F + 0.8F));
		if (!level.isClientSide()) {
			CloudBridgeOrbEntity orb = new CloudBridgeOrbEntity(level, player);
			orb.setItem(stack);
			// xRot: pozitif = asagi bakis. Yukari bakinca (negatif) hiz vektoru yukari egilir.
			float pitch = Mth.clamp(player.getXRot(), -MAX_UP_DEGREES, MAX_DOWN_DEGREES) * Mth.DEG_TO_RAD;
			float yaw = player.getYRot() * Mth.DEG_TO_RAD;
			float horizontal = Mth.cos(pitch) * SPEED;
			orb.setDeltaMovement(-Mth.sin(yaw) * horizontal, -Mth.sin(pitch) * SPEED, Mth.cos(yaw) * horizontal);
			level.addFreshEntity(orb);
		}
		if (!player.getAbilities().instabuild) {
			stack.shrink(1);
		}
		return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
	}
}
