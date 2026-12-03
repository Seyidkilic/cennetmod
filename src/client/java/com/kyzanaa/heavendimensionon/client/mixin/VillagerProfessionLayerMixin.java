package com.kyzanaa.heavendimensionon.client.mixin;

import com.kyzanaa.heavendimensionon.HeavenDimension;
import com.kyzanaa.heavendimensionon.villager.ModVillagers;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.layers.VillagerProfessionLayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.npc.VillagerDataHolder;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Goksel koylularin kemer rozetleri (Tas -> Demir -> Altin -> Celestite): vanilla seviye rozet dokulari
 * (minecraft:profession_level/*) tum koylulari etkiledigi icin, yalnizca CELESTIAL tipi koylu cizilirken
 * heavendimension:textures/entity/villager/profession_level/ altindaki rozetler kullanilir.
 */
@Mixin(VillagerProfessionLayer.class)
public abstract class VillagerProfessionLayerMixin {
	@Unique
	private static final ThreadLocal<Boolean> heavendimension$celestial = ThreadLocal.withInitial(() -> false);

	@Inject(method = "render(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;ILnet/minecraft/world/entity/LivingEntity;FFFFFF)V", at = @At("HEAD"))
	private void heavendimension$trackType(PoseStack poseStack, MultiBufferSource buffer, int light, LivingEntity entity,
			float limbSwing, float limbSwingAmount, float partialTicks, float ageInTicks, float netHeadYaw, float headPitch, CallbackInfo ci) {
		heavendimension$celestial.set(entity instanceof VillagerDataHolder holder && holder.getVillagerData().getType() == ModVillagers.CELESTIAL);
	}

	@Inject(method = "getResourceLocation", at = @At("HEAD"), cancellable = true)
	private void heavendimension$levelBadge(String path, ResourceLocation key, CallbackInfoReturnable<ResourceLocation> cir) {
		if (!heavendimension$celestial.get() || !"profession_level".equals(path)) return;
		String name = switch (key.getPath()) {
			case "stone" -> "stone";
			case "iron" -> "iron";
			case "gold" -> "gold";
			default -> "celestite"; // emerald (4. seviye) ve diamond (5. seviye)
		};
		cir.setReturnValue(HeavenDimension.id("textures/entity/villager/profession_level/" + name + ".png"));
	}
}
