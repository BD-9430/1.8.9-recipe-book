package io.github.recipebook.mc189;

import io.github.recipebook.core.RecipeVisibility;

import java.util.ArrayList;
import java.util.List;

/**
 * A collection of recipes sharing the same group key, rendered as a single cycling button
 * on the recipe book page (right-click opens the vanilla multi-recipe overlay).
 */
public class RecipeGroup189 {
    private final String groupKey;
    private final List<RecipeEntry189> allRecipes;
    private final List<RecipeEntry189> visibleRecipes = new ArrayList<RecipeEntry189>();
    private final List<RecipeEntry189> craftableRecipes = new ArrayList<RecipeEntry189>();

    public RecipeGroup189(String groupKey, List<RecipeEntry189> allRecipes) {
        this.groupKey = groupKey;
        this.allRecipes = allRecipes;
    }

    public String getGroupKey() {
        return groupKey;
    }

    public List<RecipeEntry189> getAllRecipes() {
        return allRecipes;
    }

    public List<RecipeEntry189> getVisibleRecipes() {
        return visibleRecipes;
    }

    public List<RecipeEntry189> getCraftableRecipes() {
        return craftableRecipes;
    }

    public boolean hasVisible() {
        return !visibleRecipes.isEmpty();
    }

    public boolean hasCraftable() {
        return !craftableRecipes.isEmpty();
    }

    public List<RecipeEntry189> getDisplayList(boolean filterActive) {
        return filterActive ? craftableRecipes : visibleRecipes;
    }

    public void updateVisibility(List<net.minecraft.item.ItemStack> availableStacks) {
        visibleRecipes.clear();
        craftableRecipes.clear();
        for (RecipeEntry189 recipe : allRecipes) {
            RecipeVisibility vis = RecipeMatcher189.evaluate(recipe, availableStacks);
            if (vis != RecipeVisibility.HIDDEN) {
                visibleRecipes.add(recipe);
                if (vis == RecipeVisibility.CRAFTABLE) {
                    craftableRecipes.add(recipe);
                }
            }
        }
    }
}
