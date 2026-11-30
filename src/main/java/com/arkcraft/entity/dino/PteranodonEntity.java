package com.arkcraft.entity.dino;

import com.arkcraft.entity.ArkDinoBase;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.PanicGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.List;

public class PteranodonEntity extends ArkDinoBase {
    private int barrelRollTicks = 0;

    public PteranodonEntity(EntityType<? extends PathfinderMob> type, Level level) {
        super(type, level);
        this.setMaxUpStep(1.0F);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return PathfinderMob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 32.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.25D)
                .add(Attributes.ATTACK_DAMAGE, 5.5D)
                .add(Attributes.FOLLOW_RANGE, 24.0D);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new UnconsciousOrRootedGoal(this));
        this.goalSelector.addGoal(1, new FloatGoal(this));
        this.goalSelector.addGoal(2, new PanicGoal(this, 1.45D));
        this.goalSelector.addGoal(3, new FollowSurvivorOwnerGoal(this, 1.25D));
        this.goalSelector.addGoal(4, new WaterAvoidingRandomStrollGoal(this, 0.9D));
        this.goalSelector.addGoal(5, new LookAtPlayerGoal(this, Player.class, 8.0F));
        this.goalSelector.addGoal(6, new RandomLookAroundGoal(this));
    }

    @Override
    public void tick() {
        super.tick();
        if (barrelRollTicks > 0) {
            barrelRollTicks--;
        }
        if (!this.isFlying() && !this.onGround() && this.getDeltaMovement().y < 0.0D && !isUnconscious()) {
            this.setDeltaMovement(this.getDeltaMovement().multiply(1.0D, 0.72D, 1.0D));
            this.fallDistance = 0.0F;
        }
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        boolean hit = super.hurt(source, amount);
        // Wild Pteranodon tries to bolt upward unless Bola-rooted!
        if (hit && !this.level().isClientSide && !isTamed() && !isUnconscious() && !isBolaRooted()) {
            Vec3 away = this.getLookAngle().scale(0.65D);
            this.setDeltaMovement(away.x, 0.55D, away.z);
        }
        return hit;
    }

    @Override
    public void performPrimaryMountAbility(ServerPlayer rider) {
        if (getDinoStamina() < 18.0f) return;
        setDinoStamina(getDinoStamina() - 18.0f);
        barrelRollTicks = 14;
        triggerRoarAnim(14); // Used by PteranodonModel for 360-degree Barrel Roll spin!

        Vec3 look = rider.getLookAngle().normalize();
        this.setDeltaMovement(look.scale(1.65D));
        this.hasImpulse = true;

        AABB box = this.getBoundingBox().expandTowards(look.scale(3.5D)).inflate(1.2D);
        List<LivingEntity> hitList = this.level().getEntitiesOfClass(LivingEntity.class, box,
                e -> e != this && e != rider && !(e instanceof ArkDinoBase d && d.isOwnedBy(rider)));
        float dmg = (float) this.getAttributeValue(Attributes.ATTACK_DAMAGE) * 2.0F;
        for (LivingEntity target : hitList) {
            target.hurt(this.damageSources().mobAttack(this), dmg);
        }

        this.level().playSound(null, getX(), getY(), getZ(),
                SoundEvents.PHANTOM_FLAP, SoundSource.PLAYERS, 1.2F, 1.2F);
    }

    @Override public boolean canFlyMount() { return true; }
    @Override public String getSpeciesId() { return "pteranodon"; }
    @Override public boolean isHerbivore() { return false; }
    @Override public boolean canBeRidden() { return true; }
    @Override public boolean canBeBolaRooted() { return true; }
    @Override public float getBaseTorpor() { return 145.0f; }
    @Override public float getTorporDecayPerSecond() { return 0.65f; }
    @Override public float getBaseCarryWeight() { return 165.0f; }

    @Override
    public double getPassengersRidingOffset() {
        return 0.92D;
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.PHANTOM_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.PHANTOM_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.PHANTOM_DEATH;
    }
}
