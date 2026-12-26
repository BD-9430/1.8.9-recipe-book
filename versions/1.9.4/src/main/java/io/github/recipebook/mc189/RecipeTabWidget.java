package io.github.recipebook.mc189;

import io.github.recipebook.core.RecipeBookTab;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;

/**
 * 1:1 reproduction of vanilla 1.13's GuiButtonRecipeTab on the left edge of the Recipe Book.
 */
public class RecipeTabWidget extends Gui {
    public final RecipeBookTab tab;
    public int x;
    public int y;
    public final int width = 35;
    public final int height = 27;
    public boolean active;
    public boolean visible = true;

    private final ItemStack iconPrimary;
    private final ItemStack iconSecondary;

    public RecipeTabWidget(RecipeBookTab tab) {
        this.tab = tab;
        ItemStack[] icons = getIcons(tab);
        this.iconPrimary = icons[0];
        this.iconSecondary = icons[1];
    }

    public boolean isMouseOver(int mouseX, int mouseY) {
        return visible && mouseX >= x && mouseX < x + width && mouseY >= y && mouseY < y + height;
    }

    public void draw(Minecraft mc, int mouseX, int mouseY) {
        if (!visible) {
            return;
        }
        GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
        GlStateManager.disableLighting();
        mc.getTextureManager().bindTexture(RecipeBookTextures.RECIPE_BOOK);

        int drawX = this.x;
        int u = 153;
        int v = 2;
        if (this.active) {
            u = 188;
            drawX -= 2;
        }

        GlStateManager.enableDepth();
        this.drawTexturedModalRect(drawX, this.y, u, v, this.width, this.height);

        RenderHelper.enableGUIStandardItemLighting();
        int offset = this.active ? -2 : 0;
        if (this.iconSecondary != null) {
            mc.getRenderItem().renderItemAndEffectIntoGUI(this.iconPrimary, drawX + 3 + offset, this.y + 5);
            mc.getRenderItem().renderItemAndEffectIntoGUI(this.iconSecondary, drawX + 14 + offset, this.y + 5);
        } else {
            mc.getRenderItem().renderItemAndEffectIntoGUI(this.iconPrimary, drawX + 9 + offset, this.y + 5);
        }
        RenderHelper.disableStandardItemLighting();
        GlStateManager.disableLighting();
    }

    private static ItemStack[] getIcons(RecipeBookTab tab) {
        switch (tab) {
            case CRAFTING_SEARCH:
            case FURNACE_SEARCH:
            case BREWING_SEARCH:
                return new ItemStack[]{new ItemStack(Items.COMPASS), null};
            case CRAFTING_EQUIPMENT:
                return new ItemStack[]{new ItemStack(Items.IRON_AXE), new ItemStack(Items.GOLDEN_SWORD)};
            case CRAFTING_BUILDING_BLOCKS:
                return new ItemStack[]{new ItemStack(Blocks.BRICK_BLOCK), null};
            case CRAFTING_MISC:
                return new ItemStack[]{new ItemStack(Items.LAVA_BUCKET), new ItemStack(Items.APPLE)};
            case CRAFTING_REDSTONE:
                return new ItemStack[]{new ItemStack(Items.REDSTONE), null};
            case FURNACE_FOOD:
                return new ItemStack[]{new ItemStack(Items.PORKCHOP), null};
            case FURNACE_BLOCKS:
                return new ItemStack[]{new ItemStack(Blocks.IRON_ORE), null};
            case FURNACE_MISC:
                return new ItemStack[]{new ItemStack(Items.LAVA_BUCKET), null};
            case BREWING_POTIONS:
                return new ItemStack[]{net.minecraft.potion.PotionUtils.addPotionToItemStack(new ItemStack(Items.POTIONITEM), net.minecraft.init.PotionTypes.REGENERATION), null};
            case BREWING_SPLASH:
                return new ItemStack[]{net.minecraft.potion.PotionUtils.addPotionToItemStack(new ItemStack(Items.SPLASH_POTION), net.minecraft.init.PotionTypes.REGENERATION), null};
            case BREWING_MODIFIERS:
                return new ItemStack[]{new ItemStack(Items.REDSTONE), new ItemStack(Items.GLOWSTONE_DUST)};
            default:
                return new ItemStack[]{new ItemStack(Items.COMPASS), null};
        }
    }
}
