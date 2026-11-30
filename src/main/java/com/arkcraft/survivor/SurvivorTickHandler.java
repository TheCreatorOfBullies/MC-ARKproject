package com.arkcraft.survivor;

import com.arkcraft.ArkCraftMod;
import com.arkcraft.block.ArkBerryBushBlock;
import com.arkcraft.item.ArkHarvestToolItem;
import com.arkcraft.network.C2SSpawnSelectionPacket;
import com.arkcraft.network.ModNetwork;
import com.arkcraft.network.S2COpenSpawnScreenPacket;
import com.arkcraft.network.S2CSyncSurvivorPacket;
import com.arkcraft.registry.ModBlocks;
import com.arkcraft.registry.ModItems;
import com.arkcraft.world.ArkIslandDirector;
import com.arkcraft.world.ArkIslandSavedData;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.event.level.BlockEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = ArkCraftMod.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public class SurvivorTickHandler {

    @SubscribeEvent
    public static void onPlayerLoggedIn(PlayerEvent.PlayerLoggedInEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        ServerLevel overworld = player.server.overworld();
        ArkIslandDirector.ensureInitialized(overworld);
        ArkIslandSavedData island = ArkIslandSavedData.get(overworld);

        SurvivorCapability.get(player).ifPresent(data -> {
            data.applyAttributes(player);
            C2SSpawnSelectionPacket.ensureSpecimenImplant(player);
            ModNetwork.syncSurvivor(player, data);

            if (!data.isCharacterCreated()) {
                ModNetwork.sendToPlayer(player, new S2COpenSpawnScreenPacket(
                        false,
                        island.getGreenObeliskPos(),
                        island.getBlueObeliskPos(),
                        island.getRedObeliskPos()
                ));
            }
        });
    }

    @SubscribeEvent
    public static void onPlayerClone(PlayerEvent.Clone event) {
        Player original = event.getOriginal();
        Player current = event.getEntity();
        original.reviveCaps();
        try {
            SurvivorCapability.get(original).ifPresent(oldData ->
                    SurvivorCapability.get(current).ifPresent(newData -> newData.copyForRespawn(oldData)));
        } finally {
            original.invalidateCaps();
        }
    }

    @SubscribeEvent
    public static void onPlayerRespawn(PlayerEvent.PlayerRespawnEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        ServerLevel overworld = player.server.overworld();
        ArkIslandDirector.ensureInitialized(overworld);
        ArkIslandSavedData island = ArkIslandSavedData.get(overworld);

        SurvivorCapability.get(player).ifPresent(data -> {
            data.applyAttributes(player);
            player.setHealth(player.getMaxHealth());
            C2SSpawnSelectionPacket.ensureSpecimenImplant(player);
            ModNetwork.syncSurvivor(player, data);

            if (player.getRespawnPosition() == null) {
                ModNetwork.sendToPlayer(player, new S2COpenSpawnScreenPacket(
                        true,
                        island.getGreenObeliskPos(),
                        island.getBlueObeliskPos(),
                        island.getRedObeliskPos()
                ));
            }
        });
    }

    @SubscribeEvent
    public static void onStartTracking(PlayerEvent.StartTracking event) {
        if (event.getTarget() instanceof ServerPlayer target && event.getEntity() instanceof ServerPlayer viewer) {
            SurvivorCapability.get(target).ifPresent(data ->
                    ModNetwork.sendToPlayer(viewer, new S2CSyncSurvivorPacket(target.getId(), data.saveNBT())));
        }
    }

    @SubscribeEvent
    public static void onLevelTick(TickEvent.LevelTickEvent event) {
        if (event.phase == TickEvent.Phase.END && event.level instanceof ServerLevel serverLevel
                && serverLevel.dimension() == Level.OVERWORLD && serverLevel.getGameTime() % 20L == 0L) {
            ArkIslandDirector.tickWorldEvents(serverLevel);
        }
    }

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        Player player = event.player;

        if (player.level().isClientSide) {
            return;
        }

        if (!(player instanceof ServerPlayer serverPlayer)) return;
        SurvivorCapability.get(serverPlayer).ifPresent(data -> {
            if ((data.isProne() || data.isUnconscious()) && !serverPlayer.isPassenger()) {
                serverPlayer.setPose(Pose.SWIMMING);
            }

            if (data.isUnconscious()) {
                serverPlayer.setSprinting(false);
                if (serverPlayer.tickCount % 20 == 0) {
                    serverPlayer.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 30, 5, false, false));
                    serverPlayer.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 35, 0, false, false));
                }
            }

            // Oxygen stat extends underwater air capacity
            if (serverPlayer.isEyeInFluid(FluidTags.WATER) && data.getStatLevel(SurvivorData.STAT_OXYGEN) > 0) {
                if (serverPlayer.tickCount % (2 + data.getStatLevel(SurvivorData.STAT_OXYGEN)) != 0) {
                    serverPlayer.setAirSupply(Math.min(serverPlayer.getMaxAirSupply(), serverPlayer.getAirSupply() + 1));
                }
            }

            if (serverPlayer.tickCount % 10 != 0) return;

            // 1) Recalculate Inventory Weight & Encumbrance
            float weight = WeightSystem.calculatePlayerWeight(serverPlayer);
            data.setCurrentWeight(weight);
            data.applyAttributes(serverPlayer);
            if (data.isOverEncumbered()) {
                serverPlayer.setSprinting(false);
            }

            // 2) Stamina Drain & Recovery
            if (!serverPlayer.getAbilities().instabuild && !serverPlayer.isSpectator()) {
                if (serverPlayer.isSprinting() && !serverPlayer.isPassenger()) {
                    data.setStamina(data.getStamina() - 2.2f);
                    if (data.getStamina() <= 0.5f) {
                        serverPlayer.setSprinting(false);
                    }
                } else {
                    data.setStamina(data.getStamina() + (data.isProne() ? 4.2f : 2.8f));
                }

                // 3) Biome Ambient Temperature (°C)
                Biome biome = serverPlayer.level().getBiome(serverPlayer.blockPosition()).value();
                float baseTemp = biome.getBaseTemperature(); // ~0.0 snowy, 0.8 plains, 0.95 jungle, 2.0 desert
                float celsius = 4.0f + baseTemp * 22.0f;
                if (serverPlayer.level().isNight()) celsius -= 6.0f;
                if (serverPlayer.isInWaterOrRain()) celsius -= 4.0f;
                data.setAmbientTemp(Math.round(celsius * 10.0f) / 10.0f);

                // 4) Water / Thirst
                if (serverPlayer.isInWater()) {
                    data.setWater(data.getMaxWater());
                } else {
                    float waterDrain = 0.14f;
                    if (celsius > 32.0f) waterDrain += 0.22f;
                    if (serverPlayer.isSprinting()) waterDrain += 0.16f;
                    data.setWater(data.getWater() - waterDrain);
                    if (data.getWater() <= 0.0f && serverPlayer.tickCount % 60 == 0) {
                        serverPlayer.hurt(serverPlayer.damageSources().dryOut(), 1.0F);
                    }
                }

                // 5) Torpor Recovery
                if (data.getTorpor() > 0.0f) {
                    data.setTorpor(data.getTorpor() - 0.85f);
                }
            }

            // Sync every second (20 ticks)
            if (serverPlayer.tickCount % 20 == 0) {
                ModNetwork.syncSurvivor(serverPlayer, data);
            }
        });
    }

    @SubscribeEvent
    public static void onRightClickWaterDrink(PlayerInteractEvent.RightClickBlock event) {
        Player player = event.getEntity();
        if (!player.getMainHandItem().isEmpty()) return;
        Level level = event.getLevel();
        BlockPos pos = event.getPos().relative(event.getFace() != null ? event.getFace() : net.minecraft.core.Direction.UP);
        if (level.getFluidState(pos).is(FluidTags.WATER) || level.getFluidState(event.getPos()).is(FluidTags.WATER)) {
            if (!level.isClientSide && player instanceof ServerPlayer sp) {
                SurvivorCapability.get(sp).ifPresent(data -> {
                    if (data.getWater() < data.getMaxWater()) {
                        data.setWater(data.getMaxWater());
                        level.playSound(null, player.blockPosition(), SoundEvents.GENERIC_DRINK, SoundSource.PLAYERS, 0.8F, 1.05F);
                        ModNetwork.syncSurvivor(sp, data);
                    }
                });
            }
        }
    }

    @SubscribeEvent
    public static void onBlockBreakHarvest(BlockEvent.BreakEvent event) {
        if (!(event.getPlayer() instanceof ServerPlayer player) || player.getAbilities().instabuild) return;
        if (!(event.getLevel() instanceof ServerLevel level)) return;

        BlockState state = event.getState();
        BlockPos pos = event.getPos();
        ItemStack held = player.getMainHandItem();

        ArkHarvestToolItem arkTool = held.getItem() instanceof ArkHarvestToolItem t ? t : null;
        int tierMult = arkTool != null ? arkTool.getYieldTier() : 1;

        // 1) Trees -> Thatch + Wood (Punching trees barehanded in ARK!)
        if (state.is(BlockTags.LOGS)) {
            int thatchCount;
            if (arkTool != null && arkTool.getRole() == ArkHarvestToolItem.ToolRole.PICK) {
                thatchCount = (3 + level.random.nextInt(4)) * tierMult;
            } else if (arkTool != null && arkTool.getRole() == ArkHarvestToolItem.ToolRole.HATCHET) {
                thatchCount = 1 + level.random.nextInt(2);
                Block.popResource(level, pos, new ItemStack(state.getBlock(), tierMult));
            } else {
                thatchCount = 2 + level.random.nextInt(3);
                if (held.isEmpty() && level.random.nextFloat() < 0.35F) {
                    player.hurt(level.damageSources().generic(), 0.5F);
                }
            }
            Block.popResource(level, pos, new ItemStack(ModItems.THATCH.get(), thatchCount));
            awardActionXp(player, 2);
        }
        // 2) Rich Metal Node
        else if (state.is(ModBlocks.RICH_METAL_NODE.get())) {
            int metal = (arkTool != null && arkTool.getRole() == ArkHarvestToolItem.ToolRole.PICK)
                    ? (2 + level.random.nextInt(3)) * tierMult : 1 + level.random.nextInt(2);
            Block.popResource(level, pos, new ItemStack(ModItems.RAW_METAL.get(), metal));
            Block.popResource(level, pos, new ItemStack(Blocks.COBBLESTONE, 1 + level.random.nextInt(2)));
            awardActionXp(player, 6);
        }
        // 3) ARK Crystal Cluster
        else if (state.is(ModBlocks.ARK_CRYSTAL_CLUSTER.get())) {
            int crystal = (arkTool != null && arkTool.getRole() == ArkHarvestToolItem.ToolRole.PICK)
                    ? (2 + level.random.nextInt(3)) * tierMult : 1;
            Block.popResource(level, pos, new ItemStack(ModItems.CRYSTAL.get(), crystal));
            awardActionXp(player, 7);
        }
        // 4) ARK Obsidian Deposit
        else if (state.is(ModBlocks.ARK_OBSIDIAN_DEPOSIT.get())) {
            Block.popResource(level, pos, new ItemStack(Blocks.OBSIDIAN, 1 + tierMult));
            Block.popResource(level, pos, new ItemStack(ModItems.RAW_METAL.get(), 1));
            awardActionXp(player, 8);
        }
        // 5) River Flint Rock & Vanilla Stone -> Flint!
        else if (state.is(ModBlocks.RIVER_FLINT_ROCK.get()) || state.is(Blocks.STONE) || state.is(Blocks.COBBLESTONE) || state.is(Blocks.ANDESITE)) {
            boolean isRiverRock = state.is(ModBlocks.RIVER_FLINT_ROCK.get());
            if (isRiverRock || (arkTool != null && arkTool.getRole() == ArkHarvestToolItem.ToolRole.PICK) || level.random.nextFloat() < 0.35F) {
                int flint = (arkTool != null && arkTool.getRole() == ArkHarvestToolItem.ToolRole.PICK)
                        ? (1 + level.random.nextInt(3)) * tierMult : 1;
                Block.popResource(level, pos, new ItemStack(ModItems.FLINT.get(), flint));
                if (isRiverRock) {
                    Block.popResource(level, pos, new ItemStack(Blocks.COBBLESTONE, 1 + level.random.nextInt(2)));
                }
            }
            awardActionXp(player, 2);
        }
        // 6) Grass / Ferns / Bushes -> Fiber + ARK Berries!
        else if (state.is(Blocks.GRASS) || state.is(Blocks.TALL_GRASS) || state.is(Blocks.FERN) || state.is(Blocks.LARGE_FERN)) {
            Block.popResource(level, pos, new ItemStack(ModItems.FIBER.get(), 1 + level.random.nextInt(3)));
            if (level.random.nextFloat() < 0.55F) {
                Block.popResource(level, pos, ArkBerryBushBlock.pickRandomBerry(level.random, 1 + level.random.nextInt(2)));
            }
            awardActionXp(player, 1);
        }
    }

    @SubscribeEvent
    public static void onMobKilledByPlayer(LivingDeathEvent event) {
        if (event.getSource().getEntity() instanceof ServerPlayer player) {
            awardActionXp(player, 14);
        }
    }

    private static void awardActionXp(ServerPlayer player, int amount) {
        SurvivorCapability.get(player).ifPresent(data -> {
            if (data.addXp(amount)) {
                player.level().playSound(null, player.blockPosition(),
                        SoundEvents.PLAYER_LEVELUP, SoundSource.PLAYERS, 0.9F, 1.1F);
                player.displayClientMessage(Component.translatable("message.arkcraft.level_up", data.getLevel())
                        .withStyle(ChatFormatting.GOLD), false);
                ModNetwork.syncSurvivor(player, data);
            }
        });
    }

    @SubscribeEvent
    public static void onRegisterCommands(RegisterCommandsEvent event) {
        event.getDispatcher().register(
                net.minecraft.commands.Commands.literal("ark")
                        .then(net.minecraft.commands.Commands.literal("spawn")
                                .executes(ctx -> {
                                    ServerPlayer sp = ctx.getSource().getPlayerOrException();
                                    ArkIslandSavedData island = ArkIslandSavedData.get(sp.server.overworld());
                                    ModNetwork.sendToPlayer(sp, new S2COpenSpawnScreenPacket(
                                            true,
                                            island.getGreenObeliskPos(),
                                            island.getBlueObeliskPos(),
                                            island.getRedObeliskPos()
                                    ));
                                    return 1;
                                }))
                        .then(net.minecraft.commands.Commands.literal("obelisks")
                                .executes(ctx -> {
                                    ServerPlayer sp = ctx.getSource().getPlayerOrException();
                                    ArkIslandDirector.ensureInitialized(sp.server.overworld());
                                    ArkIslandSavedData island = ArkIslandSavedData.get(sp.server.overworld());
                                    sp.sendSystemMessage(Component.literal(
                                            "ARK Obelisks — Green: " + island.getGreenObeliskPos().toShortString()
                                                    + " | Blue: " + island.getBlueObeliskPos().toShortString()
                                                    + " | Red: " + island.getRedObeliskPos().toShortString())
                                            .withStyle(ChatFormatting.AQUA));
                                    return 1;
                                }))
                        .then(net.minecraft.commands.Commands.literal("xp")
                                .requires(src -> src.hasPermission(2))
                                .executes(ctx -> {
                                    ServerPlayer sp = ctx.getSource().getPlayerOrException();
                                    awardActionXp(sp, 500);
                                    return 1;
                                }))
        );
    }
}
