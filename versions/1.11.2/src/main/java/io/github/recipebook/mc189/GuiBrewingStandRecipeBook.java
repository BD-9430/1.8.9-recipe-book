package io.github.recipebook.mc189;

import io.github.recipebook.core.RecipeBookType;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.inventory.GuiBrewingStand;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.IInventory;
import net.minecraft.item.ItemStack;

import java.io.IOException;
import java.util.List;

/**
 * Vanilla GuiBrewingStand with the green Recipe Book.
 * Note: vanilla Minecraft 1.13+ does not include a recipe book in the Brewing Stand GUI.
 */
public class GuiBrewingStandRecipeBook extends GuiBrewingStand {
    private static final int RECIPE_BUTTON_ID = 10;

    private final RecipeBookWidget recipeBook;
    private GreenRecipeButton recipeButton;

    public GuiBrewingStandRecipeBook(InventoryPlayer playerInv, IInventory brewingInv, Container existingContainer) {
        super(playerInv, brewingInv);
        if (existingContainer != null) {
            this.inventorySlots = existingContainer;
        }
        this.recipeBook = new RecipeBookWidget(RecipeBookType.BREWING, this.inventorySlots, RecipeBookMod.STATE);
    }

    @Override
    public void initGui() {
        super.initGui();
        this.recipeBook.init(this.mc, this.width, this.height, this.xSize);
        this.guiLeft = this.recipeBook.getGuiLeft();
        this.recipeButton = new GreenRecipeButton(RECIPE_BUTTON_ID, this.guiLeft + 14, this.height / 2 - 49);
        this.buttonList.add(this.recipeButton);
    }

    @Override
    public void updateScreen() {
        super.updateScreen();
        this.recipeBook.update();
    }

    @Override
    protected void actionPerformed(GuiButton button) throws IOException {
        if (button.id == RECIPE_BUTTON_ID) {
            this.recipeBook.toggleVisibility(this.xSize);
            this.guiLeft = this.recipeBook.getGuiLeft();
            this.recipeButton.setPosition(this.guiLeft + 14, this.height / 2 - 49);
            return;
        }
        super.actionPerformed(button);
    }

    @Override
    protected void drawGuiContainerBackgroundLayer(float partialTicks, int mouseX, int mouseY) {
        int dx = this.guiLeft - (this.width - this.xSize) / 2;
        if (dx == 0) {
            super.drawGuiContainerBackgroundLayer(partialTicks, mouseX, mouseY);
            return;
        }
        GlStateManager.pushMatrix();
        GlStateManager.translate(dx, 0.0F, 0.0F);
        super.drawGuiContainerBackgroundLayer(partialTicks, mouseX - dx, mouseY);
        GlStateManager.popMatrix();
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        super.drawScreen(mouseX, mouseY, partialTicks);

        this.recipeBook.getGhostRecipe().render(this.mc, this.guiLeft, this.guiTop, false, partialTicks);
        this.recipeBook.render(mouseX, mouseY, partialTicks);

        List<String> tip = this.recipeBook.getHoveredTooltip(this, mouseX, mouseY);
        if (tip != null && !tip.isEmpty()) {
            this.drawHoveringText(tip, mouseX, mouseY);
        } else {
            ItemStack ghost = this.recipeBook.getGhostRecipe().getHoveredStack(this.inventorySlots, this.guiLeft, this.guiTop, mouseX, mouseY);
            if (ghost != null && !ghost.isEmpty()) {
                this.renderToolTip(ghost, mouseX, mouseY);
            }
        }
    }

    @Override
    protected void mouseClicked(int mouseX, int mouseY, int mouseButton) throws IOException {
        if (this.recipeBook.mouseClicked(mouseX, mouseY, mouseButton)) {
            return;
        }
        super.mouseClicked(mouseX, mouseY, mouseButton);
        this.recipeBook.refreshIfNeeded(true);
    }

    @Override
    protected void keyTyped(char typedChar, int keyCode) throws IOException {
        if (this.recipeBook.keyTyped(typedChar, keyCode)) {
            return;
        }
        super.keyTyped(typedChar, keyCode);
    }
}
