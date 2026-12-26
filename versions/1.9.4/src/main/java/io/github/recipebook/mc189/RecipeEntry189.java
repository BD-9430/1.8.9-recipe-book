package io.github.recipebook.mc189;

import io.github.recipebook.core.RecipeBookTab;
import io.github.recipebook.core.RecipeBookType;
import io.github.recipebook.core.RecipeVisibility;
import net.minecraft.item.ItemStack;

import java.util.List;

/**
 * Unified representation of a 1.8.9 recipe (crafting, smelting, or brewing).
 */
public class RecipeEntry189 {
    private final RecipeBookType type;
    private final RecipeBookTab tab;
    private final ItemStack output;
    /** Grid width (1 for furnace/brewing, 1-3 for crafting). */
    private final int width;
    /** Grid height (1 for furnace, 2 for brewing [0=reagent, 1=bottle], 1-3 for crafting). */
    private final int height;
    private final boolean shapeless;
    /**
     * Slot ingredients. For shaped crafting: index = row * width + col (may contain empty list for air).
     * For shapeless crafting: compact list of non-empty alternatives.
     * For furnace: single slot [0] = input.
     * For brewing: [0] = reagent, [1] = input bottle/potion.
     */
    private final List<List<ItemStack>> ingredients;
    /** Group key used to fold visually similar variants into one cycling button (right-click for more). */
    private final String groupKey;
    private final int slotCount;

    public RecipeEntry189(
            RecipeBookType type,
            RecipeBookTab tab,
            ItemStack output,
            int width,
            int height,
            boolean shapeless,
            List<List<ItemStack>> ingredients,
            String groupKey) {
        this.type = type;
        this.tab = tab;
        this.output = output;
        this.width = width;
        this.height = height;
        this.shapeless = shapeless;
        this.ingredients = ingredients;
        this.groupKey = groupKey;
        int count = 0;
        for (List<ItemStack> alts : ingredients) {
            if (alts != null && !alts.isEmpty()) {
                count++;
            }
        }
        this.slotCount = count;
    }

    public RecipeBookType getType() {
        return type;
    }

    public RecipeBookTab getTab() {
        return tab;
    }

    public ItemStack getOutput() {
        return output;
    }

    public int getWidth() {
        return width;
    }

    public int getHeight() {
        return height;
    }

    public boolean isShapeless() {
        return shapeless;
    }

    public List<List<ItemStack>> getIngredients() {
        return ingredients;
    }

    public String getGroupKey() {
        return groupKey;
    }

    public int getNonEmptySlotCount() {
        return slotCount;
    }

    public boolean fitsInGrid(int maxW, int maxH) {
        if (shapeless) {
            return slotCount <= maxW * maxH;
        }
        return width <= maxW && height <= maxH;
    }

    public boolean matchesVisibility(RecipeVisibility vis, boolean filterActive) {
        if (vis == RecipeVisibility.HIDDEN) {
            return false;
        }
        return !filterActive || vis == RecipeVisibility.CRAFTABLE;
    }
}
