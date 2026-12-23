package io.github.recipebook.core;

/**
 * Tabs displayed on the left edge of the Recipe Book panel.
 */
public enum RecipeBookTab {
    // Crafting / Inventory tabs (exact vanilla 1.13 order)
    CRAFTING_SEARCH(RecipeBookType.CRAFTING),
    CRAFTING_EQUIPMENT(RecipeBookType.CRAFTING),
    CRAFTING_BUILDING_BLOCKS(RecipeBookType.CRAFTING),
    CRAFTING_MISC(RecipeBookType.CRAFTING),
    CRAFTING_REDSTONE(RecipeBookType.CRAFTING),

    // Furnace tabs (exact vanilla 1.13 order)
    FURNACE_SEARCH(RecipeBookType.FURNACE),
    FURNACE_FOOD(RecipeBookType.FURNACE),
    FURNACE_BLOCKS(RecipeBookType.FURNACE),
    FURNACE_MISC(RecipeBookType.FURNACE),

    // Brewing Stand tabs (extension requested by user; vanilla 1.13+ has no brewing book)
    BREWING_SEARCH(RecipeBookType.BREWING),
    BREWING_POTIONS(RecipeBookType.BREWING),
    BREWING_SPLASH(RecipeBookType.BREWING),
    BREWING_MODIFIERS(RecipeBookType.BREWING);

    private final RecipeBookType bookType;

    RecipeBookTab(RecipeBookType bookType) {
        this.bookType = bookType;
    }

    public RecipeBookType getBookType() {
        return bookType;
    }

    public boolean isSearchTab() {
        return this == CRAFTING_SEARCH || this == FURNACE_SEARCH || this == BREWING_SEARCH;
    }
}
