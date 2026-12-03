package com.kyzanaa.heavendimensionon.entity;

import com.kyzanaa.heavendimensionon.item.ModItems;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.vehicle.Boat;
import net.minecraft.world.entity.vehicle.ChestBoat;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;

/** Turkuaz sandikli tekne. */
public class TurquoiseChestBoatEntity extends ChestBoat {
	public TurquoiseChestBoatEntity(EntityType<? extends Boat> type, Level level) {
		super(type, level);
	}

	@Override
	public Item getDropItem() {
		return ModItems.TURQUOISE_CHEST_BOAT;
	}
}
