package com.arkcraft.block;

import com.arkcraft.network.ModNetwork;
import com.arkcraft.network.S2COpenStationScreenPacket;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

public class ArkStationBlock extends Block {
    public enum StationType {
        MORTAR(1),
        SMITHY(2),
        OBELISK_TERMINAL(3);

        public final int tierId;
        StationType(int tierId) {
            this.tierId = tierId;
        }
    }

    private static final VoxelShape MORTAR_SHAPE   = Block.box(3.0D, 0.0D, 3.0D, 13.0D, 9.0D, 13.0D);
    private static final VoxelShape SMITHY_SHAPE   = Block.box(0.0D, 0.0D, 0.0D, 16.0D, 15.0D, 16.0D);
    private static final VoxelShape TERMINAL_SHAPE = Block.box(2.0D, 0.0D, 2.0D, 14.0D, 16.0D, 14.0D);

    private final StationType stationType;

    public ArkStationBlock(Properties properties, StationType stationType) {
        super(properties);
        this.stationType = stationType;
    }

    public StationType getStationType() {
        return stationType;
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return switch (stationType) {
            case MORTAR -> MORTAR_SHAPE;
            case SMITHY -> SMITHY_SHAPE;
            case OBELISK_TERMINAL -> TERMINAL_SHAPE;
        };
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        if (!level.isClientSide && player instanceof ServerPlayer serverPlayer) {
            ModNetwork.sendToPlayer(serverPlayer, new S2COpenStationScreenPacket(stationType.tierId, pos));
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
}
