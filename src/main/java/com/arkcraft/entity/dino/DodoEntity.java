package com.arkcraft.entity.dino;

import com.arkcraft.entity.ArkDinoBase;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.PanicGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public class DodoEntity extends ArkDinoBase {
    private int eggTimer = 3600;

    public DodoEntity(EntityType<? extends PathfinderMob> type, Level level) {
        super(type, level);
        this.setMaxUpStep(0.6F);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return PathfinderMob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 14.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.22D)
                .add(Attributes.ATTACK_DAMAGE, 1.0D)
                .add(Attributes.FOLLOW_RANGE, 16.0D);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new UnconsciousOrRootedGoal(this));
        this.goalSelector.addGoal(1, new FloatGoal(this));
        this.goalSelector.addGoal(2, new PanicGoal(this, 1.35D));
        this.goalSelector.addGoal(3, new FollowSurvivorOwnerGoal(this, 1.15D));
        this.goalSelector.addGoal(4, new WaterAvoidingRandomStrollGoal(this, 0.9D));
        this.goalSelector.addGoal(5, new LookAtPlayerGoal(this, Player.class, 6.0F));
        this.goalSelector.addGoal(6, new RandomLookAroundGoal(this));
    }

    @Override
    public void aiStep() {
        super.aiStep();
        Vec3 v = this.getDeltaMovement();
        if (!this.onGround() && v.y < 0.0D) {
            this.setDeltaMovement(v.multiply(1.0D, 0.65D, 1.0D));
            this.fallDistance = 0.0F;
        }
        if (!this.level().isClientSide && this.isAlive() && isTamed() && isFemale() && !isUnconscious() && --eggTimer <= 0) {
            this.playSound(SoundEvents.CHICKEN_EGG, 1.0F, 0.85F);
            this.spawnAtLocation(Items.EGG);
            this.eggTimer = 3600 + this.random.nextInt(2400);
        }
    }

    @Override public String getSpeciesId() { return "dodo"; }
    @Override public boolean isHerbivore() { return true; }
    @Override public boolean canBeRidden() { return false; }
    @Override public boolean canBeBolaRooted() { return true; }
    @Override public float getBaseTorpor() { return 40.0f; }
    @Override public float getTorporDecayPerSecond() { return 0.35f; }
    @Override public float getBaseCarryWeight() { return 45.0f; }

    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.CHICKEN_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.CHICKEN_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.CHICKEN_DEATH;
    }
}
