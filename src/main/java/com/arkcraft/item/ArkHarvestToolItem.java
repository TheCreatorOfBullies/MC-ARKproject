package com.arkcraft.item;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.item.DiggerItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class ArkHarvestToolItem extends DiggerItem {
    public enum ToolRole {
        PICK,
        HATCHET
    }

    private final ToolRole role;
    private final int yieldTier;

    public ArkHarvestToolItem(float attackDamageMod, float attackSpeedMod, Tier tier, ToolRole role, int yieldTier, Properties properties) {
        super(attackDamageMod, attackSpeedMod, tier,
                role == ToolRole.PICK ? BlockTags.MINEABLE_WITH_PICKAXE : BlockTags.MINEABLE_WITH_AXE,
                properties);
        this.role = role;
        this.yieldTier = yieldTier;
    }

    public ToolRole getRole() {
        return role;
    }

    public int getYieldTier() {
        return yieldTier;
    }

    @Override
    public float getDestroySpeed(ItemStack stack, BlockState state) {
        if (state.is(BlockTags.MINEABLE_WITH_PICKAXE) || state.is(BlockTags.MINEABLE_WITH_AXE)) {
            return this.speed;
        }
        return super.getDestroySpeed(stack, state);
    }

    @Override
    public boolean isCorrectToolForDrops(ItemStack stack, BlockState state) {
        if (state.is(BlockTags.MINEABLE_WITH_PICKAXE) || state.is(BlockTags.MINEABLE_WITH_AXE)) {
            return true;
        }
        return super.isCorrectToolForDrops(stack, state);
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        String key = role == ToolRole.PICK ? "tooltip.arkcraft.pick_role" : "tooltip.arkcraft.hatchet_role";
        tooltip.add(Component.translatable(key).withStyle(ChatFormatting.GRAY));
    }
}
