package com.kyzanaa.heavendimensionon.entity;

import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.MoveTowardsRestrictionGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.SmallFireball;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

/**
 * Kizil Muhafiz: kule zirvesinin boss'u. Yakin dovus, kizil enerji (ates topu) salvosu ve yer carpmasi.
 * Oldurulunce zirve hazine sandigini acan anahtari birakir (loot: entities/crimson_tower_boss).
 */
public class CrimsonWardenEntity extends Monster {
	private final ServerBossEvent bossEvent = new ServerBossEvent(this.getDisplayName(), BossEvent.BossBarColor.RED, BossEvent.BossBarOverlay.NOTCHED_10);
	private BlockPos home;
	private int homeRadius = 16;

	public CrimsonWardenEntity(EntityType<? extends CrimsonWardenEntity> type, Level level) {
		super(type, level);
		this.xpReward = 500;
		this.setPersistenceRequired();
	}

	public static AttributeSupplier.Builder createAttributes() {
		return Monster.createMonsterAttributes()
				.add(Attributes.MAX_HEALTH, 400.0)
				.add(Attributes.ATTACK_DAMAGE, 14.0)
				.add(Attributes.ATTACK_KNOCKBACK, 1.5)
				.add(Attributes.MOVEMENT_SPEED, 0.27)
				.add(Attributes.KNOCKBACK_RESISTANCE, 1.0)
				.add(Attributes.FOLLOW_RANGE, 48.0)
				.add(Attributes.ARMOR, 10.0);
	}

	/** Boss'u zirve odasinda dogurur ve kule merkezine baglar. */
	public static void spawnAt(ServerLevel level, @Nullable BlockPos pos, @Nullable BlockPos home) {
		if (pos == null) return;
		CrimsonWardenEntity boss = ModEntities.CRIMSON_TOWER_BOSS.create(level);
		if (boss == null) return;
		boss.moveTo(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, level.random.nextFloat() * 360.0F, 0.0F);
		boss.setHome(pos, 14);
		boss.finalizeSpawn(level, level.getCurrentDifficultyAt(pos), MobSpawnType.EVENT, null);
		level.addFreshEntity(boss);
	}

	public void setHome(BlockPos pos, int radius) {
		this.home = pos;
		this.homeRadius = radius;
		this.restrictTo(pos, radius);
	}

	@Override
	protected void registerGoals() {
		this.goalSelector.addGoal(0, new FloatGoal(this));
		this.goalSelector.addGoal(1, new EnergyAttackGoal(this));
		this.goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.0, true));
		this.goalSelector.addGoal(3, new MoveTowardsRestrictionGoal(this, 1.0));
		this.goalSelector.addGoal(4, new WaterAvoidingRandomStrollGoal(this, 0.8));
		this.goalSelector.addGoal(5, new LookAtPlayerGoal(this, Player.class, 16.0F));
		this.goalSelector.addGoal(6, new RandomLookAroundGoal(this));
		this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
		this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
	}

	@Override
	protected void customServerAiStep() {
		super.customServerAiStep();
		this.bossEvent.setProgress(this.getHealth() / this.getMaxHealth());
	}

	@Override
	public void startSeenByPlayer(ServerPlayer player) {
		super.startSeenByPlayer(player);
		this.bossEvent.addPlayer(player);
	}

	@Override
	public void stopSeenByPlayer(ServerPlayer player) {
		super.stopSeenByPlayer(player);
		this.bossEvent.removePlayer(player);
	}

	@Override
	public void setCustomName(@Nullable Component name) {
		super.setCustomName(name);
		this.bossEvent.setName(this.getDisplayName());
	}

	/** Baris modunda yok olmasin: anahtar yine de elde edilebilsin. */
	@Override
	protected boolean shouldDespawnInPeaceful() {
		return false;
	}

	@Override
	public boolean removeWhenFarAway(double distance) {
		return false;
	}

	@Override
	public void addAdditionalSaveData(CompoundTag tag) {
		super.addAdditionalSaveData(tag);
		if (this.home != null) {
			tag.putInt("HomeX", this.home.getX());
			tag.putInt("HomeY", this.home.getY());
			tag.putInt("HomeZ", this.home.getZ());
			tag.putInt("HomeR", this.homeRadius);
		}
	}

	@Override
	public void readAdditionalSaveData(CompoundTag tag) {
		super.readAdditionalSaveData(tag);
		if (tag.contains("HomeX")) {
			this.setHome(new BlockPos(tag.getInt("HomeX"), tag.getInt("HomeY"), tag.getInt("HomeZ")), tag.getInt("HomeR"));
		}
		if (this.hasCustomName()) {
			this.bossEvent.setName(this.getDisplayName());
		}
	}

	@Override
	protected SoundEvent getAmbientSound() {
		return SoundEvents.WITHER_AMBIENT;
	}

	@Override
	protected SoundEvent getHurtSound(DamageSource source) {
		return SoundEvents.WITHER_HURT;
	}

	@Override
	protected SoundEvent getDeathSound() {
		return SoundEvents.WITHER_DEATH;
	}

	/** Menzile gore: yakinda yer carpmasi, uzakta uclu kizil enerji salvosu. Hareketi engellemez (bayraksiz). */
	private static class EnergyAttackGoal extends Goal {
		private final CrimsonWardenEntity boss;
		private int slamCooldown = 100;
		private int volleyCooldown = 60;

		EnergyAttackGoal(CrimsonWardenEntity boss) {
			this.boss = boss;
		}

		@Override
		public boolean canUse() {
			return this.boss.getTarget() != null && this.boss.getTarget().isAlive();
		}

		@Override
		public boolean requiresUpdateEveryTick() {
			return true;
		}

		@Override
		public void tick() {
			LivingEntity target = this.boss.getTarget();
			if (target == null || !(this.boss.level() instanceof ServerLevel level)) return;
			double distSqr = this.boss.distanceToSqr(target);
			boolean enraged = this.boss.getHealth() < this.boss.getMaxHealth() * 0.5F;
			this.slamCooldown--;
			this.volleyCooldown--;
			if (this.slamCooldown <= 0 && distSqr < 49.0) {
				this.slam(level);
				this.slamCooldown = (enraged ? 80 : 130) + this.boss.getRandom().nextInt(40);
			} else if (this.volleyCooldown <= 0 && distSqr > 16.0 && this.boss.hasLineOfSight(target)) {
				this.volley(level, target, enraged ? 5 : 3);
				this.volleyCooldown = (enraged ? 45 : 75) + this.boss.getRandom().nextInt(30);
			}
		}

		private void slam(ServerLevel level) {
			this.boss.playSound(SoundEvents.ANVIL_LAND, 2.0F, 0.6F);
			level.sendParticles(ParticleTypes.EXPLOSION, this.boss.getX(), this.boss.getY() + 0.2, this.boss.getZ(), 10, 3.0, 0.2, 3.0, 0.0);
			level.sendParticles(ParticleTypes.CRIMSON_SPORE, this.boss.getX(), this.boss.getY() + 0.5, this.boss.getZ(), 60, 3.5, 0.5, 3.5, 0.05);
			List<LivingEntity> victims = level.getEntitiesOfClass(LivingEntity.class, this.boss.getBoundingBox().inflate(6.0, 1.5, 6.0),
					e -> e != this.boss && !(e instanceof Monster));
			for (LivingEntity e : victims) {
				e.hurt(this.boss.damageSources().mobAttack(this.boss), 10.0F);
				e.knockback(1.4, this.boss.getX() - e.getX(), this.boss.getZ() - e.getZ());
				e.setDeltaMovement(e.getDeltaMovement().add(0.0, 0.5, 0.0));
				e.hurtMarked = true;
			}
		}

		private void volley(ServerLevel level, LivingEntity target, int count) {
			this.boss.playSound(SoundEvents.BLAZE_SHOOT, 2.0F, 0.7F);
			Vec3 dir = target.getEyePosition().subtract(this.boss.getEyePosition()).normalize();
			int half = count / 2;
			for (int i = -half; i <= half; i++) {
				Vec3 d = dir.yRot(i * 0.16F);
				SmallFireball ball = new SmallFireball(level, this.boss, d.scale(0.9));
				ball.setPos(this.boss.getX() + d.x * 1.6, this.boss.getEyeY() - 0.3, this.boss.getZ() + d.z * 1.6);
				level.addFreshEntity(ball);
			}
		}
	}
}
