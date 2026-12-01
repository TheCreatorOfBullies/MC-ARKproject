package com.arkcraft.survivor;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TieredItem;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.HashMap;
import java.util.Map;

public final class WeightSystem {
    private static final Map<String, Float> ITEM_WEIGHTS = new HashMap<>();

    static {
        // ARKCraft resources & consumables (kg per item)
        ITEM_WEIGHTS.put("arkcraft:thatch", 0.02f);
        ITEM_WEIGHTS.put("arkcraft:fiber", 0.01f);
        ITEM_WEIGHTS.put("arkcraft:flint", 0.05f);
        ITEM_WEIGHTS.put("arkcraft:hide", 0.03f);
        ITEM_WEIGHTS.put("arkcraft:chitin", 0.04f);
        ITEM_WEIGHTS.put("arkcraft:raw_metal", 1.00f);
        ITEM_WEIGHTS.put("arkcraft:metal_ingot", 1.00f);
        ITEM_WEIGHTS.put("arkcraft:crystal", 0.85f);
        ITEM_WEIGHTS.put("arkcraft:organic_polymer", 0.25f);

        ITEM_WEIGHTS.put("arkcraft:narcoberry", 0.05f);
        ITEM_WEIGHTS.put("arkcraft:mejoberry", 0.05f);
        ITEM_WEIGHTS.put("arkcraft:tintoberry", 0.05f);
        ITEM_WEIGHTS.put("arkcraft:stimberry", 0.05f);
        ITEM_WEIGHTS.put("arkcraft:narcotic", 0.10f);
        ITEM_WEIGHTS.put("arkcraft:stimulant", 0.10f);
        ITEM_WEIGHTS.put("arkcraft:raw_dino_meat", 0.12f);
        ITEM_WEIGHTS.put("arkcraft:cooked_dino_meat", 0.10f);
        ITEM_WEIGHTS.put("arkcraft:raw_prime_meat", 0.25f);
        ITEM_WEIGHTS.put("arkcraft:cooked_prime_meat", 0.20f);
        ITEM_WEIGHTS.put("arkcraft:waterskin", 1.20f);
        ITEM_WEIGHTS.put("arkcraft:specimen_implant", 0.00f);

        // ARKCraft weapons & tools
        ITEM_WEIGHTS.put("arkcraft:ark_stone_pick", 2.0f);
        ITEM_WEIGHTS.put("arkcraft:ark_stone_hatchet", 2.0f);
        ITEM_WEIGHTS.put("arkcraft:ark_metal_pick", 4.0f);
        ITEM_WEIGHTS.put("arkcraft:ark_metal_hatchet", 4.0f);
        ITEM_WEIGHTS.put("arkcraft:wooden_club", 2.5f);
        ITEM_WEIGHTS.put("arkcraft:slingshot", 2.0f);
        ITEM_WEIGHTS.put("arkcraft:wooden_spear", 3.0f);
        ITEM_WEIGHTS.put("arkcraft:metal_pike", 7.5f);
        ITEM_WEIGHTS.put("arkcraft:bola", 0.8f);
        ITEM_WEIGHTS.put("arkcraft:tranq_bow", 4.5f);
        ITEM_WEIGHTS.put("arkcraft:tranq_arrow", 0.15f);
        ITEM_WEIGHTS.put("arkcraft:longneck_rifle", 8.5f);
        ITEM_WEIGHTS.put("arkcraft:tranq_dart", 0.15f);
        ITEM_WEIGHTS.put("arkcraft:ark_spyglass", 1.5f);

        // Saddles & stations
        ITEM_WEIGHTS.put("arkcraft:raptor_saddle", 12.0f);
        ITEM_WEIGHTS.put("arkcraft:trike_saddle", 16.0f);
        ITEM_WEIGHTS.put("arkcraft:pteranodon_saddle", 10.0f);
        ITEM_WEIGHTS.put("arkcraft:rex_saddle", 20.0f);
        ITEM_WEIGHTS.put("arkcraft:mortar_and_pestle", 4.0f);
        ITEM_WEIGHTS.put("arkcraft:smithy_table", 12.0f);

        // Key vanilla items
        ITEM_WEIGHTS.put("minecraft:obsidian", 1.20f);
        ITEM_WEIGHTS.put("minecraft:raw_iron", 0.90f);
        ITEM_WEIGHTS.put("minecraft:iron_ingot", 0.85f);
        ITEM_WEIGHTS.put("minecraft:gold_ingot", 1.10f);
        ITEM_WEIGHTS.put("minecraft:diamond", 0.50f);
        ITEM_WEIGHTS.put("minecraft:cobblestone", 0.40f);
        ITEM_WEIGHTS.put("minecraft:stone", 0.40f);
        ITEM_WEIGHTS.put("minecraft:dirt", 0.20f);
        ITEM_WEIGHTS.put("minecraft:sand", 0.25f);
        ITEM_WEIGHTS.put("minecraft:stick", 0.05f);
        ITEM_WEIGHTS.put("minecraft:arrow", 0.10f);
    }

    private WeightSystem() {}

    public static float getUnitWeight(ItemStack stack) {
        if (stack.isEmpty()) return 0.0f;
        Item item = stack.getItem();
        ResourceLocation key = ForgeRegistries.ITEMS.getKey(item);
        if (key != null) {
            Float explicit = ITEM_WEIGHTS.get(key.toString());
            if (explicit != null) {
                return explicit;
            }
            String path = key.getPath();
            if (path.endsWith("_log") || path.endsWith("_wood")) return 0.50f;
            if (path.endsWith("_planks")) return 0.18f;
            if (path.contains("ore") || path.contains("anvil")) return 1.25f;
        }
        if (item instanceof ArmorItem) return 3.5f;
        if (item instanceof TieredItem) return 2.8f;
        if (item instanceof BlockItem) return 0.30f;
        if (item.isEdible()) return 0.08f;
        return 0.10f;
    }

    public static float getStackWeight(ItemStack stack) {
        if (stack.isEmpty()) return 0.0f;
        return getUnitWeight(stack) * stack.getCount();
    }

    public static float calculatePlayerWeight(Player player) {
        if (player == null) return 0.0f;
        Inventory inv = player.getInventory();
        float total = 0.0f;
        for (ItemStack stack : inv.items) {
            total += getStackWeight(stack);
        }
        for (ItemStack stack : inv.armor) {
            total += getStackWeight(stack) * 0.65f; // Equipped armor feels slightly lighter than carried bulk
        }
        for (ItemStack stack : inv.offhand) {
            total += getStackWeight(stack);
        }
        return Math.round(total * 10.0f) / 10.0f;
    }
}
