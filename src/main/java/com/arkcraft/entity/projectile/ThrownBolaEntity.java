package com.arkcraft.entity.projectile;

import com.arkcraft.entity.ArkDinoBase;
import com.arkcraft.registry.ModEntities;
import com.arkcraft.registry.ModItems;
import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraftforge.network.NetworkHooks;

public class ThrownBolaEntity extends ThrowableItemProjectile {
    public ThrownBolaEntity(EntityType<? extends ThrownBolaEntity> type, Level level) {
        super(type, level);
    }

    public ThrownBolaEntity(Level level, LivingEntity shooter) {
        super(ModEntities.THROWN_BOLA.get(), shooter, level);
    }

    @Override
    protected Item getDefaultItem() {
        return ModItems.BOLA.get();
    }

    @Override
    protected void onHitEntity(EntityHitResult hitResult) {
        super.onHitEntity(hitResult);
        Entity hit = hitResult.getEntity();
        if (!this.level().isClientSide && hit instanceof LivingEntity living) {
            if (living instanceof ArkDinoBase dino) {
                if (dino.canBeBolaRooted()) {
                    dino.applyBolaRoot(300); // 15 seconds root
                    this.level().playSound(null, dino.getX(), dino.getY(), dino.getZ(),
                            SoundEvents.LEASH_KNOT_PLACE, SoundSource.PLAYERS, 1.2F, 0.85F);
                    if (this.getOwner() instanceof Player owner) {
                        owner.displayClientMessage(Component.translatable("message.arkcraft.bola_hit", dino.getDisplayName())
                                .withStyle(ChatFormatting.GOLD), true);
                    }
                } else if (this.getOwner() instanceof Player owner) {
                    owner.displayClientMessage(Component.translatable("message.arkcraft.bola_too_large")
                            .withStyle(ChatFormatting.RED), true);
                }
            } else if (living.getBbWidth() <= 1.3F) {
                living.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 240, 6));
            }
        }
    }

    @Override
    protected void onHit(HitResult hitResult) {
        super.onHit(hitResult);
        if (!this.level().isClientSide) {
            this.discard();
        } else {
            for (int i = 0; i < 6; i++) {
                this.level().addParticle(ParticleTypes.CRIT, this.getX(), this.getY(), this.getZ(), 0.0D, 0.05D, 0.0D);
            }
        }
    }

    @Override
    public Packet<ClientGamePacketListener> getAddEntityPacket() {
        return NetworkHooks.getEntitySpawningPacket(this);
    }
}
