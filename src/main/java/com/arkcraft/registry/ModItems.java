package com.arkcraft.registry;

import com.arkcraft.ArkCraftMod;
import com.arkcraft.item.ArkConsumableItem;
import com.arkcraft.item.ArkHarvestToolItem;
import com.arkcraft.item.ArkSpyglassItem;
import com.arkcraft.item.BolaItem;
import com.arkcraft.item.DinoSaddleItem;
import com.arkcraft.item.LongneckRifleItem;
import com.arkcraft.item.MetalPikeItem;
import com.arkcraft.item.SlingshotItem;
import com.arkcraft.item.SpecimenImplantItem;
import com.arkcraft.item.TranqArrowItem;
import com.arkcraft.item.TranqBowItem;
import com.arkcraft.item.TranqDartItem;
import com.arkcraft.item.WaterskinItem;
import com.arkcraft.item.WoodenClubItem;
import com.arkcraft.item.WoodenSpearItem;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Tiers;
import net.minecraftforge.common.ForgeSpawnEggItem;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModItems {
    public static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(ForgeRegistries.ITEMS, ArkCraftMod.MODID);

    // BlockItems
    public static final RegistryObject<Item> RICH_METAL_NODE = ITEMS.register("rich_metal_node",
            () -> new BlockItem(ModBlocks.RICH_METAL_NODE.get(), new Item.Properties()));
    public static final RegistryObject<Item> ARK_CRYSTAL_CLUSTER = ITEMS.register("ark_crystal_cluster",
            () -> new BlockItem(ModBlocks.ARK_CRYSTAL_CLUSTER.get(), new Item.Properties()));
    public static final RegistryObject<Item> ARK_OBSIDIAN_DEPOSIT = ITEMS.register("ark_obsidian_deposit",
            () -> new BlockItem(ModBlocks.ARK_OBSIDIAN_DEPOSIT.get(), new Item.Properties()));
    public static final RegistryObject<Item> RIVER_FLINT_ROCK = ITEMS.register("river_flint_rock",
            () -> new BlockItem(ModBlocks.RIVER_FLINT_ROCK.get(), new Item.Properties()));
    public static final RegistryObject<Item> ARK_BERRY_BUSH = ITEMS.register("ark_berry_bush",
            () -> new BlockItem(ModBlocks.ARK_BERRY_BUSH.get(), new Item.Properties()));
    public static final RegistryObject<Item> MORTAR_AND_PESTLE = ITEMS.register("mortar_and_pestle",
            () -> new BlockItem(ModBlocks.MORTAR_AND_PESTLE.get(), new Item.Properties()));
    public static final RegistryObject<Item> SMITHY_TABLE = ITEMS.register("smithy_table",
            () -> new BlockItem(ModBlocks.SMITHY_TABLE.get(), new Item.Properties()));
    public static final RegistryObject<Item> GREEN_OBELISK_CORE = ITEMS.register("green_obelisk_core",
            () -> new BlockItem(ModBlocks.GREEN_OBELISK_CORE.get(), new Item.Properties()));
    public static final RegistryObject<Item> BLUE_OBELISK_CORE = ITEMS.register("blue_obelisk_core",
            () -> new BlockItem(ModBlocks.BLUE_OBELISK_CORE.get(), new Item.Properties()));
    public static final RegistryObject<Item> RED_OBELISK_CORE = ITEMS.register("red_obelisk_core",
            () -> new BlockItem(ModBlocks.RED_OBELISK_CORE.get(), new Item.Properties()));
    public static final RegistryObject<Item> OBELISK_TERMINAL = ITEMS.register("obelisk_terminal",
            () -> new BlockItem(ModBlocks.OBELISK_TERMINAL.get(), new Item.Properties()));
    public static final RegistryObject<Item> SUPPLY_CRATE = ITEMS.register("supply_crate",
            () -> new BlockItem(ModBlocks.SUPPLY_CRATE.get(), new Item.Properties()));

    // Survivor Implant
    public static final RegistryObject<Item> SPECIMEN_IMPLANT = ITEMS.register("specimen_implant",
            () -> new SpecimenImplantItem(new Item.Properties().stacksTo(1)));

    // Core ARK Resources
    public static final RegistryObject<Item> THATCH = ITEMS.register("thatch", () -> new Item(new Item.Properties()));
    public static final RegistryObject<Item> FIBER = ITEMS.register("fiber", () -> new Item(new Item.Properties()));
    public static final RegistryObject<Item> FLINT = ITEMS.register("flint", () -> new Item(new Item.Properties()));
    public static final RegistryObject<Item> HIDE = ITEMS.register("hide", () -> new Item(new Item.Properties()));
    public static final RegistryObject<Item> CHITIN = ITEMS.register("chitin", () -> new Item(new Item.Properties()));
    public static final RegistryObject<Item> RAW_METAL = ITEMS.register("raw_metal", () -> new Item(new Item.Properties()));
    public static final RegistryObject<Item> METAL_INGOT = ITEMS.register("metal_ingot", () -> new Item(new Item.Properties()));
    public static final RegistryObject<Item> CRYSTAL = ITEMS.register("crystal", () -> new Item(new Item.Properties()));
    public static final RegistryObject<Item> ORGANIC_POLYMER = ITEMS.register("organic_polymer", () -> new Item(new Item.Properties()));

    // Berries, Narcotics & Meats
    public static final RegistryObject<Item> NARCOBERRY = ITEMS.register("narcoberry",
            () -> new ArkConsumableItem(new Item.Properties().food(new FoodProperties.Builder()
                    .alwaysEat().fast().nutrition(1).saturationMod(0.1F).build()),
                    8.5f, 0.0f, 1.0f, 0.0f, "tooltip.arkcraft.narcoberry"));

    public static final RegistryObject<Item> MEJOBERRY = ITEMS.register("mejoberry",
            () -> new ArkConsumableItem(new Item.Properties().food(new FoodProperties.Builder()
                    .alwaysEat().fast().nutrition(2).saturationMod(0.3F).build()),
                    0.0f, 0.0f, 4.0f, 0.0f, "tooltip.arkcraft.mejoberry"));

    public static final RegistryObject<Item> TINTOBERRY = ITEMS.register("tintoberry",
            () -> new ArkConsumableItem(new Item.Properties().food(new FoodProperties.Builder()
                    .alwaysEat().fast().nutrition(1).saturationMod(0.2F).build()),
                    0.0f, 0.0f, 6.0f, 1.0f, "tooltip.arkcraft.tintoberry"));

    public static final RegistryObject<Item> STIMBERRY = ITEMS.register("stimberry",
            () -> new ArkConsumableItem(new Item.Properties().food(new FoodProperties.Builder()
                    .alwaysEat().fast().nutrition(1).saturationMod(0.1F).build()),
                    -10.0f, 16.0f, -8.0f, 0.0f, "tooltip.arkcraft.stimberry"));

    public static final RegistryObject<Item> NARCOTIC = ITEMS.register("narcotic",
            () -> new ArkConsumableItem(new Item.Properties().food(new FoodProperties.Builder()
                    .alwaysEat().nutrition(0).saturationMod(0.0F).build()),
                    42.0f, 0.0f, 0.0f, 0.0f, "tooltip.arkcraft.narcotic"));

    public static final RegistryObject<Item> STIMULANT = ITEMS.register("stimulant",
            () -> new ArkConsumableItem(new Item.Properties().food(new FoodProperties.Builder()
                    .alwaysEat().nutrition(0).saturationMod(0.0F).build()),
                    -42.0f, 45.0f, -14.0f, 0.0f, "tooltip.arkcraft.stimulant"));

    public static final RegistryObject<Item> RAW_DINO_MEAT = ITEMS.register("raw_dino_meat",
            () -> new ArkConsumableItem(new Item.Properties().food(new FoodProperties.Builder()
                    .meat().nutrition(3).saturationMod(0.3F).build()),
                    0.0f, 0.0f, 0.0f, 0.0f, "tooltip.arkcraft.raw_dino_meat"));

    public static final RegistryObject<Item> COOKED_DINO_MEAT = ITEMS.register("cooked_dino_meat",
            () -> new ArkConsumableItem(new Item.Properties().food(new FoodProperties.Builder()
                    .meat().nutrition(8).saturationMod(0.8F).build()),
                    0.0f, 8.0f, 0.0f, 2.0f, "tooltip.arkcraft.cooked_dino_meat"));

    public static final RegistryObject<Item> RAW_PRIME_MEAT = ITEMS.register("raw_prime_meat",
            () -> new ArkConsumableItem(new Item.Properties().stacksTo(16).food(new FoodProperties.Builder()
                    .meat().nutrition(4).saturationMod(0.4F).build()),
                    0.0f, 0.0f, 0.0f, 0.0f, "tooltip.arkcraft.raw_prime_meat"));

    public static final RegistryObject<Item> COOKED_PRIME_MEAT = ITEMS.register("cooked_prime_meat",
            () -> new ArkConsumableItem(new Item.Properties().stacksTo(32).food(new FoodProperties.Builder()
                    .meat().nutrition(10).saturationMod(1.1F).build()),
                    0.0f, 20.0f, 0.0f, 4.0f, "tooltip.arkcraft.cooked_prime_meat"));

    public static final RegistryObject<Item> WATERSKIN = ITEMS.register("waterskin",
            () -> new WaterskinItem(new Item.Properties().stacksTo(1)));

    // ARK Harvesting Tools
    public static final RegistryObject<Item> ARK_STONE_PICK = ITEMS.register("ark_stone_pick",
            () -> new ArkHarvestToolItem(1.0F, -2.6F, Tiers.STONE, ArkHarvestToolItem.ToolRole.PICK, 1,
                    new Item.Properties().durability(160)));

    public static final RegistryObject<Item> ARK_STONE_HATCHET = ITEMS.register("ark_stone_hatchet",
            () -> new ArkHarvestToolItem(2.5F, -2.9F, Tiers.STONE, ArkHarvestToolItem.ToolRole.HATCHET, 1,
                    new Item.Properties().durability(160)));

    public static final RegistryObject<Item> ARK_METAL_PICK = ITEMS.register("ark_metal_pick",
            () -> new ArkHarvestToolItem(2.0F, -2.5F, Tiers.IRON, ArkHarvestToolItem.ToolRole.PICK, 2,
                    new Item.Properties().durability(450)));

    public static final RegistryObject<Item> ARK_METAL_HATCHET = ITEMS.register("ark_metal_hatchet",
            () -> new ArkHarvestToolItem(4.0F, -2.8F, Tiers.IRON, ArkHarvestToolItem.ToolRole.HATCHET, 2,
                    new Item.Properties().durability(450)));

    // ARK Weapons & Taming Gear
    public static final RegistryObject<Item> WOODEN_CLUB = ITEMS.register("wooden_club",
            () -> new WoodenClubItem(Tiers.WOOD, 0, -2.4F, 24.0F, new Item.Properties().durability(120)));

    public static final RegistryObject<Item> SLINGSHOT = ITEMS.register("slingshot",
            () -> new SlingshotItem(new Item.Properties().durability(180)));

    public static final RegistryObject<Item> WOODEN_SPEAR = ITEMS.register("wooden_spear",
            () -> new WoodenSpearItem(Tiers.STONE, 3, -2.5F, new Item.Properties().stacksTo(8)));

    public static final RegistryObject<Item> METAL_PIKE = ITEMS.register("metal_pike",
            () -> new MetalPikeItem(Tiers.IRON, 5, -2.4F, new Item.Properties().durability(520)));

    public static final RegistryObject<Item> BOLA = ITEMS.register("bola",
            () -> new BolaItem(new Item.Properties().stacksTo(16)));

    public static final RegistryObject<Item> TRANQ_BOW = ITEMS.register("tranq_bow",
            () -> new TranqBowItem(new Item.Properties().durability(384)));

    public static final RegistryObject<Item> TRANQ_ARROW = ITEMS.register("tranq_arrow",
            () -> new TranqArrowItem(new Item.Properties()));

    public static final RegistryObject<Item> LONGNECK_RIFLE = ITEMS.register("longneck_rifle",
            () -> new LongneckRifleItem(new Item.Properties().durability(320)));

    public static final RegistryObject<Item> TRANQ_DART = ITEMS.register("tranq_dart",
            () -> new TranqDartItem(new Item.Properties()));

    public static final RegistryObject<Item> ARK_SPYGLASS = ITEMS.register("ark_spyglass",
            () -> new ArkSpyglassItem(new Item.Properties().stacksTo(1)));

    // ARK Dinosaur Saddles
    public static final RegistryObject<Item> RAPTOR_SADDLE = ITEMS.register("raptor_saddle",
            () -> new DinoSaddleItem(new Item.Properties().stacksTo(1), "raptor", 25.0F));

    public static final RegistryObject<Item> TRIKE_SADDLE = ITEMS.register("trike_saddle",
            () -> new DinoSaddleItem(new Item.Properties().stacksTo(1), "triceratops", 25.0F));

    public static final RegistryObject<Item> PTERANODON_SADDLE = ITEMS.register("pteranodon_saddle",
            () -> new DinoSaddleItem(new Item.Properties().stacksTo(1), "pteranodon", 25.0F));

    public static final RegistryObject<Item> REX_SADDLE = ITEMS.register("rex_saddle",
            () -> new DinoSaddleItem(new Item.Properties().stacksTo(1), "trex", 35.0F));

    // Dinosaur Spawn Eggs
    public static final RegistryObject<Item> DODO_SPAWN_EGG = ITEMS.register("dodo_spawn_egg",
            () -> new ForgeSpawnEggItem(ModEntities.DODO, 0xB89F7A, 0x527B68, new Item.Properties()));

    public static final RegistryObject<Item> RAPTOR_SPAWN_EGG = ITEMS.register("raptor_spawn_egg",
            () -> new ForgeSpawnEggItem(ModEntities.RAPTOR, 0x45633E, 0xC85A28, new Item.Properties()));

    public static final RegistryObject<Item> TRICERATOPS_SPAWN_EGG = ITEMS.register("triceratops_spawn_egg",
            () -> new ForgeSpawnEggItem(ModEntities.TRICERATOPS, 0x6E6452, 0xBFA26B, new Item.Properties()));

    public static final RegistryObject<Item> PTERANODON_SPAWN_EGG = ITEMS.register("pteranodon_spawn_egg",
            () -> new ForgeSpawnEggItem(ModEntities.PTERANODON, 0x7A5C49, 0xD96B43, new Item.Properties()));

    public static final RegistryObject<Item> TREX_SPAWN_EGG = ITEMS.register("trex_spawn_egg",
            () -> new ForgeSpawnEggItem(ModEntities.TREX, 0x3D3934, 0x8F2D22, new Item.Properties()));
}
