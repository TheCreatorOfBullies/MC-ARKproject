package com.arkcraft.world;

import com.arkcraft.block.ArkBerryBushBlock;
import com.arkcraft.registry.ModBlocks;
import com.mojang.datafixers.util.Pair;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;

import java.util.Set;

public final class ArkIslandDirector {
    private ArkIslandDirector() {}

    public static void ensureInitialized(ServerLevel overworld) {
        ArkIslandSavedData data = ArkIslandSavedData.get(overworld);
        if (data.isInitialized()) return;

        BlockPos origin = overworld.getSharedSpawnPos();
        data.setGreenObeliskPos(new BlockPos(origin.getX() - 360, 0, origin.getZ() + 160));
        data.setBlueObeliskPos(new BlockPos(origin.getX() + 30, 0, origin.getZ() - 440));
        data.setRedObeliskPos(new BlockPos(origin.getX() + 380, 0, origin.getZ() + 210));
        data.setInitialized(true);
    }

    public static void tickWorldEvents(ServerLevel overworld) {
        ensureInitialized(overworld);
        ArkIslandSavedData data = ArkIslandSavedData.get(overworld);

        for (ServerPlayer player : overworld.players()) {
            if (!data.isGreenBuilt() && horizDistSq(player.blockPosition(), data.getGreenObeliskPos()) < 160 * 160) {
                BlockPos built = buildFloatingObelisk(overworld, data.getGreenObeliskPos(), ModBlocks.GREEN_OBELISK_CORE.get());
                data.setGreenObeliskPos(built);
                data.setGreenBuilt(true);
            }
            if (!data.isBlueBuilt() && horizDistSq(player.blockPosition(), data.getBlueObeliskPos()) < 160 * 160) {
                BlockPos built = buildFloatingObelisk(overworld, data.getBlueObeliskPos(), ModBlocks.BLUE_OBELISK_CORE.get());
                data.setBlueObeliskPos(built);
                data.setBlueBuilt(true);
            }
            if (!data.isRedBuilt() && horizDistSq(player.blockPosition(), data.getRedObeliskPos()) < 160 * 160) {
                BlockPos built = buildFloatingObelisk(overworld, data.getRedObeliskPos(), ModBlocks.RED_OBELISK_CORE.get());
                data.setRedObeliskPos(built);
                data.setRedBuilt(true);
            }
        }

        // Periodic ARK Supply Drop every ~8 minutes
        if (overworld.getGameTime() % 9600L == 4800L && !overworld.players().isEmpty()) {
            ServerPlayer target = overworld.players().get(overworld.random.nextInt(overworld.players().size()));
            spawnSupplyDropNear(overworld, target);
        }
    }

    private static double horizDistSq(BlockPos a, BlockPos b) {
        double dx = a.getX() - b.getX();
        double dz = a.getZ() - b.getZ();
        return dx * dx + dz * dz;
    }

    public static BlockPos findSpawnZoneLocation(ServerLevel overworld, int zoneIndex) {
        ensureInitialized(overworld);
        BlockPos origin = overworld.getSharedSpawnPos();

        BlockPos searchAnchor = switch (zoneIndex) {
            case 0 -> origin.offset(-80, 0, 140);    // South Zone 1: Dawn Beach
            case 1 -> origin.offset(180, 0, 220);    // South Zone 2: Lagoon Bay
            case 2 -> origin.offset(-340, 0, 40);    // West Zone: Tropical Jungle
            case 3 -> origin.offset(340, 0, -80);    // East Zone: Redwoods / Taiga
            case 4 -> origin.offset(0, 0, -460);     // North Zone: Snow Peaks & Volcano
            default -> origin;
        };

        Set<ResourceKey<Biome>> desiredBiomes = switch (zoneIndex) {
            case 0, 1 -> Set.of(Biomes.BEACH, Biomes.WARM_OCEAN, Biomes.PLAINS, Biomes.RIVER);
            case 2 -> Set.of(Biomes.JUNGLE, Biomes.SPARSE_JUNGLE, Biomes.BAMBOO_JUNGLE, Biomes.FOREST);
            case 3 -> Set.of(Biomes.OLD_GROWTH_PINE_TAIGA, Biomes.OLD_GROWTH_SPRUCE_TAIGA, Biomes.TAIGA, Biomes.DARK_FOREST);
            case 4 -> Set.of(Biomes.JAGGED_PEAKS, Biomes.STONY_PEAKS, Biomes.SNOWY_SLOPES, Biomes.SNOWY_PLAINS);
            default -> Set.of(Biomes.BEACH);
        };

        Pair<BlockPos, Holder<Biome>> found = overworld.findClosestBiome3d(
                holder -> holder.unwrapKey().map(desiredBiomes::contains).orElse(false),
                searchAnchor.atY(72),
                900,
                48,
                64
        );

        BlockPos targetXZ = found != null ? found.getFirst() : searchAnchor;
        BlockPos safePos = findSafeDrySurface(overworld, targetXZ);
        decorateArkArrivalSpot(overworld, safePos, zoneIndex);
        return safePos;
    }

    private static BlockPos findSafeDrySurface(ServerLevel level, BlockPos center) {
        for (int radius = 0; radius <= 48; radius += 6) {
            for (int dx = -radius; dx <= radius; dx += 6) {
                for (int dz = -radius; dz <= radius; dz += 6) {
                    int x = center.getX() + dx;
                    int z = center.getZ() + dz;
                    level.getChunk(x >> 4, z >> 4);
                    int y = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);
                    if (y <= level.getMinBuildHeight() + 4) continue;
                    BlockPos ground = new BlockPos(x, y - 1, z);
                    BlockState groundState = level.getBlockState(ground);
                    if (groundState.getFluidState().isEmpty() && !groundState.is(Blocks.LAVA) && !groundState.is(Blocks.CACTUS)) {
                        return new BlockPos(x, y, z);
                    }
                }
            }
        }
        int fallbackY = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, center.getX(), center.getZ());
        BlockPos platform = new BlockPos(center.getX(), Math.max(64, fallbackY), center.getZ());
        for (int dx = -2; dx <= 2; dx++) {
            for (int dz = -2; dz <= 2; dz++) {
                level.setBlock(platform.offset(dx, -1, dz), Blocks.SAND.defaultBlockState(), 2);
            }
        }
        return platform;
    }

    private static void decorateArkArrivalSpot(ServerLevel level, BlockPos spawnPos, int zoneIndex) {
        RandomSource rng = level.random;
        for (int i = 0; i < 6; i++) {
            int dx = rng.nextInt(13) - 6;
            int dz = rng.nextInt(13) - 6;
            if (Math.abs(dx) < 2 && Math.abs(dz) < 2) continue;
            int x = spawnPos.getX() + dx;
            int z = spawnPos.getZ() + dz;
            int y = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);
            BlockPos place = new BlockPos(x, y, z);
            BlockState below = level.getBlockState(place.below());
            if (level.getBlockState(place).isAir() && below.isSolidRender(level, place.below())) {
                if (i < 4 && (below.is(Blocks.GRASS_BLOCK) || below.is(Blocks.DIRT) || below.is(Blocks.PODZOL))) {
                    level.setBlock(place, ModBlocks.ARK_BERRY_BUSH.get().defaultBlockState()
                            .setValue(ArkBerryBushBlock.AGE, 3), 2);
                } else {
                    Block node = zoneIndex == 4 ? ModBlocks.RICH_METAL_NODE.get() : ModBlocks.RIVER_FLINT_ROCK.get();
                    level.setBlock(place, node.defaultBlockState(), 2);
                }
            }
        }
    }

    public static BlockPos buildFloatingObelisk(ServerLevel level, BlockPos anchorXZ, Block coreBlock) {
        int x = anchorXZ.getX();
        int z = anchorXZ.getZ();
        level.getChunk(x >> 4, z >> 4);
        int groundY = Math.max(64, level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z));
        BlockPos baseCenter = new BlockPos(x, groundY, z);

        // 1) Tribute Platform & Terminal on the ground
        for (int dx = -6; dx <= 6; dx++) {
            for (int dz = -6; dz <= 6; dz++) {
                double dist = Math.sqrt(dx * dx + dz * dz);
                if (dist <= 6.2D) {
                    BlockState floor = dist > 5.0D
                            ? Blocks.POLISHED_DEEPSLATE.defaultBlockState()
                            : (Math.abs(dx) == Math.abs(dz) ? coreBlock.defaultBlockState() : Blocks.DEEPSLATE_TILES.defaultBlockState());
                    level.setBlock(baseCenter.offset(dx, -1, dz), floor, 2);
                    for (int clearY = 0; clearY <= 4; clearY++) {
                        level.setBlock(baseCenter.offset(dx, clearY, dz), Blocks.AIR.defaultBlockState(), 2);
                    }
                }
            }
        }
        level.setBlock(baseCenter, ModBlocks.OBELISK_TERMINAL.get().defaultBlockState(), 2);

        // 4 corner alien pylons around the terminal
        int[][] corners = {{-5, -5}, {-5, 5}, {5, -5}, {5, 5}};
        for (int[] c : corners) {
            for (int py = 0; py < 5; py++) {
                BlockState b = (py == 4) ? coreBlock.defaultBlockState() : Blocks.POLISHED_BASALT.defaultBlockState();
                level.setBlock(baseCenter.offset(c[0], py, c[1]), b, 2);
            }
        }

        // 2) Colossal Floating ARK Obelisk Spire hovering in the sky!
        int skyCenterY = Math.min(level.getMaxBuildHeight() - 28, groundY + 42);
        for (int dy = -16; dy <= 22; dy++) {
            int radius;
            if (dy < 0) {
                radius = Math.max(0, (16 + dy) / 3); // Tapered lower floating crystal tip
            } else {
                radius = Math.max(0, (22 - dy) / 4); // Tall upper alien spire
            }

            for (int dx = -radius; dx <= radius; dx++) {
                for (int dz = -radius; dz <= radius; dz++) {
                    if (Math.abs(dx) + Math.abs(dz) <= radius + 1) {
                        boolean isEdge = Math.abs(dx) + Math.abs(dz) == radius + 1 || dy % 6 == 0;
                        BlockState state = isEdge ? coreBlock.defaultBlockState() : Blocks.DEEPSLATE_BRICKS.defaultBlockState();
                        level.setBlock(new BlockPos(x + dx, skyCenterY + dy, z + dz), state, 2);
                    }
                }
            }
        }

        // Floating energy ring around the Obelisk core
        for (int angleDeg = 0; angleDeg < 360; angleDeg += 15) {
            double rad = Math.toRadians(angleDeg);
            int rx = (int) Math.round(Math.cos(rad) * 9.0D);
            int rz = (int) Math.round(Math.sin(rad) * 9.0D);
            BlockState ringState = (angleDeg % 45 == 0) ? coreBlock.defaultBlockState() : Blocks.IRON_BLOCK.defaultBlockState();
            level.setBlock(new BlockPos(x + rx, skyCenterY, z + rz), ringState, 2);
        }

        return baseCenter;
    }

    private static void spawnSupplyDropNear(ServerLevel level, ServerPlayer player) {
        RandomSource rng = level.random;
        double angle = rng.nextDouble() * Math.PI * 2.0D;
        double dist = 42.0D + rng.nextDouble() * 36.0D;
        int x = MthClampCoord(player.getBlockX() + (int) (Math.cos(angle) * dist));
        int z = MthClampCoord(player.getBlockZ() + (int) (Math.sin(angle) * dist));
        level.getChunk(x >> 4, z >> 4);
        int y = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);
        if (y > level.getMinBuildHeight() + 4) {
            BlockPos pos = new BlockPos(x, y, z);
            if (level.getBlockState(pos.below()).getFluidState().isEmpty()) {
                level.setBlock(pos, ModBlocks.SUPPLY_CRATE.get().defaultBlockState(), 3);
                player.displayClientMessage(Component.translatable("message.arkcraft.supply_landed", x, z)
                        .withStyle(ChatFormatting.AQUA), false);
            }
        }
    }

    private static int MthClampCoord(int v) {
        return Math.max(-29999000, Math.min(29999000, v));
    }
}
