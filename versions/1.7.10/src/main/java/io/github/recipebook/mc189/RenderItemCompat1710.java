package io.github.recipebook.mc189;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.renderer.entity.RenderItem;
import net.minecraft.item.ItemStack;

/**
 * Item rendering helper wrapping Minecraft 1.7.10's RenderItem API.
 */
public final class RenderItemCompat1710 {
    private static final RenderItem RENDER_ITEM = new RenderItem();

    private RenderItemCompat1710() {
    }

    public static void renderItemIntoGUI(Minecraft mc, ItemStack stack, int x, int y) {
        RENDER_ITEM.renderItemAndEffectIntoGUI(mc.fontRendererObj, mc.getTextureManager(), stack, x, y);
    }

    public static void renderItemOverlayIntoGUI(Minecraft mc, FontRenderer font, ItemStack stack, int x, int y) {
        RENDER_ITEM.renderItemOverlayIntoGUI(font, mc.getTextureManager(), stack, x, y);
    }
}
