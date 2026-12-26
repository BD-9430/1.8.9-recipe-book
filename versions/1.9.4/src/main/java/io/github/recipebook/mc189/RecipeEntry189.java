package io.github.recipebook.mc189;

import io.github.recipebook.core.RecipeBookTab;
import io.github.recipebook.core.RecipeBookType;
import net.minecraft.item.ItemStack;

import java.util.List;

public class RecipeEntry189 {
    private final RecipeBookType type;
    private final RecipeBookTab tab;
    private final ItemStack output;
    private final int width;
    private final int height;
    private final boolean shapeless;
    private final List<List<ItemStack>> ingredients;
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
}
