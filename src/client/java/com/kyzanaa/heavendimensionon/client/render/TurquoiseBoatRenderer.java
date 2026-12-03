package com.kyzanaa.heavendimensionon.client.render;

import com.kyzanaa.heavendimensionon.HeavenDimension;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.model.BoatModel;
import net.minecraft.client.model.ChestBoatModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.vehicle.Boat;
import org.joml.Quaternionf;

/** Vanilla BoatRenderer.render mantiginin kopyasi; turkuaz doku ve model katmanlariyla. */
public class TurquoiseBoatRenderer extends EntityRenderer<Boat> {
	public static final ModelLayerLocation BOAT_LAYER =
			new ModelLayerLocation(HeavenDimension.id("boat/turquoise"), "main");
	public static final ModelLayerLocation CHEST_BOAT_LAYER =
			new ModelLayerLocation(HeavenDimension.id("chest_boat/turquoise"), "main");

	private static final ResourceLocation BOAT_TEXTURE =
			HeavenDimension.id("textures/entity/boat/turquoise.png");
	private static final ResourceLocation CHEST_BOAT_TEXTURE =
			HeavenDimension.id("textures/entity/chest_boat/turquoise.png");

	private final ResourceLocation texture;
	private final BoatModel model;

	public TurquoiseBoatRenderer(EntityRendererProvider.Context context, boolean chest) {
		super(context);
		this.shadowRadius = 0.8F;
		if (chest) {
			this.texture = CHEST_BOAT_TEXTURE;
			this.model = new ChestBoatModel(context.bakeLayer(CHEST_BOAT_LAYER));
		} else {
			this.texture = BOAT_TEXTURE;
			this.model = new BoatModel(context.bakeLayer(BOAT_LAYER));
		}
	}

	@Override
	public void render(Boat boat, float entityYaw, float partialTicks, PoseStack poseStack,
			MultiBufferSource buffer, int packedLight) {
		poseStack.pushPose();
		poseStack.translate(0.0F, 0.375F, 0.0F);
		poseStack.mulPose(Axis.YP.rotationDegrees(180.0F - entityYaw));
		float hurt = (float) boat.getHurtTime() - partialTicks;
		float damage = boat.getDamage() - partialTicks;
		if (damage < 0.0F) {
			damage = 0.0F;
		}
		if (hurt > 0.0F) {
			poseStack.mulPose(Axis.XP.rotationDegrees(Mth.sin(hurt) * hurt * damage / 10.0F * (float) boat.getHurtDir()));
		}
		float bubble = boat.getBubbleAngle(partialTicks);
		if (!Mth.equal(bubble, 0.0F)) {
			poseStack.mulPose(new Quaternionf().setAngleAxis(bubble * ((float) Math.PI / 180F), 1.0F, 0.0F, 1.0F));
		}
		poseStack.scale(-1.0F, -1.0F, 1.0F);
		poseStack.mulPose(Axis.YP.rotationDegrees(90.0F));
		model.setupAnim(boat, partialTicks, 0.0F, -0.1F, 0.0F, 0.0F);
		VertexConsumer consumer = buffer.getBuffer(model.renderType(texture));
		model.renderToBuffer(poseStack, consumer, packedLight, OverlayTexture.NO_OVERLAY, -1);
		if (!boat.isUnderWater()) {
			VertexConsumer mask = buffer.getBuffer(RenderType.waterMask());
			model.waterPatch().render(poseStack, mask, packedLight, OverlayTexture.NO_OVERLAY);
		}
		poseStack.popPose();
		super.render(boat, entityYaw, partialTicks, poseStack, buffer, packedLight);
	}

	@Override
	public ResourceLocation getTextureLocation(Boat boat) {
		return texture;
	}
}
