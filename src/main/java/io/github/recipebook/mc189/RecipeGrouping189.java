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

        register(Item.getItemFromBlock(Blocks.wool), "wool");
        register(Item.getItemFromBlock(Blocks.carpet), "carpet");
        register(Item.getItemFromBlock(Blocks.stained_glass), "stained_glass");
        register(Item.getItemFromBlock(Blocks.stained_glass_pane), "stained_glass_pane");
        register(Item.getItemFromBlock(Blocks.stained_hardened_clay), "stained_terracotta");
        register(Items.banner, "banner");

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

    public static String getGroupKey(String prefix, ItemStack output) {
        ensureInit();
        Item item = output.getItem();

        if (item == Items.dye) {
            return prefix + ":dye:" + output.getItemDamage();
        }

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
