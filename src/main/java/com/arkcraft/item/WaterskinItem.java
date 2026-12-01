package com.arkcraft.item;

import com.arkcraft.network.ModNetwork;
import com.arkcraft.survivor.SurvivorCapability;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class WaterskinItem extends Item {
    public static final int MAX_CHARGES = 4;

    public WaterskinItem(Properties properties) {
        super(properties);
    }

    public static int getWaterCharges(ItemStack stack) {
        CompoundTag tag = stack.getTag();
        return tag != null && tag.contains("WaterCharges") ? tag.getInt("WaterCharges") : 2;
    }

    public static void setWaterCharges(ItemStack stack, int charges) {
        stack.getOrCreateTag().putInt("WaterCharges", Mth.clamp(charges, 0, MAX_CHARGES));
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        BlockHitResult hitResult = getPlayerPOVHitResult(level, player, ClipContext.Fluid.SOURCE_ONLY);
        if (hitResult.getType() == HitResult.Type.BLOCK) {
            BlockPos pos = hitResult.getBlockPos();
            if (level.getFluidState(pos).is(FluidTags.WATER)) {
                setWaterCharges(stack, MAX_CHARGES);
                level.playSound(player, pos, SoundEvents.BOTTLE_FILL, SoundSource.PLAYERS, 1.0F, 1.0F);
                return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
            }
        }

        if (getWaterCharges(stack) > 0) {
            return ItemUtils.startUsingInstantly(level, player, hand);
        }
        return InteractionResultHolder.fail(stack);
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity entity) {
        int charges = getWaterCharges(stack);
        if (charges > 0 && !level.isClientSide && entity instanceof ServerPlayer serverPlayer) {
            setWaterCharges(stack, charges - 1);
            SurvivorCapability.get(serverPlayer).ifPresent(data -> {
                data.setWater(data.getWater() + 45.0f);
                ModNetwork.syncSurvivor(serverPlayer, data);
            });
        }
        return stack;
    }

    @Override
    public int getUseDuration(ItemStack stack) {
        return 24;
    }

    @Override
    public UseAnim getUseAnimation(ItemStack stack) {
        return UseAnim.DRINK;
    }

    @Override
    public boolean isBarVisible(ItemStack stack) {
        return true;
    }

    @Override
    public int getBarWidth(ItemStack stack) {
        return Math.round(13.0F * getWaterCharges(stack) / (float) MAX_CHARGES);
    }

    @Override
    public int getBarColor(ItemStack stack) {
        return 0x34A8FF;
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        int charges = getWaterCharges(stack);
        tooltip.add(Component.translatable("tooltip.arkcraft.waterskin", charges * 25).withStyle(ChatFormatting.AQUA));
    }
}
