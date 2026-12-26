package io.github.recipebook.core;

/**
 * Visibility / craftability status of a recipe relative to the player's current inventory.
 */
public enum RecipeVisibility {
    /** Player has none of the required ingredients: recipe is NOT displayed. */
    HIDDEN,
    /** Player has at least one required ingredient, but not all: displayed as non-craftable. */
    PARTIAL,
    /** Player has all required ingredients: displayed as craftable and can be placed on click. */
    CRAFTABLE
}
