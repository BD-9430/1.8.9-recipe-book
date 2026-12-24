package io.github.recipebook.mc189;

import io.github.recipebook.core.RecipeBookTab;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemArmor;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemBow;
import net.minecraft.item.ItemCarrotOnAStick;
import net.minecraft.item.ItemFishingRod;
import net.minecraft.item.ItemFlintAndSteel;
import net.minecraft.item.ItemFood;
import net.minecraft.item.ItemShears;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemSword;
import net.minecraft.item.ItemTool;

import java.util.HashMap;
import java.util.Map;

/**
 * Exact Minecraft 1.13 recipe book grouping and tab classification mapped onto 1.8.9 items/blocks.
 * Ensures variants (wood stairs, doors, fences, fence gates, planks, slabs, wool, stained glass,
 * banners, terracotta, etc.) group and sort the exact same way as vanilla 1.13+.
 */
public final class RecipeGrouping189 {
    private static final Map<Item, String> ITEM_GROUPS = new HashMap<Item, String>();
    private static boolean initialized = false;

    private RecipeGrouping189() {
    }

    private static synchronized void ensureInit() {
        if (initialized) {
            return;
        }
        initialized = true;

        // Vanilla 1.13 wood groups (separate block/item IDs in 1.8.9!)
        register(Item.getItemFromBlock(Blocks.planks), "planks");
        register(Item.getItemFromBlock(Blocks.wooden_slab), "wooden_slab");
        register(Item.getItemFromBlock(Blocks.oak_stairs), "wooden_stairs");
        register(Item.getItemFromBlock(Blocks.spruce_stairs), "wooden_stairs");
        register(Item.getItemFromBlock(Blocks.birch_stairs), "wooden_stairs");
        register(Item.getItemFromBlock(Blocks.jungle_stairs), "wooden_stairs");
        register(Item.getItemFromBlock(Blocks.acacia_stairs), "wooden_stairs");
        register(Item.getItemFromBlock(Blocks.dark_oak_stairs), "wooden_stairs");

        register(Item.getItemFromBlock(Blocks.oak_fence), "wooden_fence");
        register(Item.getItemFromBlock(Blocks.spruce_fence), "wooden_fence");
        register(Item.getItemFromBlock(Blocks.birch_fence), "wooden_fence");
        register(Item.getItemFromBlock(Blocks.jungle_fence), "wooden_fence");
        register(Item.getItemFromBlock(Blocks.acacia_fence), "wooden_fence");
        register(Item.getItemFromBlock(Blocks.dark_oak_fence), "wooden_fence");

        register(Item.getItemFromBlock(Blocks.oak_fence_gate), "wooden_fence_gate");
        register(Item.getItemFromBlock(Blocks.spruce_fence_gate), "wooden_fence_gate");
        register(Item.getItemFromBlock(Blocks.birch_fence_gate), "wooden_fence_gate");
        register(Item.getItemFromBlock(Blocks.jungle_fence_gate), "wooden_fence_gate");
        register(Item.getItemFromBlock(Blocks.acacia_fence_gate), "wooden_fence_gate");
        register(Item.getItemFromBlock(Blocks.dark_oak_fence_gate), "wooden_fence_gate");

        register(Items.oak_door, "wooden_door");
        register(Items.spruce_door, "wooden_door");
        register(Items.birch_door, "wooden_door");
        register(Items.jungle_door, "wooden_door");
        register(Items.acacia_door, "wooden_door");
        register(Items.dark_oak_door, "wooden_door");

        // Vanilla 1.13 dyed block groups (shared IDs in 1.8.9, grouped explicitly to match 1.13)
        register(Item.getItemFromBlock(Blocks.wool), "wool");
        register(Item.getItemFromBlock(Blocks.carpet), "carpet");
        register(Item.getItemFromBlock(Blocks.stained_glass), "stained_glass");
        register(Item.getItemFromBlock(Blocks.stained_glass_pane), "stained_glass_pane");
        register(Item.getItemFromBlock(Blocks.stained_hardened_clay), "stained_terracotta");
        register(Items.banner, "banner");

        // Vanilla 1.13 misc item groups
        register(Items.coal, "coal");
        register(Items.iron_ingot, "iron_ingot");
        register(Items.gold_ingot, "gold_ingot");
        register(Items.redstone, "redstone");
        register(Items.emerald, "emerald");
        register(Items.diamond, "diamond");
        register(Items.wheat, "wheat");
        register(Items.sugar, "sugar");
        register(Items.stick, "stick");
        register(Items.melon_seeds, "melon_seeds");
        register(Items.pumpkin_seeds, "pumpkin_seeds");
    }

    private static void register(Item item, String group) {
        if (item != null) {
            ITEM_GROUPS.put(item, group);
        }
    }

    /**
     * Computes the exact 1.13-compatible group key for a recipe output.
     */
    public static String getGroupKey(String prefix, ItemStack output) {
        ensureInit();
        Item item = output.getItem();

        // Keep dye colors in separate groups (1.13 groups recipes that craft the same dye color,
        // NOT all 16 dyes together).
        if (item == Items.dye) {
            return prefix + ":dye:" + output.getItemDamage();
        }

        // Keep regular Golden Apple (0) and Enchanted Golden Apple (1) distinct.
        if (item == Items.golden_apple) {
            return prefix + ":golden_apple:" + output.getItemDamage();
        }

        String explicit = ITEM_GROUPS.get(item);
        if (explicit != null) {
            return prefix + ":" + explicit;
        }

        int meta = output.getItemDamage();
        if (item.getHasSubtypes()) {
            if (item instanceof ItemBlock) {
                return prefix + ":" + Item.getIdFromItem(item);
            }
            return prefix + ":" + Item.getIdFromItem(item) + ":" + meta;
        }
        return prefix + ":" + Item.getIdFromItem(item);
    }

    /**
     * Exact vanilla Minecraft 1.13 Crafting Table / Inventory tab classification.
     * In 1.13:
     * - BUILDING_BLOCKS = CreativeTabs.BUILDING_BLOCKS only (NOT decorations!)
     * - EQUIPMENT = Tools / Combat / Armor / Bow / FishingRod / Shears / Flint&Steel / CarrotOnAStick
     * - REDSTONE = CreativeTabs.REDSTONE
     * - MISC = Everything else (including decorations, food, transportation, brewing, materials)
     */
    public static RecipeBookTab classifyCraftingTab(ItemStack output) {
        Item item = output.getItem();
        if (item instanceof ItemTool
                || item instanceof ItemSword
                || item instanceof ItemArmor
                || item instanceof ItemBow
                || item instanceof ItemFishingRod
                || item instanceof ItemShears
                || item instanceof ItemFlintAndSteel
                || item instanceof ItemCarrotOnAStick) {
            return RecipeBookTab.CRAFTING_EQUIPMENT;
        }

        CreativeTabs creativeTab = item.getCreativeTab();
        if (creativeTab == CreativeTabs.tabCombat || creativeTab == CreativeTabs.tabTools) {
            return RecipeBookTab.CRAFTING_EQUIPMENT;
        }
        if (creativeTab == CreativeTabs.tabBlock) {
            return RecipeBookTab.CRAFTING_BUILDING_BLOCKS;
        }
        if (creativeTab == CreativeTabs.tabRedstone) {
            return RecipeBookTab.CRAFTING_REDSTONE;
        }
        return RecipeBookTab.CRAFTING_MISC;
    }

    /**
     * Exact vanilla Minecraft 1.13 Furnace tab classification.
     */
    public static RecipeBookTab classifyFurnaceTab(ItemStack output) {
        Item item = output.getItem();
        if (item instanceof ItemFood || item.getCreativeTab() == CreativeTabs.tabFood) {
            return RecipeBookTab.FURNACE_FOOD;
        }
        if (item.getCreativeTab() == CreativeTabs.tabBlock) {
            return RecipeBookTab.FURNACE_BLOCKS;
        }
        return RecipeBookTab.FURNACE_MISC;
    }

    /**
     * Stable sort key matching vanilla 1.13 ordering inside each tab:
     * by primary output Item ID, then metadata, then group key.
     */
    public static int compareRecipes(RecipeEntry189 a, RecipeEntry189 b) {
        ItemStack outA = a.getOutput();
        ItemStack outB = b.getOutput();
        int idA = Item.getIdFromItem(outA.getItem());
        int idB = Item.getIdFromItem(outB.getItem());
        if (idA != idB) {
            return Integer.compare(idA, idB);
        }
        int metaA = outA.getItemDamage();
        int metaB = outB.getItemDamage();
        if (metaA != metaB) {
            return Integer.compare(metaA, metaB);
        }
        return a.getGroupKey().compareTo(b.getGroupKey());
    }
}
