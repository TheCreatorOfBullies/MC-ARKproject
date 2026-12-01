package com.arkcraft.item;

import com.arkcraft.network.ModNetwork;
import com.arkcraft.survivor.SurvivorCapability;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class ArkConsumableItem extends Item {
    private final float torporDelta;
    private final float staminaDelta;
    private final float waterDelta;
    private final float healAmount;
    private final String tooltipKey;

    public ArkConsumableItem(Properties properties, float torporDelta, float staminaDelta, float waterDelta, float healAmount, String tooltipKey) {
        super(properties);
        this.torporDelta = torporDelta;
        this.staminaDelta = staminaDelta;
        this.waterDelta = waterDelta;
        this.healAmount = healAmount;
        this.tooltipKey = tooltipKey;
    }

    public float getTorporDelta() {
        return torporDelta;
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity entity) {
        ItemStack result = super.finishUsingItem(stack, level, entity);
        if (!level.isClientSide && entity instanceof ServerPlayer serverPlayer) {
            SurvivorCapability.get(serverPlayer).ifPresent(data -> {
                if (torporDelta != 0.0f) {
                    data.setTorpor(data.getTorpor() + torporDelta);
                }
                if (staminaDelta != 0.0f) {
                    data.setStamina(data.getStamina() + staminaDelta);
                }
                if (waterDelta != 0.0f) {
                    data.setWater(data.getWater() + waterDelta);
                }
                if (healAmount > 0.0f) {
                    serverPlayer.heal(healAmount);
                }
                ModNetwork.syncSurvivor(serverPlayer, data);
            });
        }
        return result;
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        if (tooltipKey != null && !tooltipKey.isEmpty()) {
            tooltip.add(Component.translatable(tooltipKey).withStyle(ChatFormatting.GRAY));
        }
    }
}
