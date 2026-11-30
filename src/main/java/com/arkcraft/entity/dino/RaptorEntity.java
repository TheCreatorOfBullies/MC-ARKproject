package com.arkcraft.entity.dino;

import com.arkcraft.entity.ArkDinoBase;
import com.arkcraft.survivor.SurvivorCapability;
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
import net.minecraft.world.entity.ai.goal.LeapAtTargetGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public class RaptorEntity extends ArkDinoBase {
    public RaptorEntity(EntityType<? extends PathfinderMob> type, Level level) {
        super(type, level);
        this.setMaxUpStep(1.4F);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return PathfinderMob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 36.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.34D)
                .add(Attributes.ATTACK_DAMAGE, 6.0D)
                .add(Attributes.FOLLOW_RANGE, 24.0D);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new UnconsciousOrRootedGoal(this));
        this.goalSelector.addGoal(1, new FloatGoal(this));
        this.goalSelector.addGoal(2, new LeapAtTargetGoal(this, 0.45F));
        this.goalSelector.addGoal(3, new MeleeAttackGoal(this, 1.25D, true));
        this.goalSelector.addGoal(4, new FollowSurvivorOwnerGoal(this, 1.25D));
        this.goalSelector.addGoal(5, new WaterAvoidingRandomStrollGoal(this, 0.95D));
        this.goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 8.0F));
        this.goalSelector.addGoal(7, new RandomLookAroundGoal(this));

        this.targetSelector.addGoal(1, new DefendOwnerTargetGoal(this));
        this.targetSelector.addGoal(2, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(this, Player.class, 10, true, false,
                target -> !this.isTamed() && target instanceof Player p
                        && (this.distanceTo(p) < (SurvivorCapability.get(p).map(d -> d.isProne()).orElse(false) ? 7.5F : 18.0F))));
        this.targetSelector.addGoal(4, new NearestAttackableTargetGoal<>(this, DodoEntity.class, 15, true, false,
                target -> !this.isTamed()));
    }

    @Override
    public void performPrimaryMountAbility(ServerPlayer rider) {
        super.performPrimaryMountAbility(rider);
        // Raptor pounce lunge forward!
        if (this.onGround()) {
            Vec3 look = this.getLookAngle();
            this.setDeltaMovement(this.getDeltaMovement().add(look.x * 0.85D, 0.38D, look.z * 0.85D));
            this.hasImpulse = true;
            this.level().playSound(null, getX(), getY(), getZ(),
                    SoundEvents.FOX_AGGRO, SoundSource.PLAYERS, 1.0F, 0.8F);
        }
    }

    @Override public String getSpeciesId() { return "raptor"; }
    @Override public boolean isHerbivore() { return false; }
    @Override public boolean canBeRidden() { return true; }
    @Override public boolean canBeBolaRooted() { return true; }
    @Override public float getBaseTorpor() { return 180.0f; }
    @Override public float getTorporDecayPerSecond() { return 0.75f; }
    @Override public float getBaseCarryWeight() { return 140.0f; }

    @Override
    public double getPassengersRidingOffset() {
        return 1.15D;
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.PARROT_IMITATE_PHANTOM;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.FOX_SCREECH;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.FOX_DEATH;
    }
}
