package com.arkcraft.block;

import com.arkcraft.network.ModNetwork;
import com.arkcraft.registry.ModItems;
import com.arkcraft.survivor.SurvivorCapability;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

public class SupplyCrateBlock extends Block {
    private final int requiredLevel;

    public SupplyCrateBlock(Properties properties, int requiredLevel) {
        super(properties);
        this.requiredLevel = requiredLevel;
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        for (int y = 1; y <= 18; y += 2) {
            level.addParticle(ParticleTypes.END_ROD,
                    pos.getX() + 0.5D + (random.nextDouble() - 0.5D) * 0.25D,
                    pos.getY() + y,
                    pos.getZ() + 0.5D + (random.nextDouble() - 0.5D) * 0.25D,
                    0.0D, 0.06D, 0.0D);
        }
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        if (!level.isClientSide && player instanceof ServerPlayer serverPlayer) {
            SurvivorCapability.get(serverPlayer).ifPresent(data -> {
                if (data.getLevel() < requiredLevel) {
                    serverPlayer.displayClientMessage(Component.translatable("message.arkcraft.supply_locked", requiredLevel)
                            .withStyle(ChatFormatting.RED), true);
                    return;
                }

                RandomSource rng = level.random;
                popResource(level, pos, new ItemStack(ModItems.NARCOTIC.get(), 4 + rng.nextInt(6)));
                popResource(level, pos, new ItemStack(ModItems.TRANQ_ARROW.get(), 8 + rng.nextInt(12)));
                popResource(level, pos, new ItemStack(ModItems.COOKED_PRIME_MEAT.get(), 2 + rng.nextInt(4)));
                popResource(level, pos, new ItemStack(ModItems.METAL_INGOT.get(), 3 + rng.nextInt(6)));

                int bonusRoll = rng.nextInt(100);
                if (bonusRoll < 25) {
                    popResource(level, pos, new ItemStack(ModItems.RAPTOR_SADDLE.get()));
                } else if (bonusRoll < 45) {
                    popResource(level, pos, new ItemStack(ModItems.TRIKE_SADDLE.get()));
                } else if (bonusRoll < 65) {
                    popResource(level, pos, new ItemStack(ModItems.PTERANODON_SADDLE.get()));
                } else if (bonusRoll < 82) {
                    popResource(level, pos, new ItemStack(ModItems.LONGNECK_RIFLE.get()));
                    popResource(level, pos, new ItemStack(ModItems.TRANQ_DART.get(), 8));
                } else {
                    popResource(level, pos, new ItemStack(ModItems.REX_SADDLE.get()));
                }

                data.addXp(35);
                ModNetwork.syncSurvivor(serverPlayer, data);
                level.playSound(null, pos, SoundEvents.BEACON_ACTIVATE, SoundSource.BLOCKS, 1.0F, 1.25F);
                level.setBlock(pos, Blocks.AIR.defaultBlockState(), 3);
                serverPlayer.displayClientMessage(Component.translatable("message.arkcraft.supply_claimed")
                        .withStyle(ChatFormatting.AQUA), true);
            });
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
}
