package com.arkcraft.item;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class DinoSaddleItem extends Item {
    private final String dinoSpeciesId;
    private final float armorValue;

    public DinoSaddleItem(Properties properties, String dinoSpeciesId, float armorValue) {
        super(properties);
        this.dinoSpeciesId = dinoSpeciesId;
        this.armorValue = armorValue;
    }

    public String getDinoSpeciesId() {
        return dinoSpeciesId;
    }

    public float getArmorValue() {
        return armorValue;
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tooltip.arkcraft.saddle_armor", String.format("%.0f", armorValue))
                .withStyle(ChatFormatting.GOLD));
        tooltip.add(Component.translatable("tooltip.arkcraft.saddle_hint").withStyle(ChatFormatting.GRAY));
    }
}
