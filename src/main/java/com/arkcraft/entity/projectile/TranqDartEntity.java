package com.arkcraft.entity.projectile;

import com.arkcraft.entity.ArkDinoBase;
import com.arkcraft.registry.ModEntities;
import com.arkcraft.registry.ModItems;
import com.arkcraft.survivor.SurvivorCapability;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraftforge.network.NetworkHooks;

public class TranqDartEntity extends ThrowableItemProjectile {
    private static final EntityDataAccessor<Boolean> DATA_STONE_MODE =
            SynchedEntityData.defineId(TranqDartEntity.class, EntityDataSerializers.BOOLEAN);

    private float directDamage = 1.5F;
    private float torporAmount = 200.0F;

    public TranqDartEntity(EntityType<? extends TranqDartEntity> type, Level level) {
        super(type, level);
    }

    public TranqDartEntity(Level level, LivingEntity shooter, float directDamage, float torporAmount, boolean stoneMode) {
        super(ModEntities.TRANQ_DART.get(), shooter, level);
        this.directDamage = directDamage;
        this.torporAmount = torporAmount;
        this.entityData.set(DATA_STONE_MODE, stoneMode);
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(DATA_STONE_MODE, false);
    }

    public boolean isStoneMode() {
        return this.entityData.get(DATA_STONE_MODE);
    }

    @Override
    protected Item getDefaultItem() {
        return isStoneMode() ? Items.COBBLESTONE : ModItems.TRANQ_DART.get();
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide && !isStoneMode()) {
            this.level().addParticle(ParticleTypes.WITCH,
                    this.getX(), this.getY(), this.getZ(), 0.0D, 0.0D, 0.0D);
        }
    }

    @Override
    protected void onHitEntity(EntityHitResult result) {
        super.onHitEntity(result);
        Entity hit = result.getEntity();
        if (!this.level().isClientSide && hit instanceof LivingEntity living) {
            LivingEntity shooter = this.getOwner() instanceof LivingEntity l ? l : null;
            living.hurt(this.damageSources().thrown(this, this.getOwner()), directDamage);

            if (living instanceof ArkDinoBase dino) {
                if (isStoneMode()) {
                    dino.addTorpor(torporAmount, shooter);
                } else {
                    dino.addTorporWithOverTime(torporAmount * 0.65f, torporAmount * 0.35f, 100, shooter);
                }
            } else if (living instanceof Player targetPlayer) {
                SurvivorCapability.get(targetPlayer).ifPresent(d -> d.setTorpor(d.getTorpor() + torporAmount * 0.35f));
            }
        }
    }

    @Override
    protected void onHit(HitResult result) {
        super.onHit(result);
        if (!this.level().isClientSide) {
            this.discard();
        }
    }

    @Override
    public Packet<ClientGamePacketListener> getAddEntityPacket() {
        return NetworkHooks.getEntitySpawningPacket(this);
    }
}
