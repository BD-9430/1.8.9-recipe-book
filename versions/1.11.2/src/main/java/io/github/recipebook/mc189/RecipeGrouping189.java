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

        register(Item.getItemFromBlock(Blocks.PLANKS), "planks");
        register(Item.getItemFromBlock(Blocks.WOODEN_SLAB), "wooden_slab");
        register(Item.getItemFromBlock(Blocks.OAK_STAIRS), "wooden_stairs");
        register(Item.getItemFromBlock(Blocks.SPRUCE_STAIRS), "wooden_stairs");
        register(Item.getItemFromBlock(Blocks.BIRCH_STAIRS), "wooden_stairs");
        register(Item.getItemFromBlock(Blocks.JUNGLE_STAIRS), "wooden_stairs");
        register(Item.getItemFromBlock(Blocks.ACACIA_STAIRS), "wooden_stairs");
        register(Item.getItemFromBlock(Blocks.DARK_OAK_STAIRS), "wooden_stairs");

        register(Item.getItemFromBlock(Blocks.OAK_FENCE), "wooden_fence");
        register(Item.getItemFromBlock(Blocks.SPRUCE_FENCE), "wooden_fence");
        register(Item.getItemFromBlock(Blocks.BIRCH_FENCE), "wooden_fence");
        register(Item.getItemFromBlock(Blocks.JUNGLE_FENCE), "wooden_fence");
        register(Item.getItemFromBlock(Blocks.ACACIA_FENCE), "wooden_fence");
        register(Item.getItemFromBlock(Blocks.DARK_OAK_FENCE), "wooden_fence");

        register(Item.getItemFromBlock(Blocks.OAK_FENCE_GATE), "wooden_fence_gate");
        register(Item.getItemFromBlock(Blocks.SPRUCE_FENCE_GATE), "wooden_fence_gate");
        register(Item.getItemFromBlock(Blocks.BIRCH_FENCE_GATE), "wooden_fence_gate");
        register(Item.getItemFromBlock(Blocks.JUNGLE_FENCE_GATE), "wooden_fence_gate");
        register(Item.getItemFromBlock(Blocks.ACACIA_FENCE_GATE), "wooden_fence_gate");
        register(Item.getItemFromBlock(Blocks.DARK_OAK_FENCE_GATE), "wooden_fence_gate");

        register(Items.OAK_DOOR, "wooden_door");
        register(Items.SPRUCE_DOOR, "wooden_door");
        register(Items.BIRCH_DOOR, "wooden_door");
        register(Items.JUNGLE_DOOR, "wooden_door");
        register(Items.ACACIA_DOOR, "wooden_door");
        register(Items.DARK_OAK_DOOR, "wooden_door");

        register(Item.getItemFromBlock(Blocks.WOOL), "wool");
        register(Item.getItemFromBlock(Blocks.CARPET), "carpet");
        register(Item.getItemFromBlock(Blocks.STAINED_GLASS), "stained_glass");
        register(Item.getItemFromBlock(Blocks.STAINED_GLASS_PANE), "stained_glass_pane");
        register(Item.getItemFromBlock(Blocks.STAINED_HARDENED_CLAY), "stained_terracotta");
        register(Items.BANNER, "banner");

        register(Items.COAL, "coal");
        register(Items.IRON_INGOT, "iron_ingot");
        register(Items.GOLD_INGOT, "gold_ingot");
        register(Items.REDSTONE, "redstone");
        register(Items.EMERALD, "emerald");
        register(Items.DIAMOND, "diamond");
        register(Items.WHEAT, "wheat");
        register(Items.SUGAR, "sugar");
        register(Items.STICK, "stick");
        register(Items.MELON_SEEDS, "melon_seeds");
        register(Items.PUMPKIN_SEEDS, "pumpkin_seeds");
    }

    private static void register(Item item, String group) {
        if (item != null) {
            ITEM_GROUPS.put(item, group);
        }
    }

    public static String getGroupKey(String prefix, ItemStack output) {
        ensureInit();
        Item item = output.getItem();

        if (item == Items.DYE) {
            return prefix + ":dye:" + output.getMetadata();
        }

        if (item == Items.GOLDEN_APPLE) {
            return prefix + ":golden_apple:" + output.getMetadata();
        }

        String explicit = ITEM_GROUPS.get(item);
        if (explicit != null) {
            return prefix + ":" + explicit;
        }

        int meta = output.getMetadata();
        if (item.getHasSubtypes()) {
            if (item instanceof ItemBlock) {
                return prefix + ":" + Item.getIdFromItem(item);
            }
            return prefix + ":" + Item.getIdFromItem(item) + ":" + meta;
        }
        return prefix + ":" + Item.getIdFromItem(item);
    }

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
        if (creativeTab == CreativeTabs.COMBAT || creativeTab == CreativeTabs.TOOLS) {
            return RecipeBookTab.CRAFTING_EQUIPMENT;
        }
        if (creativeTab == CreativeTabs.BUILDING_BLOCKS) {
            return RecipeBookTab.CRAFTING_BUILDING_BLOCKS;
        }
        if (creativeTab == CreativeTabs.REDSTONE) {
            return RecipeBookTab.CRAFTING_REDSTONE;
        }
        return RecipeBookTab.CRAFTING_MISC;
    }

    public static RecipeBookTab classifyFurnaceTab(ItemStack output) {
        Item item = output.getItem();
        if (item instanceof ItemFood || item.getCreativeTab() == CreativeTabs.FOOD) {
            return RecipeBookTab.FURNACE_FOOD;
        }
        if (item.getCreativeTab() == CreativeTabs.BUILDING_BLOCKS) {
            return RecipeBookTab.FURNACE_BLOCKS;
        }
        return RecipeBookTab.FURNACE_MISC;
    }

    public static int compareRecipes(RecipeEntry189 a, RecipeEntry189 b) {
        ItemStack outA = a.getOutput();
        ItemStack outB = b.getOutput();
        int idA = Item.getIdFromItem(outA.getItem());
        int idB = Item.getIdFromItem(outB.getItem());
        if (idA != idB) {
            return Integer.compare(idA, idB);
        }
        int metaA = outA.getMetadata();
        int metaB = outB.getMetadata();
        if (metaA != metaB) {
            return Integer.compare(metaA, metaB);
        }
        return a.getGroupKey().compareTo(b.getGroupKey());
    }
}
