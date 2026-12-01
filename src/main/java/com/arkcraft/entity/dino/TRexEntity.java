package com.arkcraft.entity.dino;

import com.arkcraft.entity.ArkDinoBase;
import com.arkcraft.survivor.SurvivorCapability;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;

import java.util.List;

public class TRexEntity extends ArkDinoBase {
    public TRexEntity(EntityType<? extends PathfinderMob> type, Level level) {
        super(type, level);
        this.setMaxUpStep(2.2F);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return PathfinderMob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 190.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.29D)
                .add(Attributes.ATTACK_DAMAGE, 18.0D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.90D)
                .add(Attributes.FOLLOW_RANGE, 36.0D);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new UnconsciousOrRootedGoal(this));
        this.goalSelector.addGoal(1, new FloatGoal(this));
        this.goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.22D, true));
        this.goalSelector.addGoal(3, new FollowSurvivorOwnerGoal(this, 1.15D));
        this.goalSelector.addGoal(4, new WaterAvoidingRandomStrollGoal(this, 0.85D));
        this.goalSelector.addGoal(5, new LookAtPlayerGoal(this, Player.class, 12.0F));
        this.goalSelector.addGoal(6, new RandomLookAroundGoal(this));

        this.targetSelector.addGoal(1, new DefendOwnerTargetGoal(this));
        this.targetSelector.addGoal(2, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(this, Player.class, 10, true, false,
                target -> !this.isTamed() && target instanceof Player p
                        && (this.distanceTo(p) < (SurvivorCapability.get(p).map(d -> d.isProne()).orElse(false) ? 12.0F : 28.0F))));
        this.targetSelector.addGoal(4, new NearestAttackableTargetGoal<>(this, Animal.class, 20, true, false,
                target -> !this.isTamed()));
    }

    @Override
    public void performSecondaryMountAbility(ServerPlayer rider) {
        // Iconic ARK T-Rex Terrifying Apex Roar!
        triggerRoarAnim(35);
        this.level().playSound(null, getX(), getY(), getZ(),
                SoundEvents.ENDER_DRAGON_GROWL, SoundSource.PLAYERS, 2.0F, 0.65F);

        AABB roarBox = this.getBoundingBox().inflate(18.0D);
        List<LivingEntity> nearby = this.level().getEntitiesOfClass(LivingEntity.class, roarBox,
                e -> e != this && e != rider && !(e instanceof ArkDinoBase d && d.isOwnedBy(rider)));
        for (LivingEntity e : nearby) {
            e.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 120, 1));
            e.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 120, 0));
        }
    }

    @Override public String getSpeciesId() { return "trex"; }
    @Override public boolean isHerbivore() { return false; }
    @Override public boolean canBeRidden() { return true; }
    @Override public boolean canBeBolaRooted() { return false; }
    @Override public float getBaseTorpor() { return 920.0f; }
    @Override public float getTorporDecayPerSecond() { return 1.85f; }
    @Override public float getBaseCarryWeight() { return 620.0f; }

    @Override
    public double getPassengersRidingOffset() {
        return 3.05D;
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.POLAR_BEAR_WARNING;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.ENDER_DRAGON_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.RAVAGER_DEATH;
    }
}
