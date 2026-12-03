package com.kyzanaa.heavendimensionon.entity;

import java.util.EnumSet;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.MoveTowardsRestrictionGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.animal.AbstractGolem;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;
import org.jetbrains.annotations.Nullable;

/**
 * Altin Gokyuzu Golemi: bolgeye bagli (homePos) hafif devriye zekasi. Iki bolge turu vardir:
 * avlu (baskent kalesinin ic cevresi; kule yasak bolgesi ile kale duvari arasi, devriye duvarin ic cevresine yakin)
 * ve halka (Saturn halkasi; dogdugu noktanin cevresinde halka yolu boyunca). Isinlanma yoktur; golem yalnizca
 * yol bulma ile yurur. Oyuncuya saldirmaz; yalnizca yasak bolgenin disindaki dusmanci canlilara (Enemy) saldirir.
 */
public class GoldenSkyGolemEntity extends AbstractGolem {
	private BlockPos center = BlockPos.ZERO;
	private BlockPos homePos = BlockPos.ZERO;
	private int minRadius;
	private int maxRadius;
	private boolean ring;
	private boolean hasZone;

	public GoldenSkyGolemEntity(EntityType<? extends GoldenSkyGolemEntity> type, Level level) {
		super(type, level);
	}

	public static AttributeSupplier.Builder createAttributes() {
		return Mob.createMobAttributes()
				.add(Attributes.MAX_HEALTH, 80.0)
				.add(Attributes.MOVEMENT_SPEED, 0.26)
				.add(Attributes.KNOCKBACK_RESISTANCE, 0.6)
				.add(Attributes.ATTACK_DAMAGE, 9.0)
				.add(Attributes.FOLLOW_RANGE, 24.0)
				.add(Attributes.ARMOR, 4.0);
	}

	/**
	 * center = baskent kule merkezi (plato yuzeyi blogu), home = dogus noktasi. minRadius: center'dan yasak ic yaricap,
	 * maxRadius: dis sinir (avluda kale duvarinin ic yuzu, halkada halka dis kenari).
	 */
	public void setZone(BlockPos center, BlockPos home, boolean ring, int minRadius, int maxRadius) {
		this.center = center;
		this.homePos = home;
		this.ring = ring;
		this.minRadius = minRadius;
		this.maxRadius = maxRadius;
		this.hasZone = true;
		if (ring) this.restrictTo(home, 32);
		else this.restrictTo(center, maxRadius);
	}

	private double centerDistSq(Entity e) {
		double dx = e.getX() - (this.center.getX() + 0.5), dz = e.getZ() - (this.center.getZ() + 0.5);
		return dx * dx + dz * dz;
	}

	private boolean insideForbiddenZone(Entity e) {
		if (!this.hasZone) return false;
		return this.centerDistSq(e) < (double) this.minRadius * this.minRadius && Math.abs(e.getY() - this.center.getY()) < 120.0;
	}

	private boolean withinGuardArea(Entity e) {
		if (!this.hasZone) return true;
		if (this.ring) {
			double dx = e.getX() - (this.homePos.getX() + 0.5), dz = e.getZ() - (this.homePos.getZ() + 0.5);
			return dx * dx + dz * dz <= 40.0 * 40.0;
		}
		double limit = this.maxRadius + 6.0;
		return this.centerDistSq(e) <= limit * limit;
	}

	@Override
	protected void registerGoals() {
		this.goalSelector.addGoal(0, new FloatGoal(this));
		this.goalSelector.addGoal(1, new MeleeAttackGoal(this, 1.0, true));
		this.goalSelector.addGoal(2, new MoveTowardsRestrictionGoal(this, 0.9));
		this.goalSelector.addGoal(3, new ZonePatrolGoal(this));
		this.goalSelector.addGoal(4, new WaterAvoidingRandomStrollGoal(this, 0.8) {
			@Override
			public boolean canUse() {
				return !GoldenSkyGolemEntity.this.hasZone && super.canUse();
			}
		});
		this.goalSelector.addGoal(5, new LookAtPlayerGoal(this, Player.class, 8.0F));
		this.goalSelector.addGoal(6, new RandomLookAroundGoal(this));
		this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
		this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Mob.class, 5, false, false,
				e -> e instanceof Enemy && !this.insideForbiddenZone(e) && this.withinGuardArea(e)));
	}

	/** Yasak bolgedeki hicbir canli hedef alinmaz. */
	@Override
	public void setTarget(@Nullable LivingEntity target) {
		if (target != null && this.insideForbiddenZone(target)) return;
		super.setTarget(target);
	}

	@Override
	public void aiStep() {
		super.aiStep();
		if (this.level().isClientSide) return;
		this.fallDistance = 0.0F;
		if (this.hasZone && this.tickCount % 4 == 0) {
			LivingEntity target = this.getTarget();
			if (target != null && this.insideForbiddenZone(target)) this.setTarget(null);
			// Yasak bolgeye ya da bolge disina tasarsa isinlanmadan, yurueyerek dogus noktasina doner.
			if (this.getTarget() == null && this.getNavigation().isDone() && this.insideForbiddenZone(this)) {
				this.getNavigation().moveTo(this.homePos.getX() + 0.5, this.homePos.getY(), this.homePos.getZ() + 0.5, 1.0);
			}
		}
	}

	@Override
	public boolean causeFallDamage(float fallDistance, float multiplier, DamageSource source) {
		return false;
	}

	@Override
	public void addAdditionalSaveData(CompoundTag tag) {
		super.addAdditionalSaveData(tag);
		if (this.hasZone) {
			tag.putInt("TowerX", this.center.getX());
			tag.putInt("TowerY", this.center.getY());
			tag.putInt("TowerZ", this.center.getZ());
			tag.putInt("HomeX", this.homePos.getX());
			tag.putInt("HomeY", this.homePos.getY());
			tag.putInt("HomeZ", this.homePos.getZ());
			tag.putBoolean("RingZone", this.ring);
			tag.putInt("ExclusionR", this.minRadius);
			tag.putInt("GuardR", this.maxRadius);
		}
	}

	@Override
	public void readAdditionalSaveData(CompoundTag tag) {
		super.readAdditionalSaveData(tag);
		if (tag.contains("TowerX")) {
			BlockPos c = new BlockPos(tag.getInt("TowerX"), tag.getInt("TowerY"), tag.getInt("TowerZ"));
			BlockPos h = tag.contains("HomeX") ? new BlockPos(tag.getInt("HomeX"), tag.getInt("HomeY"), tag.getInt("HomeZ")) : this.blockPosition();
			this.setZone(c, h, tag.getBoolean("RingZone"), tag.getInt("ExclusionR"), tag.getInt("GuardR"));
		}
	}

	@Override
	protected SoundEvent getHurtSound(DamageSource source) {
		return SoundEvents.IRON_GOLEM_HURT;
	}

	@Override
	protected SoundEvent getDeathSound() {
		return SoundEvents.IRON_GOLEM_DEATH;
	}

	/**
	 * Avlu: duvarin ic cevresine yakin seritte (%75) ya da avlu halkasinda, mevcut acidan biraz ileri/geri noktalara yurur.
	 * Halka: dogus noktasinin yaricapi civarinda (halka yolu), dogus acisinin +-24 blok yayi icinde noktalara yurur.
	 */
	private static class ZonePatrolGoal extends Goal {
		private final GoldenSkyGolemEntity golem;

		ZonePatrolGoal(GoldenSkyGolemEntity golem) {
			this.golem = golem;
			this.setFlags(EnumSet.of(Goal.Flag.MOVE));
		}

		@Override
		public boolean canUse() {
			return this.golem.hasZone && this.golem.getTarget() == null && this.golem.getRandom().nextInt(40) == 0;
		}

		@Override
		public boolean canContinueToUse() {
			return !this.golem.getNavigation().isDone() && this.golem.getTarget() == null;
		}

		@Override
		public void start() {
			GoldenSkyGolemEntity g = this.golem;
			double cx = g.center.getX() + 0.5, cz = g.center.getZ() + 0.5;
			double ang, radius;
			if (g.ring) {
				double hx = g.homePos.getX() + 0.5 - cx, hz = g.homePos.getZ() + 0.5 - cz;
				double homeR = Math.max(1.0, Math.sqrt(hx * hx + hz * hz));
				ang = Math.atan2(hz, hx) + (g.getRandom().nextDouble() - 0.5) * 2.0 * (24.0 / homeR);
				radius = Mth.clamp(homeR + (g.getRandom().nextDouble() - 0.5) * 8.0, g.minRadius + 8, g.maxRadius - 6);
			} else {
				double lo = Math.max(g.minRadius + 4, g.maxRadius - 9), hi = g.maxRadius - 1;
				if (g.getRandom().nextInt(4) == 0) lo = g.minRadius + 3;
				radius = lo + g.getRandom().nextDouble() * Math.max(1.0, hi - lo);
				ang = Math.atan2(g.getZ() - cz, g.getX() - cx) + (g.getRandom().nextDouble() - 0.5) * 1.0;
			}
			double x = cx + Math.cos(ang) * radius;
			double z = cz + Math.sin(ang) * radius;
			int y = g.level().getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, (int) Math.floor(x), (int) Math.floor(z));
			if (Math.abs(y - g.homePos.getY()) > 4) return;
			g.getNavigation().moveTo(x, y, z, 0.8);
		}

		@Override
		public void stop() {
			this.golem.getNavigation().stop();
		}
	}
}
