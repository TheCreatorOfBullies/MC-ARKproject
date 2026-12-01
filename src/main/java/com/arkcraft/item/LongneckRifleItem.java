package com.arkcraft.item;

import com.arkcraft.entity.projectile.TranqDartEntity;
import com.arkcraft.registry.ModItems;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class LongneckRifleItem extends Item {
    public LongneckRifleItem(Properties properties) {
        super(properties);
    }

    private ItemStack findDart(Player player) {
        for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
            ItemStack s = player.getInventory().getItem(i);
            if (s.is(ModItems.TRANQ_DART.get())) {
                return s;
            }
        }
        return ItemStack.EMPTY;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack rifle = player.getItemInHand(hand);
        ItemStack dart = findDart(player);
        if (dart.isEmpty() && !player.getAbilities().instabuild) {
            level.playSound(player, player.getX(), player.getY(), player.getZ(),
                    SoundEvents.DISPENSER_FAIL, SoundSource.PLAYERS, 0.8F, 1.2F);
            return InteractionResultHolder.fail(rifle);
        }

        if (!level.isClientSide) {
            TranqDartEntity entity = new TranqDartEntity(level, player, 1.5F, 210.0F, false);
            entity.shootFromRotation(player, player.getXRot(), player.getYRot(), 0.0F, 4.2F, 0.25F);
            level.addFreshEntity(entity);

            level.playSound(null, player.getX(), player.getY(), player.getZ(),
                    SoundEvents.FIREWORK_ROCKET_BLAST, SoundSource.PLAYERS, 1.1F, 0.65F);

            if (!player.getAbilities().instabuild) {
                dart.shrink(1);
                rifle.hurtAndBreak(1, player, p -> p.broadcastBreakEvent(EquipmentSlot.MAINHAND));
            }
            // Authentic ARK Longneck single-shot reload cooldown (~2.2s)
            player.getCooldowns().addCooldown(this, 44);
        }

        // Slight ARK rifle recoil
        player.setXRot(Math.max(-89.0F, player.getXRot() - 2.4F));
        return InteractionResultHolder.sidedSuccess(rifle, level.isClientSide);
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tooltip.arkcraft.longneck_rifle").withStyle(ChatFormatting.GOLD));
    }
}
