package io.github.recipebook.mc189;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.item.ItemStack;

import java.util.List;

/**
 * 1:1 reproduction of vanilla 1.13's GuiButtonRecipe (25x25 slot inside the 5x4 page grid).
 */
public class RecipeButtonWidget extends Gui {
    public static final int SIZE = 25;

    public int x;
    public int y;
    public boolean visible;
    private RecipeGroup189 group;
    private boolean filterActive;

    public void init(RecipeGroup189 group, boolean filterActive) {
        this.group = group;
        this.filterActive = filterActive;
        this.visible = (group != null && !group.getDisplayList(filterActive).isEmpty());
    }

    public void clear() {
        this.group = null;
        this.visible = false;
    }

    public RecipeGroup189 getGroup() {
        return group;
    }

    public boolean isMouseOver(int mouseX, int mouseY) {
        return visible && group != null && mouseX >= x && mouseX < x + SIZE && mouseY >= y && mouseY < y + SIZE;
    }

    public boolean isSingleRecipe() {
        return group != null && group.getDisplayList(filterActive).size() == 1;
    }

    public boolean hasCraftable() {
        return group != null && group.hasCraftable();
    }

    public RecipeEntry189 getCurrentRecipe(float time) {
        if (group == null) {
            return null;
        }
        List<RecipeEntry189> list = group.getDisplayList(filterActive);
        if (list.isEmpty()) {
            return null;
        }
        int idx = (int) (time / 30.0F) % list.size();
        return list.get(Math.abs(idx));
    }

    public void draw(Minecraft mc, int mouseX, int mouseY, float time) {
        if (!visible || group == null) {
            return;
        }
        RecipeEntry189 current = getCurrentRecipe(time);
        if (current == null) {
            return;
        }

        GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
        GlStateManager.disableLighting();
        mc.getTextureManager().bindTexture(RecipeBookTextures.RECIPE_BOOK);

        int u = 29;
        if (!hasCraftable()) {
            u += 25;
        }
        int v = 206;
        if (isSingleRecipe()) {
            v += 25;
        }

        this.drawTexturedModalRect(this.x, this.y, u, v, SIZE, SIZE);

        ItemStack stack = current.getOutput();
        if (stack != null) {
            RenderHelper.enableGUIStandardItemLighting();
            GlStateManager.enableDepth();
            mc.getRenderItem().renderItemAndEffectIntoGUI(stack, this.x + 4, this.y + 4);
            if (stack.stackSize > 1) {
                mc.getRenderItem().renderItemOverlays(mc.fontRendererObj, stack, this.x + 4, this.y + 4);
            }
            RenderHelper.disableStandardItemLighting();
        }
        GlStateManager.disableLighting();
    }
}
