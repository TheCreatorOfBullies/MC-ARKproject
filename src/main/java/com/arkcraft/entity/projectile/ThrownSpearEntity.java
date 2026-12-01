package com.arkcraft.entity.projectile;

import com.arkcraft.registry.ModEntities;
import com.arkcraft.registry.ModItems;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraftforge.network.NetworkHooks;

public class ThrownSpearEntity extends AbstractArrow {
    public ThrownSpearEntity(EntityType<? extends ThrownSpearEntity> type, Level level) {
        super(type, level);
        this.setBaseDamage(4.5D);
    }

    public ThrownSpearEntity(Level level, LivingEntity shooter) {
        super(ModEntities.THROWN_SPEAR.get(), shooter, level);
        this.setBaseDamage(4.5D);
    }

    @Override
    protected ItemStack getPickupItem() {
        return new ItemStack(ModItems.WOODEN_SPEAR.get());
    }

    @Override
    protected SoundEvent getDefaultHitGroundSoundEvent() {
        return SoundEvents.TRIDENT_HIT_GROUND;
    }

    @Override
    public Packet<ClientGamePacketListener> getAddEntityPacket() {
        return NetworkHooks.getEntitySpawningPacket(this);
    }
}
