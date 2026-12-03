package com.kyzanaa.heavendimensionon.entity;

import com.kyzanaa.heavendimensionon.block.ModBlocks;
import com.kyzanaa.heavendimensionon.item.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

/**
 * Atildigi dogrultuda PARABOLIK (yercekimi 0.03, surtunme 0.99) ucan ve atici ayaginin bir altindan
 * baslayan, orbun yolunu izleyen 3 blok genisliginde cloud_block koprusu dosuyen kure.
 * Su durumlarda biter: asagi dikey hiz yatay hizi gecerse (45 dereceden dik inis),
 * bir bloga carparsa veya azami omur (menzil) dolarsa.
 */
public class CloudBridgeOrbEntity extends ThrowableItemProjectile {
	private static final int MAX_LIFE_TICKS = 45;
	private static final int SUB_STEPS = 4;

	private int life;
	/** Kopru yuksekligi referansi: atici ayagi - 1 (blok Y = floor(baseY + orbun dikey yer degistirmesi)). */
	private double baseY;
	private double startOrbY;
	private boolean originSet;
	private double lastX;
	private double lastY;
	private double lastZ;
	private boolean hasLast;

	public CloudBridgeOrbEntity(EntityType<? extends CloudBridgeOrbEntity> type, Level level) {
		super(type, level);
	}

	public CloudBridgeOrbEntity(Level level, LivingEntity owner) {
		super(ModEntities.CLOUD_BRIDGE_ORB, owner, level);
		this.baseY = owner.getY() - 1.0D;
		this.startOrbY = this.getY();
		this.originSet = true;
	}

	@Override
	protected Item getDefaultItem() {
		return ModItems.CLOUD_BRIDGE_ORB;
	}

	@Override
	protected double getDefaultGravity() {
		// Gercek parabol: her tick dikey hizdan 0.03 eksilir (surtunme 0.99 projectile tarafindan uygulanir).
		return 0.03D;
	}

	@Override
	protected boolean canHitEntity(Entity entity) {
		// Sadece bloklara carpar.
		return false;
	}

	@Override
	public void tick() {
		super.tick();
		if (this.level().isClientSide || this.isRemoved()) {
			return;
		}
		if (!this.originSet) {
			this.baseY = this.getY() - 2.6D;
			this.startOrbY = this.getY();
			this.originSet = true;
		}

		Vec3 motion = this.getDeltaMovement();
		boolean movesAlongX = Math.abs(motion.x) >= Math.abs(motion.z);
		double fromX = this.hasLast ? this.lastX : this.getX();
		double fromY = this.hasLast ? this.lastY : this.getY();
		double fromZ = this.hasLast ? this.lastZ : this.getZ();
		for (int step = 1; step <= SUB_STEPS; step++) {
			double t = (double) step / SUB_STEPS;
			int x = Mth.floor(fromX + (this.getX() - fromX) * t);
			int z = Mth.floor(fromZ + (this.getZ() - fromZ) * t);
			double y = fromY + (this.getY() - fromY) * t;
			int blockY = Mth.floor(this.baseY + (y - this.startOrbY));
			this.placeRow(x, blockY, z, movesAlongX);
		}
		this.lastX = this.getX();
		this.lastY = this.getY();
		this.lastZ = this.getZ();
		this.hasLast = true;

		if (this.level() instanceof ServerLevel serverLevel) {
			serverLevel.sendParticles(ParticleTypes.CLOUD, this.getX(), this.getY(), this.getZ(), 2, 0.1D, 0.1D, 0.1D, 0.01D);
		}
		// Inis 45 dereceden daha diksa (asagi hiz > yatay hiz) kopru burada biter.
		Vec3 after = this.getDeltaMovement();
		double horizontalSpeed = Math.sqrt(after.x * after.x + after.z * after.z);
		if ((after.y < 0.0D && -after.y > horizontalSpeed) || ++this.life >= MAX_LIFE_TICKS) {
			this.discard();
		}
	}

	/** 3 bloklik satir: yatay ilerleme yonune dik. */
	private void placeRow(int x, int y, int z, boolean movesAlongX) {
		if (this.level().isOutsideBuildHeight(y)) {
			return;
		}
		for (int offset = -1; offset <= 1; offset++) {
			BlockPos pos = movesAlongX ? new BlockPos(x, y, z + offset) : new BlockPos(x + offset, y, z);
			if (this.level().isEmptyBlock(pos)) {
				this.level().setBlockAndUpdate(pos, ModBlocks.CLOUD_BLOCK.defaultBlockState());
			}
		}
	}

	@Override
	protected void onHitBlock(BlockHitResult result) {
		super.onHitBlock(result);
		if (!this.level().isClientSide) {
			this.discard();
		}
	}

	@Override
	public void addAdditionalSaveData(CompoundTag tag) {
		super.addAdditionalSaveData(tag);
		tag.putInt("Life", this.life);
		tag.putDouble("BaseY", this.baseY);
		tag.putDouble("StartOrbY", this.startOrbY);
		tag.putBoolean("OriginSet", this.originSet);
	}

	@Override
	public void readAdditionalSaveData(CompoundTag tag) {
		super.readAdditionalSaveData(tag);
		this.life = tag.getInt("Life");
		this.baseY = tag.getDouble("BaseY");
		this.startOrbY = tag.getDouble("StartOrbY");
		this.originSet = tag.getBoolean("OriginSet");
	}
}
