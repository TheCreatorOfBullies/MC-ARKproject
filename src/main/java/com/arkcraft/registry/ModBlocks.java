package com.arkcraft.registry;

import com.arkcraft.ArkCraftMod;
import com.arkcraft.block.ArkBerryBushBlock;
import com.arkcraft.block.ArkStationBlock;
import com.arkcraft.block.SupplyCrateBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModBlocks {
    public static final DeferredRegister<Block> BLOCKS =
            DeferredRegister.create(ForgeRegistries.BLOCKS, ArkCraftMod.MODID);

    // Natural ARK worldgen resource nodes
    public static final RegistryObject<Block> RICH_METAL_NODE = BLOCKS.register("rich_metal_node",
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.GOLD)
                    .strength(3.2F, 6.0F)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.STONE)));

    public static final RegistryObject<Block> ARK_CRYSTAL_CLUSTER = BLOCKS.register("ark_crystal_cluster",
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.DIAMOND)
                    .strength(2.4F, 4.0F)
                    .lightLevel(s -> 9)
                    .noOcclusion()
                    .sound(SoundType.AMETHYST)));

    public static final RegistryObject<Block> ARK_OBSIDIAN_DEPOSIT = BLOCKS.register("ark_obsidian_deposit",
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_BLACK)
                    .strength(5.5F, 1200.0F)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.DEEPSLATE)));

    public static final RegistryObject<Block> RIVER_FLINT_ROCK = BLOCKS.register("river_flint_rock",
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.STONE)
                    .strength(1.5F, 3.0F)
                    .sound(SoundType.CALCITE)));

    public static final RegistryObject<Block> ARK_BERRY_BUSH = BLOCKS.register("ark_berry_bush",
            () -> new ArkBerryBushBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.PLANT)
                    .randomTicks()
                    .noCollission()
                    .instabreak()
                    .sound(SoundType.SWEET_BERRY_BUSH)
                    .pushReaction(PushReaction.DESTROY)));

    // ARK Crafting Stations
    public static final RegistryObject<Block> MORTAR_AND_PESTLE = BLOCKS.register("mortar_and_pestle",
            () -> new ArkStationBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.STONE)
                    .strength(2.0F)
                    .noOcclusion()
                    .sound(SoundType.STONE), ArkStationBlock.StationType.MORTAR));

    public static final RegistryObject<Block> SMITHY_TABLE = BLOCKS.register("smithy_table",
            () -> new ArkStationBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.METAL)
                    .strength(3.5F)
                    .noOcclusion()
                    .sound(SoundType.ANVIL), ArkStationBlock.StationType.SMITHY));

    // ARK Obelisk Blocks & Supply Drops
    public static final RegistryObject<Block> GREEN_OBELISK_CORE = BLOCKS.register("green_obelisk_core",
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.EMERALD)
                    .strength(-1.0F, 3600000.0F)
                    .lightLevel(s -> 15)
                    .sound(SoundType.AMETHYST_CLUSTER)));

    public static final RegistryObject<Block> BLUE_OBELISK_CORE = BLOCKS.register("blue_obelisk_core",
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.LAPIS)
                    .strength(-1.0F, 3600000.0F)
                    .lightLevel(s -> 15)
                    .sound(SoundType.AMETHYST_CLUSTER)));

    public static final RegistryObject<Block> RED_OBELISK_CORE = BLOCKS.register("red_obelisk_core",
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.FIRE)
                    .strength(-1.0F, 3600000.0F)
                    .lightLevel(s -> 15)
                    .sound(SoundType.AMETHYST_CLUSTER)));

    public static final RegistryObject<Block> OBELISK_TERMINAL = BLOCKS.register("obelisk_terminal",
            () -> new ArkStationBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.DIAMOND)
                    .strength(-1.0F, 3600000.0F)
                    .lightLevel(s -> 14)
                    .noOcclusion()
                    .sound(SoundType.NETHERITE_BLOCK), ArkStationBlock.StationType.OBELISK_TERMINAL));

    public static final RegistryObject<Block> SUPPLY_CRATE = BLOCKS.register("supply_crate",
            () -> new SupplyCrateBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.DIAMOND)
                    .strength(2.5F, 50.0F)
                    .lightLevel(s -> 15)
                    .noOcclusion()
                    .sound(SoundType.BEACON), 3));
}
