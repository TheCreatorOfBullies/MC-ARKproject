package com.arkcraft.block;

import com.arkcraft.registry.ModItems;
import com.arkcraft.survivor.SurvivorCapability;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.BushBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

public class ArkBerryBushBlock extends BushBlock {
    public static final IntegerProperty AGE = BlockStateProperties.AGE_3;
    private static final VoxelShape SMALL_SHAPE = Block.box(3.0D, 0.0D, 3.0D, 13.0D, 9.0D, 13.0D);
    private static final VoxelShape FULL_SHAPE  = Block.box(1.0D, 0.0D, 1.0D, 15.0D, 15.0D, 15.0D);

    public ArkBerryBushBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any().setValue(AGE, 3));
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return state.getValue(AGE) < 2 ? SMALL_SHAPE : FULL_SHAPE;
    }

    @Override
    public boolean isRandomlyTicking(BlockState state) {
        return state.getValue(AGE) < 3;
    }

    @Override
    public void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        int age = state.getValue(AGE);
        if (age < 3 && random.nextInt(4) == 0) {
            level.setBlock(pos, state.setValue(AGE, age + 1), 2);
        }
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        int age = state.getValue(AGE);
        if (age <= 0) {
            return InteractionResult.PASS;
        }
        if (!level.isClientSide) {
            RandomSource rng = level.random;
            int fiberCount = 1 + rng.nextInt(3);
            popResource(level, pos, new ItemStack(ModItems.FIBER.get(), fiberCount));

            int berryRolls = age >= 3 ? 2 + rng.nextInt(3) : 1 + rng.nextInt(2);
            for (int i = 0; i < berryRolls; i++) {
                popResource(level, pos, pickRandomBerry(rng, 1 + rng.nextInt(2)));
            }

            level.playSound(null, pos, SoundEvents.SWEET_BERRY_BUSH_PICK_BERRIES, SoundSource.BLOCKS, 1.0F, 0.9F + rng.nextFloat() * 0.2F);
            level.setBlock(pos, state.setValue(AGE, 0), 2);

            SurvivorCapability.get(player).ifPresent(data -> data.addXp(3));
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    public static ItemStack pickRandomBerry(RandomSource rng, int count) {
        int roll = rng.nextInt(100);
        if (roll < 30) {
            return new ItemStack(ModItems.MEJOBERRY.get(), count);
        } else if (roll < 55) {
            return new ItemStack(ModItems.TINTOBERRY.get(), count);
        } else if (roll < 82) {
            return new ItemStack(ModItems.NARCOBERRY.get(), count);
        } else {
            return new ItemStack(ModItems.STIMBERRY.get(), count);
        }
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(AGE);
    }
}
