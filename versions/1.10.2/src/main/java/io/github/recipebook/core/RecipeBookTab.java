package io.github.recipebook.core;

public enum RecipeBookTab {
    CRAFTING_SEARCH,
    CRAFTING_EQUIPMENT,
    CRAFTING_BUILDING_BLOCKS,
    CRAFTING_MISC,
    CRAFTING_REDSTONE,

    FURNACE_SEARCH,
    FURNACE_FOOD,
    FURNACE_BLOCKS,
    FURNACE_MISC,

    BREWING_SEARCH,
    BREWING_POTIONS,
    BREWING_SPLASH,
    BREWING_MODIFIERS;

    public boolean isSearchTab() {
        return this == CRAFTING_SEARCH || this == FURNACE_SEARCH || this == BREWING_SEARCH;
    }
}
