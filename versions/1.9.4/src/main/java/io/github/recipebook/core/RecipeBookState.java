package io.github.recipebook.core;

import java.util.EnumMap;
import java.util.Map;

/**
 * Persistent UI state for each recipe book type (open/closed, filter active, active tab).
 * No recipe unlocking state exists because all recipes are always known from the start.
 */
public class RecipeBookState {
    private final Map<RecipeBookType, Boolean> open = new EnumMap<RecipeBookType, Boolean>(RecipeBookType.class);
    private final Map<RecipeBookType, Boolean> filterActive = new EnumMap<RecipeBookType, Boolean>(RecipeBookType.class);
    private final Map<RecipeBookType, RecipeBookTab> selectedTab = new EnumMap<RecipeBookType, RecipeBookTab>(RecipeBookType.class);

    public RecipeBookState() {
        for (RecipeBookType type : RecipeBookType.values()) {
            open.put(type, Boolean.FALSE);
            filterActive.put(type, Boolean.FALSE);
        }
        selectedTab.put(RecipeBookType.INVENTORY, RecipeBookTab.CRAFTING_SEARCH);
        selectedTab.put(RecipeBookType.CRAFTING, RecipeBookTab.CRAFTING_SEARCH);
        selectedTab.put(RecipeBookType.FURNACE, RecipeBookTab.FURNACE_SEARCH);
        selectedTab.put(RecipeBookType.BREWING, RecipeBookTab.BREWING_SEARCH);
    }

    public boolean isOpen(RecipeBookType type) {
        Boolean value = open.get(type);
        return value != null && value.booleanValue();
    }

    public void setOpen(RecipeBookType type, boolean value) {
        open.put(type, Boolean.valueOf(value));
    }

    public void toggleOpen(RecipeBookType type) {
        setOpen(type, !isOpen(type));
    }

    public boolean isFilterActive(RecipeBookType type) {
        Boolean value = filterActive.get(type);
        return value != null && value.booleanValue();
    }

    public void setFilterActive(RecipeBookType type, boolean value) {
        filterActive.put(type, Boolean.valueOf(value));
    }

    public void toggleFilter(RecipeBookType type) {
        setFilterActive(type, !isFilterActive(type));
    }

    public RecipeBookTab getSelectedTab(RecipeBookType type) {
        RecipeBookTab tab = selectedTab.get(type);
        if (tab != null) {
            return tab;
        }
        if (type == RecipeBookType.FURNACE) {
            return RecipeBookTab.FURNACE_SEARCH;
        }
        if (type == RecipeBookType.BREWING) {
            return RecipeBookTab.BREWING_SEARCH;
        }
        return RecipeBookTab.CRAFTING_SEARCH;
    }

    public void setSelectedTab(RecipeBookType type, RecipeBookTab tab) {
        selectedTab.put(type, tab);
    }
}
