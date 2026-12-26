package io.github.recipebook.mc189;

import io.github.recipebook.core.RecipeVisibility;

import java.util.ArrayList;
import java.util.List;

public class RecipeGroup189 {
    private final List<RecipeEntry189> allRecipes;
    private final List<RecipeEntry189> visibleRecipes = new ArrayList<RecipeEntry189>();
    private final List<RecipeEntry189> craftableRecipes = new ArrayList<RecipeEntry189>();

    public RecipeGroup189(List<RecipeEntry189> allRecipes) {
        this.allRecipes = allRecipes;
    }

    public List<RecipeEntry189> getAllRecipes() {
        return allRecipes;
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
