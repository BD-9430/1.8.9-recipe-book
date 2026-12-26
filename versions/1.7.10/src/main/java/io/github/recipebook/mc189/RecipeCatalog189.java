package io.github.recipebook.mc189;

import io.github.recipebook.core.RecipeBookTab;
import io.github.recipebook.core.RecipeBookType;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.CraftingManager;
import net.minecraft.item.crafting.FurnaceRecipes;
import net.minecraft.item.crafting.IRecipe;
import net.minecraft.item.crafting.ShapedRecipes;
import net.minecraft.item.crafting.ShapelessRecipes;
import net.minecraftforge.oredict.OreDictionary;
import net.minecraftforge.oredict.ShapedOreRecipe;
import net.minecraftforge.oredict.ShapelessOreRecipe;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Loads and indexes all 1.8.9 recipes (Crafting, Furnace, Brewing) from Minecraft's registries.
 * All recipes are known from the start with no unlocking system.
 */
public final class RecipeCatalog189 {
    private static boolean initialized = false;
    private static final List<RecipeEntry189> ALL_CRAFTING = new ArrayList<RecipeEntry189>();
    private static final List<RecipeEntry189> ALL_FURNACE = new ArrayList<RecipeEntry189>();
    private static final List<RecipeEntry189> ALL_BREWING = new ArrayList<RecipeEntry189>();

    private static final Map<RecipeBookTab, List<RecipeGroup189>> GROUPS_INVENTORY = new LinkedHashMap<RecipeBookTab, List<RecipeGroup189>>();
    private static final Map<RecipeBookTab, List<RecipeGroup189>> GROUPS_CRAFTING = new LinkedHashMap<RecipeBookTab, List<RecipeGroup189>>();
    private static final Map<RecipeBookTab, List<RecipeGroup189>> GROUPS_FURNACE = new LinkedHashMap<RecipeBookTab, List<RecipeGroup189>>();
    private static final Map<RecipeBookTab, List<RecipeGroup189>> GROUPS_BREWING = new LinkedHashMap<RecipeBookTab, List<RecipeGroup189>>();

    private RecipeCatalog189() {
    }

    public static synchronized void ensureInitialized() {
        if (initialized) {
            return;
        }
        initialized = true;
        rebuild();
    }

    public static synchronized void rebuild() {
        ALL_CRAFTING.clear();
        ALL_FURNACE.clear();
        ALL_BREWING.clear();
        GROUPS_INVENTORY.clear();
        GROUPS_CRAFTING.clear();
        GROUPS_FURNACE.clear();
        GROUPS_BREWING.clear();

        loadCraftingRecipes();
        loadFurnaceRecipes();
        loadBrewingRecipes();

        buildGroups(GROUPS_INVENTORY, ALL_CRAFTING, 2, 2, new RecipeBookTab[]{
                RecipeBookTab.CRAFTING_SEARCH,
                RecipeBookTab.CRAFTING_EQUIPMENT,
                RecipeBookTab.CRAFTING_BUILDING_BLOCKS,
                RecipeBookTab.CRAFTING_MISC,
                RecipeBookTab.CRAFTING_REDSTONE
        });
        buildGroups(GROUPS_CRAFTING, ALL_CRAFTING, 3, 3, new RecipeBookTab[]{
                RecipeBookTab.CRAFTING_SEARCH,
                RecipeBookTab.CRAFTING_EQUIPMENT,
                RecipeBookTab.CRAFTING_BUILDING_BLOCKS,
                RecipeBookTab.CRAFTING_MISC,
                RecipeBookTab.CRAFTING_REDSTONE
        });
        buildGroups(GROUPS_FURNACE, ALL_FURNACE, 1, 1, new RecipeBookTab[]{
                RecipeBookTab.FURNACE_SEARCH,
                RecipeBookTab.FURNACE_FOOD,
                RecipeBookTab.FURNACE_BLOCKS,
                RecipeBookTab.FURNACE_MISC
        });
        buildGroups(GROUPS_BREWING, ALL_BREWING, 1, 2, new RecipeBookTab[]{
                RecipeBookTab.BREWING_SEARCH,
                RecipeBookTab.BREWING_POTIONS,
                RecipeBookTab.BREWING_SPLASH,
                RecipeBookTab.BREWING_MODIFIERS
        });
    }

    public static List<RecipeGroup189> getGroups(RecipeBookType type, RecipeBookTab tab) {
        ensureInitialized();
        Map<RecipeBookTab, List<RecipeGroup189>> map;
        switch (type) {
            case INVENTORY:
                map = GROUPS_INVENTORY;
                break;
            case CRAFTING:
                map = GROUPS_CRAFTING;
                break;
            case FURNACE:
                map = GROUPS_FURNACE;
                break;
            case BREWING:
            default:
                map = GROUPS_BREWING;
                break;
        }
        List<RecipeGroup189> list = map.get(tab);
        return list != null ? list : Collections.<RecipeGroup189>emptyList();
    }

    private static void buildGroups(
            Map<RecipeBookTab, List<RecipeGroup189>> target,
            List<RecipeEntry189> recipes,
            int maxW,
            int maxH,
            RecipeBookTab[] tabs) {
        for (RecipeBookTab tab : tabs) {
            Map<String, List<RecipeEntry189>> grouped = new LinkedHashMap<String, List<RecipeEntry189>>();
            for (RecipeEntry189 recipe : recipes) {
                if (!recipe.fitsInGrid(maxW, maxH)) {
                    continue;
                }
                if (!tab.isSearchTab() && recipe.getTab() != tab) {
                    continue;
                }
                String key = recipe.getGroupKey();
                List<RecipeEntry189> bucket = grouped.get(key);
                if (bucket == null) {
                    bucket = new ArrayList<RecipeEntry189>();
                    grouped.put(key, bucket);
                }
                bucket.add(recipe);
            }
            List<RecipeGroup189> out = new ArrayList<RecipeGroup189>(grouped.size());
            for (Map.Entry<String, List<RecipeEntry189>> entry : grouped.entrySet()) {
                List<RecipeEntry189> groupRecipes = entry.getValue();
                groupRecipes.sort(RecipeGrouping189::compareRecipes);
                out.add(new RecipeGroup189(entry.getKey(), groupRecipes));
            }
            out.sort((g1, g2) -> RecipeGrouping189.compareRecipes(g1.getAllRecipes().get(0), g2.getAllRecipes().get(0)));
            target.put(tab, out);
        }
    }

    private static void loadCraftingRecipes() {
        @SuppressWarnings("unchecked") List<IRecipe> list = CraftingManager.getInstance().getRecipeList();
        for (IRecipe recipe : list) {
            if (recipe == null) {
                continue;
            }
            ItemStack output = recipe.getRecipeOutput();
            if (output == null || output.getItem() == null || output.stackSize <= 0) {
                continue;
            }
            RecipeEntry189 entry = convertCraftingRecipe(recipe, output);
            if (entry != null && entry.getNonEmptySlotCount() > 0) {
                ALL_CRAFTING.add(entry);
            }
        }
    }

    private static RecipeEntry189 convertCraftingRecipe(IRecipe recipe, ItemStack output) {
        RecipeBookTab tab = classifyCraftingTab(output);
        String groupKey = computeGroupKey("craft", output);

        if (recipe instanceof ShapedRecipes) {
            ShapedRecipes shaped = (ShapedRecipes) recipe;
            int w = shaped.recipeWidth;
            int h = shaped.recipeHeight;
            List<List<ItemStack>> ingredients = new ArrayList<List<ItemStack>>(w * h);
            for (int i = 0; i < w * h; i++) {
                ItemStack stack = (shaped.recipeItems != null && i < shaped.recipeItems.length) ? shaped.recipeItems[i] : null;
                ingredients.add(toAlternatives(stack));
            }
            return new RecipeEntry189(RecipeBookType.CRAFTING, tab, output.copy(), w, h, false, ingredients, groupKey);
        }

        if (recipe instanceof ShapelessRecipes) {
            ShapelessRecipes shapeless = (ShapelessRecipes) recipe;
            List<List<ItemStack>> ingredients = new ArrayList<List<ItemStack>>();
            if (shapeless.recipeItems != null) {
                for (Object _s : shapeless.recipeItems) {
                    List<ItemStack> alts = toAlternatives((ItemStack) _s);
                    if (!alts.isEmpty()) {
                        ingredients.add(alts);
                    }
                }
            }
            return new RecipeEntry189(RecipeBookType.CRAFTING, tab, output.copy(), ingredients.size(), 1, true, ingredients, groupKey);
        }

        if (recipe instanceof ShapedOreRecipe) {
            ShapedOreRecipe ore = (ShapedOreRecipe) recipe;
            int w = readOreDimension(ore, "width", 3);
            int h = readOreDimension(ore, "height", 3);
            Object[] inputs = ore.getInput();
            List<List<ItemStack>> ingredients = new ArrayList<List<ItemStack>>(w * h);
            for (int i = 0; i < w * h; i++) {
                Object obj = (inputs != null && i < inputs.length) ? inputs[i] : null;
                ingredients.add(toOreAlternatives(obj));
            }
            return new RecipeEntry189(RecipeBookType.CRAFTING, tab, output.copy(), w, h, false, ingredients, groupKey);
        }

        if (recipe instanceof ShapelessOreRecipe) {
            ShapelessOreRecipe ore = (ShapelessOreRecipe) recipe;
            List<Object> inputs = ore.getInput();
            List<List<ItemStack>> ingredients = new ArrayList<List<ItemStack>>();
            if (inputs != null) {
                for (Object obj : inputs) {
                    List<ItemStack> alts = toOreAlternatives(obj);
                    if (!alts.isEmpty()) {
                        ingredients.add(alts);
                    }
                }
            }
            return new RecipeEntry189(RecipeBookType.CRAFTING, tab, output.copy(), ingredients.size(), 1, true, ingredients, groupKey);
        }

        return null;
    }

    private static int readOreDimension(ShapedOreRecipe recipe, String fieldName, int fallback) {
        try {
            Field f = ShapedOreRecipe.class.getDeclaredField(fieldName);
            f.setAccessible(true);
            return f.getInt(recipe);
        } catch (Throwable ignored) {
            return fallback;
        }
    }

    private static void loadFurnaceRecipes() {
        @SuppressWarnings("unchecked") Map<ItemStack, ItemStack> smelting = FurnaceRecipes.instance().getSmeltingList();
        for (Map.Entry<ItemStack, ItemStack> e : smelting.entrySet()) {
            ItemStack input = e.getKey();
            ItemStack output = e.getValue();
            if (input == null || input.getItem() == null || output == null || output.getItem() == null) {
                continue;
            }
            RecipeBookTab tab = classifyFurnaceTab(output);
            List<List<ItemStack>> ingredients = new ArrayList<List<ItemStack>>(1);
            ingredients.add(toAlternatives(input));
            if (ingredients.get(0).isEmpty()) {
                continue;
            }
            String groupKey = computeGroupKey("smelt", output);
            ALL_FURNACE.add(new RecipeEntry189(
                    RecipeBookType.FURNACE,
                    tab,
                    output.copy(),
                    1,
                    1,
                    false,
                    ingredients,
                    groupKey
            ));
        }
    }

    private static void loadBrewingRecipes() {
        ALL_BREWING.addAll(BrewingRecipes189.buildRecipes());
    }

    private static List<ItemStack> toAlternatives(ItemStack stack) {
        if (stack == null || stack.getItem() == null) {
            return Collections.emptyList();
        }
        ItemStack copy = stack.copy();
        copy.stackSize = 1;
        return Collections.singletonList(copy);
    }

    @SuppressWarnings("unchecked")
    private static List<ItemStack> toOreAlternatives(Object obj) {
        if (obj == null) {
            return Collections.emptyList();
        }
        if (obj instanceof ItemStack) {
            return toAlternatives((ItemStack) obj);
        }
        if (obj instanceof List) {
            List<ItemStack> list = new ArrayList<ItemStack>();
            for (Object item : (List<?>) obj) {
                if (item instanceof ItemStack) {
                    ItemStack s = ((ItemStack) item).copy();
                    s.stackSize = 1;
                    list.add(s);
                }
            }
            return list;
        }
        return Collections.emptyList();
    }

    private static RecipeBookTab classifyCraftingTab(ItemStack output) {
        return RecipeGrouping189.classifyCraftingTab(output);
    }

    private static RecipeBookTab classifyFurnaceTab(ItemStack output) {
        return RecipeGrouping189.classifyFurnaceTab(output);
    }

    private static String computeGroupKey(String prefix, ItemStack output) {
        return RecipeGrouping189.getGroupKey(prefix, output);
    }

    /**
     * Expands a wildcard stack into concrete sub-stacks for ghost/tooltip display cycling.
     */
    public static List<ItemStack> expandForDisplay(List<ItemStack> alternatives) {
        List<ItemStack> result = new ArrayList<ItemStack>();
        for (ItemStack alt : alternatives) {
            if (alt == null || alt.getItem() == null) {
                continue;
            }
            if (alt.getMetadata() == OreDictionary.WILDCARD_VALUE) {
                if (alt.getItem().getHasSubtypes()) {
                    List<ItemStack> sub = new ArrayList<ItemStack>();
                    CreativeTabs tab = alt.getItem().getCreativeTab();
                    alt.getItem().getSubItems(alt.getItem(), tab, sub);
                    if (!sub.isEmpty()) {
                        result.addAll(sub);
                        continue;
                    }
                }
                ItemStack zero = alt.copy();
                zero.setMetadata(0);
                result.add(zero);
            } else {
                result.add(alt);
            }
        }
        return result;
    }
}
