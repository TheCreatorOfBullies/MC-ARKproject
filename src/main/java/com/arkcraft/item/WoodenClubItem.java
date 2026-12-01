package com.arkcraft.item;

import com.arkcraft.entity.ArkDinoBase;
import com.arkcraft.survivor.SurvivorCapability;
import com.arkcraft.survivor.SurvivorData;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class WoodenClubItem extends SwordItem {
    private final float baseTorpor;

    public WoodenClubItem(Tier tier, int attackDamageMod, float attackSpeedMod, float baseTorpor, Properties properties) {
        super(tier, attackDamageMod, attackSpeedMod, properties);
        this.baseTorpor = baseTorpor;
    }

    @Override
    public boolean hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        float meleeMult = 1.0f;
        if (attacker instanceof Player player) {
            meleeMult = SurvivorCapability.get(player).map(SurvivorData::getMeleeMultiplier).orElse(1.0f);
        }
        float totalTorpor = baseTorpor * meleeMult;

        if (target instanceof ArkDinoBase dino) {
            dino.addTorpor(totalTorpor, attacker);
        } else if (target instanceof Player targetPlayer) {
            SurvivorCapability.get(targetPlayer).ifPresent(d -> d.setTorpor(d.getTorpor() + totalTorpor * 0.65f));
        }

        attacker.level().playSound(null, target.getX(), target.getY(), target.getZ(),
                SoundEvents.WOOD_HIT, SoundSource.PLAYERS, 1.0F, 0.75F);
        stack.hurtAndBreak(1, attacker, e -> e.broadcastBreakEvent(EquipmentSlot.MAINHAND));
        return true;
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tooltip.arkcraft.club_torpor", String.format("%.0f", baseTorpor))
                .withStyle(ChatFormatting.LIGHT_PURPLE));
    }
}
