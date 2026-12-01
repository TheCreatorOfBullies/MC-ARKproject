package com.arkcraft.entity.dino;

import com.arkcraft.entity.ArkDinoBase;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public class TriceratopsEntity extends ArkDinoBase {
    public TriceratopsEntity(EntityType<? extends PathfinderMob> type, Level level) {
        super(type, level);
        this.setMaxUpStep(1.5F);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return PathfinderMob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 76.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.23D)
                .add(Attributes.ATTACK_DAMAGE, 8.5D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.65D)
                .add(Attributes.FOLLOW_RANGE, 20.0D);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new UnconsciousOrRootedGoal(this));
        this.goalSelector.addGoal(1, new FloatGoal(this));
        this.goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.2D, true));
        this.goalSelector.addGoal(3, new FollowSurvivorOwnerGoal(this, 1.1D));
        this.goalSelector.addGoal(4, new WaterAvoidingRandomStrollGoal(this, 0.85D));
        this.goalSelector.addGoal(5, new LookAtPlayerGoal(this, Player.class, 7.0F));
        this.goalSelector.addGoal(6, new RandomLookAroundGoal(this));

        this.targetSelector.addGoal(1, new DefendOwnerTargetGoal(this));
        this.targetSelector.addGoal(2, new HurtByTargetGoal(this).setAlertOthers());
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        // Authentic ARK Triceratops armored frill reduces frontal projectile impact!
        if (source.isIndirect() && source.getSourcePosition() != null) {
            Vec3 toSource = source.getSourcePosition().subtract(this.position()).normalize();
            if (toSource.dot(this.getLookAngle()) > 0.35D) {
                amount *= 0.45F;
            }
        }
        return super.hurt(source, amount);
    }

    @Override
    public void performPrimaryMountAbility(ServerPlayer rider) {
        super.performPrimaryMountAbility(rider);
        // Trike Horn Ram Charge + Extra Berry/Thatch Harvest
        Vec3 look = this.getLookAngle();
        this.setDeltaMovement(this.getDeltaMovement().add(look.x * 0.95D, 0.12D, look.z * 0.95D));
        this.hasImpulse = true;
        harvestFoliageInFront(rider, 5);
        this.level().playSound(null, getX(), getY(), getZ(),
                SoundEvents.RAVAGER_ATTACK, SoundSource.PLAYERS, 1.0F, 0.95F);
    }

    @Override public String getSpeciesId() { return "triceratops"; }
    @Override public boolean isHerbivore() { return true; }
    @Override public boolean canBeRidden() { return true; }
    @Override public boolean canBeBolaRooted() { return false; }
    @Override public float getBaseTorpor() { return 360.0f; }
    @Override public float getTorporDecayPerSecond() { return 0.95f; }
    @Override public float getBaseCarryWeight() { return 365.0f; }

    @Override
    public double getPassengersRidingOffset() {
        return 1.65D;
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.COW_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.RAVAGER_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.RAVAGER_DEATH;
    }
}
