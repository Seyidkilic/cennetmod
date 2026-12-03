package com.kyzanaa.heavendimensionon.item;

import net.minecraft.core.Holder;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/** Giyildiginde kalici Yavas Dusus + Ziplama Destegi I verir (elitra ile birlikte kullanilabilir). */
public class HeavenBootsItem extends ArmorItem {
	public HeavenBootsItem(Holder<ArmorMaterial> material, Properties properties) {
		super(material, ArmorItem.Type.BOOTS, properties);
	}

	@Override
	public void inventoryTick(ItemStack stack, Level level, Entity entity, int slotId, boolean isSelected) {
		super.inventoryTick(stack, level, entity, slotId, isSelected);
		if (level.isClientSide() || !(entity instanceof LivingEntity living)) {
			return;
		}
		// Yalnizca ayaklikta giyiliyken.
		if (living.getItemBySlot(EquipmentSlot.FEET) != stack) {
			return;
		}
		refresh(living, MobEffects.SLOW_FALLING);
		refresh(living, MobEffects.JUMP);
	}

	private static void refresh(LivingEntity living, Holder<MobEffect> effect) {
		MobEffectInstance current = living.getEffect(effect);
		if (current == null || current.getDuration() <= 20) {
			// seviye I = amplifier 0, parcacik/ikon gizli: kalici hissi icin surekli yenilenir.
			living.addEffect(new MobEffectInstance(effect, 60, 0, true, false, true));
		}
	}
}
