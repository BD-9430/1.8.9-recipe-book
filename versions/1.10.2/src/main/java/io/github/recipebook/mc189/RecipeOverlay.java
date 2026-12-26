package io.github.recipebook.mc189;

import io.github.recipebook.core.RecipeBookType;
import io.github.recipebook.core.RecipeVisibility;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.item.ItemStack;

import java.util.ArrayList;
import java.util.List;

/**
 * 1:1 reproduction of vanilla 1.13's GuiRecipeOverlay (right-click multi-recipe popup).
 */
public class RecipeOverlay extends Gui {
    public static final class OverlayButton {
        public final RecipeEntry189 recipe;
        public final boolean craftable;
        public final int x;
        public final int y;
        public final int size = 24;

        OverlayButton(RecipeEntry189 recipe, boolean craftable, int x, int y) {
            this.recipe = recipe;
            this.craftable = craftable;
            this.x = x;
            this.y = y;
        }

        public boolean isMouseOver(int mouseX, int mouseY) {
            return mouseX >= x && mouseX < x + size && mouseY >= y && mouseY < y + size;
        }
    }

    private boolean visible;
    private int x;
    private int y;
    private int width;
    private int height;
    private RecipeGroup189 group;
    private RecipeBookType type = RecipeBookType.CRAFTING;
    private RecipeEntry189 lastClicked;
    private final List<OverlayButton> buttons = new ArrayList<OverlayButton>();

    public boolean isVisible() {
        return visible;
    }

    public void setVisible(boolean visible) {
        this.visible = visible;
        if (!visible) {
            this.buttons.clear();
            this.group = null;
        }
    }

    public RecipeGroup189 getGroup() {
        return group;
    }

    public RecipeEntry189 getLastClicked() {
        return lastClicked;
    }

    public void init(RecipeGroup189 group, RecipeBookType type, boolean filterActive, int anchorX, int anchorY, int guiLeft, int guiTop, List<ItemStack> available) {
        this.buttons.clear();
        this.group = group;
        this.type = type;
        this.lastClicked = null;

        List<RecipeEntry189> recipes = group.getDisplayList(filterActive);
        if (recipes.isEmpty()) {
            this.visible = false;
            return;
        }

        int count = recipes.size();
        int maxCols = count <= 16 ? 4 : 5;
        int cols = Math.min(count, maxCols);
        int rows = (int) Math.ceil((double) count / (double) maxCols);

        this.width = cols * 25 + 6;
        this.height = rows * 25 + 6;

        // Position centered over the clicked button, clamped near the panel
        this.x = anchorX - 3;
        this.y = anchorY - 3;
        if (this.x + this.width > guiLeft + 147) {
            this.x = Math.max(guiLeft, anchorX + 25 - this.width + 3);
        }
        if (this.y + this.height > guiTop + 166) {
            this.y = Math.max(guiTop, anchorY + 25 - this.height + 3);
        }

        for (int i = 0; i < count; i++) {
            int col = i % maxCols;
            int row = i / maxCols;
            int bx = this.x + 4 + col * 25;
            int by = this.y + 4 + row * 25;
            RecipeEntry189 r = recipes.get(i);
            boolean craftable = (RecipeMatcher189.evaluate(r, available) == RecipeVisibility.CRAFTABLE);
            this.buttons.add(new OverlayButton(r, craftable, bx, by));
        }

        this.visible = true;
    }

    public boolean mouseClicked(int mouseX, int mouseY, int mouseButton) {
        if (!visible || mouseButton != 0) {
            return false;
        }
        for (OverlayButton btn : buttons) {
            if (btn.isMouseOver(mouseX, mouseY)) {
                this.lastClicked = btn.recipe;
                return true;
            }
        }
        return false;
    }

    public boolean isMouseInside(int mouseX, int mouseY) {
        return visible && mouseX >= x && mouseX < x + width && mouseY >= y && mouseY < y + height;
    }

    public ItemStack getHoveredOutput(int mouseX, int mouseY) {
        if (!visible) {
            return null;
        }
        for (OverlayButton btn : buttons) {
            if (btn.isMouseOver(mouseX, mouseY)) {
                return btn.recipe.getOutput();
            }
        }
        return null;
    }

    public void draw(Minecraft mc, int mouseX, int mouseY) {
        if (!visible) {
            return;
        }
        GlStateManager.pushMatrix();
        GlStateManager.translate(0.0F, 0.0F, 300.0F);
        GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
        GlStateManager.disableLighting();

        // 9-slice dark border from recipe_book.png (u=82, v=208, 32x32)
        mc.getTextureManager().bindTexture(RecipeBookTextures.RECIPE_BOOK);
        drawNineSlice(this.x, this.y, this.width, this.height, 82, 208, 32, 32, 4);

        boolean isFurnaceLike = (type == RecipeBookType.FURNACE || type == RecipeBookType.BREWING);

        for (OverlayButton btn : buttons) {
            mc.getTextureManager().bindTexture(RecipeBookTextures.RECIPE_BOOK);
            boolean hovered = btn.isMouseOver(mouseX, mouseY);
            int u = 152 + (btn.craftable ? 0 : 26);
            int v = (isFurnaceLike ? 128 : 78) + (hovered ? 26 : 0);
            this.drawTexturedModalRect(btn.x, btn.y, u, v, 24, 24);

            ItemStack stack = btn.recipe.getOutput();
            if (stack != null) {
                RenderHelper.enableGUIStandardItemLighting();
                GlStateManager.enableDepth();
                mc.getRenderItem().renderItemAndEffectIntoGUI(stack, btn.x + 4, btn.y + 4);
                if (stack.stackSize > 1) {
                    mc.getRenderItem().renderItemOverlays(mc.fontRendererObj, stack, btn.x + 4, btn.y + 4);
                }
                RenderHelper.disableStandardItemLighting();
            }
        }

        GlStateManager.disableLighting();
        GlStateManager.popMatrix();
    }

    private void drawNineSlice(int x, int y, int w, int h, int u, int v, int texW, int texH, int border) {
        int midW = w - border * 2;
        int midH = h - border * 2;
        int innerTexW = texW - border * 2;
        int innerTexH = texH - border * 2;

        // Corners
        this.drawTexturedModalRect(x, y, u, v, border, border);
        this.drawTexturedModalRect(x + w - border, y, u + texW - border, v, border, border);
        this.drawTexturedModalRect(x, y + h - border, u, v + texH - border, border, border);
        this.drawTexturedModalRect(x + w - border, y + h - border, u + texW - border, v + texH - border, border, border);

        // Edges
        for (int dx = 0; dx < midW; dx += innerTexW) {
            int cw = Math.min(innerTexW, midW - dx);
            this.drawTexturedModalRect(x + border + dx, y, u + border, v, cw, border);
            this.drawTexturedModalRect(x + border + dx, y + h - border, u + border, v + texH - border, cw, border);
        }
        for (int dy = 0; dy < midH; dy += innerTexH) {
            int ch = Math.min(innerTexH, midH - dy);
            this.drawTexturedModalRect(x, y + border + dy, u, v + border, border, ch);
            this.drawTexturedModalRect(x + w - border, y + border + dy, u + texW - border, v + border, border, ch);
        }
        // Center
        for (int dy = 0; dy < midH; dy += innerTexH) {
            int ch = Math.min(innerTexH, midH - dy);
            for (int dx = 0; dx < midW; dx += innerTexW) {
                int cw = Math.min(innerTexW, midW - dx);
                this.drawTexturedModalRect(x + border + dx, y + border + dy, u + border, v + border, cw, ch);
            }
        }
    }
}
