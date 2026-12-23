package io.github.recipebook.mc189;

import io.github.recipebook.core.RecipeBookType;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.inventory.GuiInventory;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;

import java.io.IOException;
import java.util.List;

/**
 * Vanilla GuiInventory with the 1:1 green Recipe Book (2x2 crafting grid).
 */
public class GuiInventoryRecipeBook extends GuiInventory {
    private static final int RECIPE_BUTTON_ID = 10;

    private final RecipeBookWidget recipeBook;
    private GreenRecipeButton recipeButton;

    public GuiInventoryRecipeBook(EntityPlayer player) {
        super(player);
        this.recipeBook = new RecipeBookWidget(RecipeBookType.INVENTORY, this.inventorySlots, RecipeBookMod.STATE);
    }

    @Override
    public void initGui() {
        super.initGui();
        this.recipeBook.init(this.mc, this.width, this.height, this.xSize);
        if (this.recipeBook.isVisible()) {
            this.guiLeft = this.recipeBook.getGuiLeft();
        }
        this.recipeButton = new GreenRecipeButton(RECIPE_BUTTON_ID, this.guiLeft + 104, this.height / 2 - 22);
        this.buttonList.add(this.recipeButton);
    }

    @Override
    protected void updateActivePotionEffects() {
        super.updateActivePotionEffects();
        if (this.recipeBook != null && this.recipeBook.isVisible()) {
            this.guiLeft = this.recipeBook.getGuiLeft();
        }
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
            this.recipeButton.setPosition(this.guiLeft + 104, this.height / 2 - 22);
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
        if (this.recipeBook.isVisible()) {
            this.guiLeft = this.recipeBook.getGuiLeft();
            this.recipeButton.setPosition(this.guiLeft + 104, this.height / 2 - 22);
        }

        super.drawScreen(mouseX, mouseY, partialTicks);

        this.recipeBook.getGhostRecipe().render(this.mc, this.guiLeft, this.guiTop, true, partialTicks);
        this.recipeBook.render(mouseX, mouseY, partialTicks);

        List<String> tip = this.recipeBook.getHoveredTooltip(this, mouseX, mouseY);
        if (tip != null && !tip.isEmpty()) {
            this.drawHoveringText(tip, mouseX, mouseY);
        } else {
            ItemStack ghost = this.recipeBook.getGhostRecipe().getHoveredStack(this.inventorySlots, this.guiLeft, this.guiTop, mouseX, mouseY);
            if (ghost != null) {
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
