package com.arkcraft.entity.projectile;

import com.arkcraft.entity.ArkDinoBase;
import com.arkcraft.registry.ModEntities;
import com.arkcraft.registry.ModItems;
import com.arkcraft.survivor.SurvivorCapability;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraftforge.network.NetworkHooks;

public class TranqArrowEntity extends AbstractArrow {
    public TranqArrowEntity(EntityType<? extends TranqArrowEntity> type, Level level) {
        super(type, level);
        this.setBaseDamage(1.1D);
    }

    public TranqArrowEntity(Level level, LivingEntity shooter) {
        super(ModEntities.TRANQ_ARROW.get(), shooter, level);
        this.setBaseDamage(1.1D);
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide && !this.inGround) {
            this.level().addParticle(ParticleTypes.HAPPY_VILLAGER,
                    this.getX(), this.getY(), this.getZ(), 0.0D, 0.0D, 0.0D);
        }
    }

    @Override
    protected void onHitEntity(EntityHitResult result) {
        super.onHitEntity(result);
        Entity hit = result.getEntity();
        if (!this.level().isClientSide) {
            LivingEntity attacker = this.getOwner() instanceof LivingEntity l ? l : null;
            if (hit instanceof ArkDinoBase dino) {
                dino.addTorporWithOverTime(42.0f, 34.0f, 80, attacker);
            } else if (hit instanceof Player targetPlayer) {
                SurvivorCapability.get(targetPlayer).ifPresent(d -> d.setTorpor(d.getTorpor() + 35.0f));
            }
        }
    }

    @Override
    protected ItemStack getPickupItem() {
        return new ItemStack(ModItems.TRANQ_ARROW.get());
    }

    @Override
    public Packet<ClientGamePacketListener> getAddEntityPacket() {
        return NetworkHooks.getEntitySpawningPacket(this);
    }
}
