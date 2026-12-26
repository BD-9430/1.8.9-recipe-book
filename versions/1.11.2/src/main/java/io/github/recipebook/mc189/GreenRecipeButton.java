package io.github.recipebook.mc189;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.renderer.GlStateManager;

/**
 * 1:1 reproduction of the green Recipe Book toggle button (20x18) from recipe_button.png.
 */
public class GreenRecipeButton extends GuiButton {
    public GreenRecipeButton(int buttonId, int x, int y) {
        super(buttonId, x, y, 20, 18, "");
    }

    public void setPosition(int x, int y) {
        this.x = x;
        this.y = y;
    }

    @Override
    public void drawButton(Minecraft mc, int mouseX, int mouseY) {
        if (!this.visible) {
            return;
        }
        this.hovered = mouseX >= this.x && mouseY >= this.y
                && mouseX < this.x + this.width && mouseY < this.y + this.height;

        mc.getTextureManager().bindTexture(RecipeBookTextures.RECIPE_BUTTON);
        GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
        GlStateManager.disableDepth();

        int v = this.hovered ? 19 : 0;
        this.drawTexturedModalRect(this.x, this.y, 0, v, this.width, this.height);

        GlStateManager.enableDepth();
    }
}
