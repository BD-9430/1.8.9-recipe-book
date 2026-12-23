package io.github.recipebook.core;

/**
 * Container / GUI types that can host a recipe book.
 * Designed so future backports for other pre-1.12 versions can reuse the core layer.
 */
public enum RecipeBookType {
    INVENTORY,
    CRAFTING,
    FURNACE,
    BREWING
}
