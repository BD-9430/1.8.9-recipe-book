package io.github.recipebook.mc189;

import io.github.recipebook.core.RecipeBookState;
import io.github.recipebook.core.RecipeBookTab;
import io.github.recipebook.core.RecipeBookType;
import io.github.recipebook.core.RecipeVisibility;
import net.minecraft.client.Minecraft;
import net.minecraft.client.audio.PositionedSoundRecord;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.GuiTextField;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.resources.I18n;
import net.minecraft.inventory.Container;
import net.minecraft.item.ItemStack;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.input.Keyboard;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

/**
 * 1:1 reproduction of vanilla 1.13's green Recipe Book panel (147x166):
 * - No recipe unlocking / no unlock notifications (all recipes known from start)
 * - Strict visibility: shows only CRAFTABLE or PARTIAL recipes; hides recipes with 0 matching items
 * - Tabs, search bar with hint, filter toggle, 5x4 grid, pagination, right-click overlay,
 *   click/Shift+click placement, and ghost recipe preview
 */
public class RecipeBookWidget extends Gui {
    public static final int PANEL_WIDTH = 147;
    public static final int PANEL_HEIGHT = 166;
    public static final int ITEMS_PER_PAGE = 20;
    public static final int COLS = 5;

    private static final ResourceLocation CLICK_SOUND = new ResourceLocation("gui.button.press");

    private final RecipeBookType bookType;
    private final Container container;
    private final RecipeBookState state;
    private final GhostRecipeRenderer ghostRecipe = new GhostRecipeRenderer();
    private final RecipeOverlay overlay = new RecipeOverlay();
    private final List<RecipeTabWidget> tabs = new ArrayList<RecipeTabWidget>();
    private final List<RecipeButtonWidget> recipeButtons = new ArrayList<RecipeButtonWidget>(ITEMS_PER_PAGE);
    private final List<RecipeGroup189> filteredGroups = new ArrayList<RecipeGroup189>();

    private Minecraft mc;
    private GuiTextField searchField;
    private int screenWidth;
    private int screenHeight;
    private int guiLeft;
    private int guiTop;
    private int currentPage = 0;
    private int totalPages = 1;
    private float time = 0.0F;
    private String lastSearch = "";
    private int lastInventoryHash = Integer.MIN_VALUE;

    private int filterX, filterY;
    private int prevX, prevY;
    private int nextX, nextY;

    public RecipeBookWidget(RecipeBookType bookType, Container container, RecipeBookState state) {
        this.bookType = bookType;
        this.container = container;
        this.state = state;

        for (int i = 0; i < ITEMS_PER_PAGE; i++) {
            recipeButtons.add(new RecipeButtonWidget());
        }
        initTabs();
    }

    private void initTabs() {
        tabs.clear();
        switch (bookType) {
            case INVENTORY:
            case CRAFTING:
                tabs.add(new RecipeTabWidget(RecipeBookTab.CRAFTING_SEARCH));
                tabs.add(new RecipeTabWidget(RecipeBookTab.CRAFTING_EQUIPMENT));
                tabs.add(new RecipeTabWidget(RecipeBookTab.CRAFTING_BUILDING_BLOCKS));
                tabs.add(new RecipeTabWidget(RecipeBookTab.CRAFTING_MISC));
                tabs.add(new RecipeTabWidget(RecipeBookTab.CRAFTING_REDSTONE));
                break;
            case FURNACE:
                tabs.add(new RecipeTabWidget(RecipeBookTab.FURNACE_SEARCH));
                tabs.add(new RecipeTabWidget(RecipeBookTab.FURNACE_FOOD));
                tabs.add(new RecipeTabWidget(RecipeBookTab.FURNACE_BLOCKS));
                tabs.add(new RecipeTabWidget(RecipeBookTab.FURNACE_MISC));
                break;
            case BREWING:
                tabs.add(new RecipeTabWidget(RecipeBookTab.BREWING_SEARCH));
                tabs.add(new RecipeTabWidget(RecipeBookTab.BREWING_POTIONS));
                tabs.add(new RecipeTabWidget(RecipeBookTab.BREWING_SPLASH));
                tabs.add(new RecipeTabWidget(RecipeBookTab.BREWING_MODIFIERS));
                break;
        }
    }

    public void init(Minecraft mc, int screenWidth, int screenHeight, int xSize) {
        this.mc = mc;
        this.screenWidth = screenWidth;
        this.screenHeight = screenHeight;
        this.guiLeft = updateGuiLeft(xSize);
        this.guiTop = (screenHeight - PANEL_HEIGHT) / 2;

        String prevText = (this.searchField != null) ? this.searchField.getText() : this.lastSearch;
        boolean prevFocused = (this.searchField != null) && this.searchField.isFocused();

        int bookLeft = getBookLeft();
        this.searchField = new GuiTextField(0, mc.fontRendererObj, bookLeft + 25, this.guiTop + 14, 80, 10);
        this.searchField.setMaxStringLength(50);
        this.searchField.setEnableBackgroundDrawing(false);
        this.searchField.setVisible(true);
        this.searchField.setTextColor(0xFFFFFF);
        this.searchField.setText(prevText);
        this.searchField.setFocused(prevFocused);

        this.filterX = bookLeft + 110;
        this.filterY = this.guiTop + 12;
        this.prevX = bookLeft + 38;
        this.prevY = this.guiTop + 137;
        this.nextX = bookLeft + 93;
        this.nextY = this.guiTop + 137;

        layoutTabs();
        layoutPageButtons();
        RecipeCatalog189.ensureInitialized();
        this.lastInventoryHash = Integer.MIN_VALUE;
        refreshIfNeeded(true);
    }

    public int updateGuiLeft(int xSize) {
        if (isVisible()) {
            // Exact vanilla 1.13 centering: 177 + (width - xSize - 200) / 2 = (width - xSize) / 2 + 77
            return Math.max(0, Math.min(screenWidth - xSize, (screenWidth - xSize) / 2 + 77));
        }
        return (screenWidth - xSize) / 2;
    }

    public boolean isVisible() {
        return state.isOpen(bookType);
    }

    public void toggleVisibility(int xSize) {
        state.toggleOpen(bookType);
        overlay.setVisible(false);
        if (!isVisible()) {
            ghostRecipe.clear();
            if (searchField != null) {
                searchField.setFocused(false);
            }
        }
        this.guiLeft = updateGuiLeft(xSize);
        if (searchField != null) {
            searchField.xPosition = getBookLeft() + 25;
            searchField.yPosition = this.guiTop + 14;
        }
        this.filterX = getBookLeft() + 110;
        this.prevX = getBookLeft() + 38;
        this.nextX = getBookLeft() + 93;
        layoutTabs();
        layoutPageButtons();
        if (isVisible()) {
            refreshIfNeeded(true);
        }
    }

    public int getGuiLeft() {
        return guiLeft;
    }

    public int getBookLeft() {
        return guiLeft - PANEL_WIDTH - 2;
    }

    public int getBookTop() {
        return guiTop;
    }

    public GhostRecipeRenderer getGhostRecipe() {
        return ghostRecipe;
    }

    public boolean isSearchFocused() {
        return isVisible() && searchField != null && searchField.isFocused();
    }

    public boolean isPointInside(int mouseX, int mouseY) {
        if (!isVisible()) {
            return false;
        }
        if (overlay.isVisible() && overlay.isMouseInside(mouseX, mouseY)) {
            return true;
        }
        int bx = getBookLeft();
        int by = getBookTop();
        if (mouseX >= bx && mouseX < bx + PANEL_WIDTH && mouseY >= by && mouseY < by + PANEL_HEIGHT) {
            return true;
        }
        for (RecipeTabWidget tab : tabs) {
            if (tab.isMouseOver(mouseX, mouseY)) {
                return true;
            }
        }
        return false;
    }

    private void layoutTabs() {
        int tx = getBookLeft() - 30;
        int ty = this.guiTop + 3;
        RecipeBookTab selected = state.getSelectedTab(bookType);
        for (RecipeTabWidget tab : tabs) {
            tab.x = tx;
            tab.y = ty;
            tab.active = (tab.tab == selected);
            ty += 27;
        }
    }

    private void layoutPageButtons() {
        int bx = getBookLeft();
        for (int i = 0; i < ITEMS_PER_PAGE; i++) {
            RecipeButtonWidget btn = recipeButtons.get(i);
            btn.x = bx + 11 + 25 * (i % COLS);
            btn.y = this.guiTop + 31 + 25 * (i / COLS);
        }
    }

    public void update() {
        if (!isVisible() || mc == null) {
            return;
        }
        if (searchField != null) {
            searchField.updateCursorCounter();
        }
        refreshIfNeeded(false);
    }

    private int computeInventoryHash(List<ItemStack> stacks) {
        int h = 1;
        for (ItemStack s : stacks) {
            if (s == null) continue;
            h = 31 * h + System.identityHashCode(s.getItem());
            h = 31 * h + s.getMetadata();
            h = 31 * h + s.stackSize;
        }
        return h;
    }

    public void refreshIfNeeded(boolean force) {
        if (mc == null || container == null) {
            return;
        }
        List<ItemStack> available = SlotPlacer189.collectAvailableStacks(container, bookType);
        int hash = computeInventoryHash(available);
        String currentSearch = (searchField != null) ? searchField.getText() : "";
        boolean searchChanged = !currentSearch.equals(lastSearch);
        if (!force && hash == lastInventoryHash && !searchChanged) {
            return;
        }
        lastInventoryHash = hash;
        lastSearch = currentSearch;

        RecipeBookTab activeTab = state.getSelectedTab(bookType);
        boolean filterActive = state.isFilterActive(bookType);
        List<RecipeGroup189> groups = RecipeCatalog189.getGroups(bookType, activeTab);
        String query = currentSearch.trim().toLowerCase(Locale.ROOT);

        filteredGroups.clear();
        List<RecipeGroup189> craftableFirst = new ArrayList<RecipeGroup189>();
        List<RecipeGroup189> partialSecond = new ArrayList<RecipeGroup189>();

        for (RecipeGroup189 group : groups) {
            group.updateVisibility(available);
            List<RecipeEntry189> display = group.getDisplayList(filterActive);
            if (display.isEmpty()) {
                continue;
            }
            if (!query.isEmpty() && !matchesSearch(display, query)) {
                continue;
            }
            if (group.hasCraftable()) {
                craftableFirst.add(group);
            } else {
                partialSecond.add(group);
            }
        }

        // Exact vanilla 1.13 order: craftable recipes first, then partial/non-craftable
        filteredGroups.addAll(craftableFirst);
        filteredGroups.addAll(partialSecond);

        totalPages = Math.max(1, (int) Math.ceil((double) filteredGroups.size() / (double) ITEMS_PER_PAGE));
        if (currentPage >= totalPages) {
            currentPage = totalPages - 1;
        }
        if (currentPage < 0) {
            currentPage = 0;
        }
        updatePageButtons();
    }

    private boolean matchesSearch(List<RecipeEntry189> recipes, String query) {
        for (RecipeEntry189 r : recipes) {
            ItemStack out = r.getOutput();
            if (out == null) {
                continue;
            }
            String name = out.getDisplayName();
            if (name != null && name.toLowerCase(Locale.ROOT).contains(query)) {
                return true;
            }
            String unloc = out.getUnlocalizedName();
            if (unloc != null && unloc.toLowerCase(Locale.ROOT).contains(query)) {
                return true;
            }
        }
        return false;
    }

    private void updatePageButtons() {
        boolean filterActive = state.isFilterActive(bookType);
        int start = currentPage * ITEMS_PER_PAGE;
        for (int i = 0; i < ITEMS_PER_PAGE; i++) {
            int idx = start + i;
            if (idx < filteredGroups.size()) {
                recipeButtons.get(i).init(filteredGroups.get(idx), filterActive);
            } else {
                recipeButtons.get(i).clear();
            }
        }
    }

    public void render(int mouseX, int mouseY, float partialTicks) {
        if (!isVisible() || mc == null) {
            return;
        }
        if (!GuiScreen.isCtrlKeyDown()) {
            this.time += partialTicks;
        }

        int bx = getBookLeft();
        int by = getBookTop();

        GlStateManager.pushMatrix();
        GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
        GlStateManager.disableLighting();

        // Main panel background
        mc.getTextureManager().bindTexture(RecipeBookTextures.RECIPE_BOOK);
        this.drawTexturedModalRect(bx, by, 1, 1, PANEL_WIDTH, PANEL_HEIGHT);

        // Search box & hint
        if (searchField != null) {
            if (!searchField.isFocused() && searchField.getText().isEmpty()) {
                String hint = I18n.format("gui.recipebook.search_hint");
                mc.fontRendererObj.drawStringWithShadow(TextFormatting.ITALIC + hint, bx + 25, by + 14, 0x999999);
            }
            searchField.drawTextBox();
        }

        // Filter toggle button (26x16)
        mc.getTextureManager().bindTexture(RecipeBookTextures.RECIPE_BOOK);
        boolean filterActive = state.isFilterActive(bookType);
        boolean filterHovered = isMouseInRect(mouseX, mouseY, filterX, filterY, 26, 16);
        int fu = 152 + (filterActive ? 28 : 0);
        int fv = (bookType == RecipeBookType.FURNACE ? 182 : 41) + (filterHovered ? 18 : 0);
        this.drawTexturedModalRect(filterX, filterY, fu, fv, 26, 16);

        // Tabs
        for (RecipeTabWidget tab : tabs) {
            tab.draw(mc, mouseX, mouseY);
        }

        // 5x4 recipe buttons
        for (RecipeButtonWidget btn : recipeButtons) {
            btn.draw(mc, mouseX, mouseY, time);
        }

        // Pagination
        if (totalPages > 1) {
            String pageStr = (currentPage + 1) + "/" + totalPages;
            int sw = mc.fontRendererObj.getStringWidth(pageStr);
            mc.fontRendererObj.drawString(pageStr, bx - sw / 2 + 73, by + 141, 0xFFFFFF);

            mc.getTextureManager().bindTexture(RecipeBookTextures.RECIPE_BOOK);
            if (currentPage > 0) {
                boolean prevHov = isMouseInRect(mouseX, mouseY, prevX, prevY, 12, 17);
                this.drawTexturedModalRect(prevX, prevY, 15, 208 + (prevHov ? 18 : 0), 12, 17);
            }
            if (currentPage < totalPages - 1) {
                boolean nextHov = isMouseInRect(mouseX, mouseY, nextX, nextY, 12, 17);
                this.drawTexturedModalRect(nextX, nextY, 1, 208 + (nextHov ? 18 : 0), 12, 17);
            }
        }

        // Overlay popup
        overlay.draw(mc, mouseX, mouseY);

        GlStateManager.popMatrix();
    }

    public List<String> getHoveredTooltip(GuiScreen screen, int mouseX, int mouseY) {
        if (!isVisible() || mc == null) {
            return null;
        }
        if (overlay.isVisible()) {
            ItemStack hovered = overlay.getHoveredOutput(mouseX, mouseY);
            if (hovered != null) {
                return hovered.getTooltip(mc.thePlayer, mc.gameSettings.advancedItemTooltips);
            }
            return null;
        }

        if (isMouseInRect(mouseX, mouseY, filterX, filterY, 26, 16)) {
            boolean active = state.isFilterActive(bookType);
            String key;
            if (!active) {
                key = "gui.recipebook.toggleRecipes.all";
            } else if (bookType == RecipeBookType.FURNACE) {
                key = "gui.recipebook.toggleRecipes.smeltable";
            } else if (bookType == RecipeBookType.BREWING) {
                key = "gui.recipebook.toggleRecipes.brewable";
            } else {
                key = "gui.recipebook.toggleRecipes.craftable";
            }
            return Collections.singletonList(I18n.format(key));
        }

        for (RecipeButtonWidget btn : recipeButtons) {
            if (btn.isMouseOver(mouseX, mouseY)) {
                RecipeEntry189 current = btn.getCurrentRecipe(time);
                if (current != null && current.getOutput() != null) {
                    List<String> lines = current.getOutput().getTooltip(mc.thePlayer, mc.gameSettings.advancedItemTooltips);
                    if (!btn.isSingleRecipe()) {
                        lines.add(I18n.format("gui.recipebook.moreRecipes"));
                    }
                    return lines;
                }
            }
        }

        return null;
    }

    public boolean mouseClicked(int mouseX, int mouseY, int mouseButton) {
        if (!isVisible() || mc == null) {
            return false;
        }

        // Overlay takes priority when visible
        if (overlay.isVisible()) {
            if (overlay.mouseClicked(mouseX, mouseY, mouseButton)) {
                RecipeEntry189 chosen = overlay.getLastClicked();
                if (chosen != null) {
                    playClick();
                    handleRecipeSelected(chosen, GuiScreen.isShiftKeyDown());
                }
                overlay.setVisible(false);
                return true;
            }
            overlay.setVisible(false);
            return true;
        }

        // Search box focus
        if (searchField != null) {
            searchField.mouseClicked(mouseX, mouseY, mouseButton);
        }

        // Filter toggle
        if (mouseButton == 0 && isMouseInRect(mouseX, mouseY, filterX, filterY, 26, 16)) {
            playClick();
            state.toggleFilter(bookType);
            currentPage = 0;
            refreshIfNeeded(true);
            return true;
        }

        // Pagination buttons
        if (mouseButton == 0 && totalPages > 1) {
            if (currentPage > 0 && isMouseInRect(mouseX, mouseY, prevX, prevY, 12, 17)) {
                playClick();
                currentPage--;
                updatePageButtons();
                return true;
            }
            if (currentPage < totalPages - 1 && isMouseInRect(mouseX, mouseY, nextX, nextY, 12, 17)) {
                playClick();
                currentPage++;
                updatePageButtons();
                return true;
            }
        }

        // Category tabs
        if (mouseButton == 0) {
            for (RecipeTabWidget tab : tabs) {
                if (tab.isMouseOver(mouseX, mouseY)) {
                    if (state.getSelectedTab(bookType) != tab.tab) {
                        playClick();
                        state.setSelectedTab(bookType, tab.tab);
                        currentPage = 0;
                        layoutTabs();
                        refreshIfNeeded(true);
                    }
                    return true;
                }
            }
        }

        // Recipe buttons
        for (RecipeButtonWidget btn : recipeButtons) {
            if (!btn.isMouseOver(mouseX, mouseY)) {
                continue;
            }
            if (mouseButton == 1 && !btn.isSingleRecipe()) {
                playClick();
                List<ItemStack> available = SlotPlacer189.collectAvailableStacks(container, bookType);
                overlay.init(btn.getGroup(), bookType, state.isFilterActive(bookType), btn.x, btn.y, getBookLeft(), getBookTop(), available);
                return true;
            }
            if (mouseButton == 0) {
                RecipeEntry189 selected = btn.getCurrentRecipe(time);
                if (selected != null) {
                    playClick();
                    handleRecipeSelected(selected, GuiScreen.isShiftKeyDown());
                }
                return true;
            }
        }

        return isPointInside(mouseX, mouseY);
    }

    private void handleRecipeSelected(RecipeEntry189 recipe, boolean shiftDown) {
        List<ItemStack> available = SlotPlacer189.collectAvailableStacks(container, bookType);
        RecipeVisibility vis = RecipeMatcher189.evaluate(recipe, available);
        if (vis == RecipeVisibility.CRAFTABLE) {
            ghostRecipe.clear();
            SlotPlacer189.placeRecipe(mc, container, bookType, recipe, shiftDown);
            refreshIfNeeded(true);
        } else {
            // Show ghost recipe preview for non-craftable (partial) recipes!
            ghostRecipe.setRecipe(recipe, container, bookType);
        }
    }

    public boolean keyTyped(char typedChar, int keyCode) {
        if (!isVisible() || searchField == null) {
            return false;
        }
        if (keyCode == Keyboard.KEY_ESCAPE && searchField.isFocused()) {
            searchField.setFocused(false);
            return true;
        }
        if (searchField.isFocused()) {
            if (searchField.textboxKeyTyped(typedChar, keyCode)) {
                currentPage = 0;
                refreshIfNeeded(true);
                return true;
            }
            // Swallow inventory key while typing inside search bar!
            if (keyCode == mc.gameSettings.keyBindInventory.getKeyCode()) {
                return true;
            }
        }
        return false;
    }

    private void playClick() {
        if (mc != null && mc.getSoundHandler() != null) {
            mc.getSoundHandler().playSound(PositionedSoundRecord.getMasterRecord(net.minecraft.init.SoundEvents.UI_BUTTON_CLICK, 1.0F));
        }
    }

    private static boolean isMouseInRect(int mouseX, int mouseY, int x, int y, int w, int h) {
        return mouseX >= x && mouseX < x + w && mouseY >= y && mouseY < y + h;
    }
}
