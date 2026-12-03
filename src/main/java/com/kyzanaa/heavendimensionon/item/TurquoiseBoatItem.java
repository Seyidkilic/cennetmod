package com.kyzanaa.heavendimensionon.item;

import com.kyzanaa.heavendimensionon.entity.ModEntities;
import java.util.List;
import java.util.function.Predicate;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.vehicle.Boat;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/** BoatItem.use mantiginin kopyasi; vanilla Boat.Type enum'u genisletilemedigi icin ozel varlik turlerini olusturur. */
public class TurquoiseBoatItem extends Item {
	private static final Predicate<Entity> ENTITY_PREDICATE = EntitySelector.NO_SPECTATORS.and(Entity::isPickable);
	private final boolean hasChest;

	public TurquoiseBoatItem(boolean hasChest, Item.Properties properties) {
		super(properties);
		this.hasChest = hasChest;
	}

	@Override
	public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
		ItemStack stack = player.getItemInHand(hand);
		HitResult hit = getPlayerPOVHitResult(level, player, ClipContext.Fluid.ANY);
		if (hit.getType() == HitResult.Type.MISS) {
			return InteractionResultHolder.pass(stack);
		}
		Vec3 view = player.getViewVector(1.0F);
		List<Entity> entities = level.getEntities(player,
				player.getBoundingBox().expandTowards(view.scale(5.0D)).inflate(1.0D), ENTITY_PREDICATE);
		if (!entities.isEmpty()) {
			Vec3 eye = player.getEyePosition();
			for (Entity entity : entities) {
				AABB box = entity.getBoundingBox().inflate(entity.getPickRadius());
				if (box.contains(eye)) {
					return InteractionResultHolder.pass(stack);
				}
			}
		}
		if (hit.getType() != HitResult.Type.BLOCK) {
			return InteractionResultHolder.pass(stack);
		}

		EntityType<? extends Boat> type = hasChest ? ModEntities.TURQUOISE_CHEST_BOAT : ModEntities.TURQUOISE_BOAT;
		Boat boat = type.create(level);
		if (boat == null) {
			return InteractionResultHolder.fail(stack);
		}
		Vec3 pos = hit.getLocation();
		boat.setPos(pos.x, pos.y, pos.z);
		boat.setYRot(player.getYRot());
		if (!level.noCollision(boat, boat.getBoundingBox())) {
			return InteractionResultHolder.fail(stack);
		}
		if (!level.isClientSide) {
			level.addFreshEntity(boat);
			level.gameEvent(player, GameEvent.ENTITY_PLACE, hit.getLocation());
			stack.consume(1, player);
		}
		player.awardStat(Stats.ITEM_USED.get(this));
		return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
	}
}
