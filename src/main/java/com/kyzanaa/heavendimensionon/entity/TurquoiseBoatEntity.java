package com.kyzanaa.heavendimensionon.entity;

import com.kyzanaa.heavendimensionon.item.ModItems;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.vehicle.Boat;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;

/** Turkuaz tekne: vanilla Boat davranisi, kendi esyasini birakir ve kendi dokusuyla cizilir. */
public class TurquoiseBoatEntity extends Boat {
	public TurquoiseBoatEntity(EntityType<? extends Boat> type, Level level) {
		super(type, level);
	}

	@Override
	public Item getDropItem() {
		return ModItems.TURQUOISE_BOAT;
	}
}
