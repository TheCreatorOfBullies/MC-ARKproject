package com.arkcraft.item;

import com.arkcraft.network.ModNetwork;
import com.arkcraft.network.S2COpenStationScreenPacket;
import com.arkcraft.survivor.SurvivorCapability;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class SpecimenImplantItem extends Item {
    public SpecimenImplantItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!level.isClientSide && player instanceof ServerPlayer serverPlayer) {
            ModNetwork.sendToPlayer(serverPlayer, new S2COpenStationScreenPacket(0, BlockPos.ZERO));
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tooltip.arkcraft.implant_desc").withStyle(ChatFormatting.AQUA));
        tooltip.add(Component.translatable("tooltip.arkcraft.implant_use").withStyle(ChatFormatting.GRAY));
        if (level != null && level.isClientSide) {
            net.minecraftforge.fml.DistExecutor.unsafeRunWhenOn(net.minecraftforge.api.distmarker.Dist.CLIENT,
                    () -> () -> com.arkcraft.client.ClientSurvivorCache.appendImplantTooltip(tooltip));
        }
    }

    @Override
    public boolean isFoil(ItemStack stack) {
        return true;
    }
}
