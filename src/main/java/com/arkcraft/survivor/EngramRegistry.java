package com.arkcraft.survivor;

import com.arkcraft.registry.ModItems;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Predicate;
import java.util.function.Supplier;

public final class EngramRegistry {
    public record IngredientSpec(String labelKey, int count, Predicate<ItemStack> matcher, Supplier<ItemStack> iconSample) {}

    public record EngramEntry(
            String id,
            int requiredLevel,
            int epCost,
            int stationTier, // 0 = Inventory/Hand, 1 = Mortar & Pestle, 2 = Smithy
            Supplier<ItemStack> output,
            List<IngredientSpec> ingredients
    ) {}

    private static final Map<String, EngramEntry> ENGRAMS = new LinkedHashMap<>();

    private static IngredientSpec exact(Supplier<Item> itemSup, int count, String key) {
        return new IngredientSpec(key, count, s -> s.is(itemSup.get()), () -> new ItemStack(itemSup.get()));
    }

    private static IngredientSpec stoneAny(int count) {
        return new IngredientSpec("ing.arkcraft.stone", count,
                s -> s.is(Items.COBBLESTONE) || s.is(Items.STONE) || s.is(Items.COBBLED_DEEPSLATE),
                () -> new ItemStack(Items.COBBLESTONE));
    }

    private static IngredientSpec woodAny(int count) {
        return new IngredientSpec("ing.arkcraft.wood", count,
                s -> s.is(ItemTags.LOGS) || s.is(ItemTags.PLANKS),
                () -> new ItemStack(Items.OAK_LOG));
    }

    private static IngredientSpec metalIngotAny(int count) {
        return new IngredientSpec("ing.arkcraft.metal_ingot", count,
                s -> s.is(ModItems.METAL_INGOT.get()) || s.is(Items.IRON_INGOT),
                () -> new ItemStack(ModItems.METAL_INGOT.get()));
    }

    private static IngredientSpec spoiledOrRotten(int count) {
        return new IngredientSpec("ing.arkcraft.spoiled_or_raw", count,
                s -> s.is(Items.ROTTEN_FLESH) || s.is(ModItems.RAW_DINO_MEAT.get()),
                () -> new ItemStack(ModItems.RAW_DINO_MEAT.get()));
    }

    private static void reg(String id, int lvl, int ep, int tier, Supplier<ItemStack> out, IngredientSpec... ings) {
        ENGRAMS.put(id, new EngramEntry(id, lvl, ep, tier, out, List.of(ings)));
    }

    static {
        // Tier 0: Field / Hand Survivor Engrams
        reg("ark_stone_pick", 1, 0, 0, () -> new ItemStack(ModItems.ARK_STONE_PICK.get()),
                stoneAny(1), woodAny(1), exact(ModItems.THATCH, 4, "item.arkcraft.thatch"));

        reg("wooden_club", 1, 0, 0, () -> new ItemStack(ModItems.WOODEN_CLUB.get()),
                woodAny(2), exact(ModItems.FIBER, 8, "item.arkcraft.fiber"));

        reg("ark_stone_hatchet", 2, 3, 0, () -> new ItemStack(ModItems.ARK_STONE_HATCHET.get()),
                exact(ModItems.FLINT, 1, "item.arkcraft.flint"), woodAny(1), exact(ModItems.THATCH, 4, "item.arkcraft.thatch"));

        reg("wooden_spear", 2, 3, 0, () -> new ItemStack(ModItems.WOODEN_SPEAR.get(), 2),
                exact(ModItems.FLINT, 2, "item.arkcraft.flint"), woodAny(2), exact(ModItems.FIBER, 8, "item.arkcraft.fiber"));

        reg("waterskin", 3, 4, 0, () -> new ItemStack(ModItems.WATERSKIN.get()),
                exact(ModItems.HIDE, 4, "item.arkcraft.hide"), exact(ModItems.FIBER, 12, "item.arkcraft.fiber"));

        reg("slingshot", 5, 6, 0, () -> new ItemStack(ModItems.SLINGSHOT.get()),
                exact(ModItems.HIDE, 2, "item.arkcraft.hide"), woodAny(2), exact(ModItems.FIBER, 15, "item.arkcraft.fiber"));

        reg("mortar_and_pestle", 6, 6, 0, () -> new ItemStack(ModItems.MORTAR_AND_PESTLE.get()),
                stoneAny(15), exact(ModItems.HIDE, 4, "item.arkcraft.hide"));

        reg("ark_spyglass", 7, 5, 0, () -> new ItemStack(ModItems.ARK_SPYGLASS.get()),
                exact(ModItems.CRYSTAL, 2, "item.arkcraft.crystal"), exact(ModItems.HIDE, 4, "item.arkcraft.hide"), woodAny(2));

        reg("bola", 9, 8, 0, () -> new ItemStack(ModItems.BOLA.get(), 2),
                stoneAny(3), exact(ModItems.HIDE, 3, "item.arkcraft.hide"), exact(ModItems.FIBER, 15, "item.arkcraft.fiber"));

        reg("tranq_bow", 10, 11, 0, () -> new ItemStack(ModItems.TRANQ_BOW.get()),
                woodAny(4), exact(ModItems.FIBER, 30, "item.arkcraft.fiber"), exact(ModItems.HIDE, 4, "item.arkcraft.hide"));

        // Tier 1: Mortar & Pestle / Narcotics
        reg("narcotic", 6, 6, 1, () -> new ItemStack(ModItems.NARCOTIC.get(), 2),
                exact(ModItems.NARCOBERRY, 5, "item.arkcraft.narcoberry"), spoiledOrRotten(1));

        reg("stimulant", 11, 6, 1, () -> new ItemStack(ModItems.STIMULANT.get(), 2),
                exact(ModItems.STIMBERRY, 5, "item.arkcraft.stimberry"), exact(ModItems.FLINT, 2, "item.arkcraft.flint"));

        reg("tranq_arrow", 12, 8, 0, () -> new ItemStack(ModItems.TRANQ_ARROW.get(), 4),
                exact(ModItems.FLINT, 2, "item.arkcraft.flint"), exact(ModItems.THATCH, 4, "item.arkcraft.thatch"),
                exact(ModItems.NARCOTIC, 1, "item.arkcraft.narcotic"));

        // Early Saddles (Hand-craftable in ARK!)
        reg("trike_saddle", 16, 12, 0, () -> new ItemStack(ModItems.TRIKE_SADDLE.get()),
                exact(ModItems.HIDE, 28, "item.arkcraft.hide"), exact(ModItems.FIBER, 25, "item.arkcraft.fiber"), woodAny(5));

        reg("raptor_saddle", 18, 9, 0, () -> new ItemStack(ModItems.RAPTOR_SADDLE.get()),
                exact(ModItems.HIDE, 24, "item.arkcraft.hide"), exact(ModItems.FIBER, 20, "item.arkcraft.fiber"), woodAny(4));

        reg("smithy_table", 20, 16, 0, () -> new ItemStack(ModItems.SMITHY_TABLE.get()),
                metalIngotAny(5), stoneAny(16), woodAny(8), exact(ModItems.HIDE, 10, "item.arkcraft.hide"));

        // Tier 2: Smithy Metal Tools, Weapons & Advanced Saddles
        reg("ark_metal_pick", 20, 8, 2, () -> new ItemStack(ModItems.ARK_METAL_PICK.get()),
                metalIngotAny(2), woodAny(1), exact(ModItems.HIDE, 4, "item.arkcraft.hide"));

        reg("ark_metal_hatchet", 20, 8, 2, () -> new ItemStack(ModItems.ARK_METAL_HATCHET.get()),
                metalIngotAny(3), woodAny(1), exact(ModItems.HIDE, 4, "item.arkcraft.hide"));

        reg("metal_pike", 25, 14, 2, () -> new ItemStack(ModItems.METAL_PIKE.get()),
                metalIngotAny(6), woodAny(3), exact(ModItems.HIDE, 8, "item.arkcraft.hide"));

        reg("pteranodon_saddle", 30, 15, 2, () -> new ItemStack(ModItems.PTERANODON_SADDLE.get()),
                exact(ModItems.HIDE, 35, "item.arkcraft.hide"), exact(ModItems.FIBER, 30, "item.arkcraft.fiber"),
                exact(ModItems.CHITIN, 10, "item.arkcraft.chitin"));

        reg("longneck_rifle", 35, 18, 2, () -> new ItemStack(ModItems.LONGNECK_RIFLE.get()),
                metalIngotAny(16), woodAny(5), exact(ModItems.HIDE, 12, "item.arkcraft.hide"));

        reg("tranq_dart", 35, 15, 2, () -> new ItemStack(ModItems.TRANQ_DART.get(), 4),
                metalIngotAny(2), exact(ModItems.NARCOTIC, 3, "item.arkcraft.narcotic"), exact(ModItems.FLINT, 3, "item.arkcraft.flint"));

        reg("rex_saddle", 50, 40, 2, () -> new ItemStack(ModItems.REX_SADDLE.get()),
                exact(ModItems.HIDE, 64, "item.arkcraft.hide"), exact(ModItems.FIBER, 48, "item.arkcraft.fiber"),
                metalIngotAny(14));
    }

    private EngramRegistry() {}

    public static List<EngramEntry> getAll() {
        return new ArrayList<>(ENGRAMS.values());
    }

    public static EngramEntry get(String id) {
        return ENGRAMS.get(id);
    }

    public static int countMatching(Inventory inv, Predicate<ItemStack> matcher) {
        int total = 0;
        for (int i = 0; i < inv.items.size(); i++) {
            ItemStack s = inv.items.get(i);
            if (!s.isEmpty() && matcher.test(s)) {
                total += s.getCount();
            }
        }
        return total;
    }

    public static boolean canCraft(Player player, EngramEntry entry, int currentStationTier) {
        if (player.getAbilities().instabuild) return true;
        if (entry.stationTier() > currentStationTier) return false;
        Inventory inv = player.getInventory();
        for (IngredientSpec ing : entry.ingredients()) {
            if (countMatching(inv, ing.matcher()) < ing.count()) {
                return false;
            }
        }
        return true;
    }

    public static boolean craft(Player player, SurvivorData data, String engramId, int currentStationTier) {
        EngramEntry entry = ENGRAMS.get(engramId);
        if (entry == null || !data.hasEngram(engramId)) return false;
        if (!canCraft(player, entry, currentStationTier)) return false;

        if (!player.getAbilities().instabuild) {
            Inventory inv = player.getInventory();
            for (IngredientSpec ing : entry.ingredients()) {
                int remaining = ing.count();
                for (int i = 0; i < inv.items.size() && remaining > 0; i++) {
                    ItemStack s = inv.items.get(i);
                    if (!s.isEmpty() && ing.matcher().test(s)) {
                        int take = Math.min(remaining, s.getCount());
                        s.shrink(take);
                        remaining -= take;
                    }
                }
            }
        }

        ItemStack out = entry.output().get().copy();
        if (!player.getInventory().add(out)) {
            player.drop(out, false);
        }
        data.addXp(5 + entry.requiredLevel());
        return true;
    }
}
