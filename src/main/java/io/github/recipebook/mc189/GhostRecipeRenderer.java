package io.github.recipebook.mc189;

import io.github.recipebook.core.RecipeBookType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;
import org.lwjgl.opengl.GL11;

import java.util.ArrayList;
import java.util.List;

/**
 * 1:1 reproduction of vanilla 1.13's GhostRecipe overlay:
 * - Translucent red background (0x30FF0000) on ghosted ingredient slots and the output slot
 * - Item stack rendered cycling through alternatives (~1s interval)
 * - Subtle translucent white wash (0x80FFFFFF, GL_GREATER depth func) over ghosted items
 * - Full item tooltip when hovering a ghosted empty slot
 */
public class GhostRecipeRenderer {
    public static final class GhostIngredient {
        public final int slotIndex;
        public final int x;
        public final int y;
        public final boolean isOutput;
        public final List<ItemStack> alternatives;

        GhostIngredient(int slotIndex, int x, int y, boolean isOutput, List<ItemStack> alternatives) {
            this.slotIndex = slotIndex;
            this.x = x;
            this.y = y;
            this.isOutput = isOutput;
            this.alternatives = alternatives;
        }

        public ItemStack getDisplayStack(float time) {
            if (alternatives.isEmpty()) {
                return null;
            }
            int idx = (int) (time / 30.0F) % alternatives.size();
            return alternatives.get(Math.abs(idx));
        }
    }

    private RecipeEntry189 recipe;
    private final List<GhostIngredient> ingredients = new ArrayList<GhostIngredient>();
    private float time = 0.0F;

    public void clear() {
        this.recipe = null;
        this.ingredients.clear();
    }

    public RecipeEntry189 getRecipe() {
        return recipe;
    }

    public boolean isVisible() {
        return recipe != null && !ingredients.isEmpty();
    }

    public void setRecipe(RecipeEntry189 recipe, Container container, RecipeBookType type) {
        clear();
        if (recipe == null || container == null) {
            return;
        }
        this.recipe = recipe;

        if (type == RecipeBookType.INVENTORY || type == RecipeBookType.CRAFTING) {
            int gridW = (type == RecipeBookType.INVENTORY) ? 2 : 3;
            int gridH = (type == RecipeBookType.INVENTORY) ? 2 : 3;

            // Output slot is index 0
            addSlot(container, 0, true, java.util.Collections.singletonList(recipe.getOutput()));

            List<List<ItemStack>> list = recipe.getIngredients();
            if (recipe.isShapeless()) {
                int slotIdx = 1;
                for (List<ItemStack> alts : list) {
                    if (alts != null && !alts.isEmpty() && slotIdx <= gridW * gridH) {
                        addSlot(container, slotIdx, false, RecipeCatalog189.expandForDisplay(alts));
                        slotIdx++;
                    }
                }
            } else {
                int w = recipe.getWidth();
                int h = recipe.getHeight();
                for (int r = 0; r < h && r < gridH; r++) {
                    for (int c = 0; c < w && c < gridW; c++) {
                        int idx = r * w + c;
                        if (idx < list.size()) {
                            List<ItemStack> alts = list.get(idx);
                            if (alts != null && !alts.isEmpty()) {
                                int containerSlot = 1 + r * gridW + c;
                                addSlot(container, containerSlot, false, RecipeCatalog189.expandForDisplay(alts));
                            }
                        }
                    }
                }
            }
        } else if (type == RecipeBookType.FURNACE) {
            // Slot 0 = input, Slot 2 = output
            if (!recipe.getIngredients().isEmpty() && !recipe.getIngredients().get(0).isEmpty()) {
                addSlot(container, 0, false, RecipeCatalog189.expandForDisplay(recipe.getIngredients().get(0)));
            }
            addSlot(container, 2, true, java.util.Collections.singletonList(recipe.getOutput()));
        } else if (type == RecipeBookType.BREWING) {
            // Slot 3 = reagent, Slot 1 = center bottle (shows output preview when complete? Better: input on 0,1,2)
            List<List<ItemStack>> list = recipe.getIngredients();
            if (list.size() >= 1 && !list.get(0).isEmpty()) {
                addSlot(container, 3, false, RecipeCatalog189.expandForDisplay(list.get(0)));
            }
            if (list.size() >= 2 && !list.get(1).isEmpty()) {
                List<ItemStack> bottleAlts = RecipeCatalog189.expandForDisplay(list.get(1));
                addSlot(container, 0, false, bottleAlts);
                addSlot(container, 1, false, bottleAlts);
                addSlot(container, 2, false, bottleAlts);
            }
        }
    }

    private void addSlot(Container container, int slotIndex, boolean isOutput, List<ItemStack> alts) {
        if (slotIndex < 0 || slotIndex >= container.inventorySlots.size() || alts.isEmpty()) {
            return;
        }
        Slot slot = container.getSlot(slotIndex);
        if (slot == null) {
            return;
        }
        ingredients.add(new GhostIngredient(slotIndex, slot.xDisplayPosition, slot.yDisplayPosition, isOutput, alts));
    }

    public void render(Minecraft mc, int guiLeft, int guiTop, boolean renderFullOutputBg, float partialTicks) {
        if (!isVisible()) {
            return;
        }
        if (!GuiScreen.isCtrlKeyDown()) {
            this.time += partialTicks;
        }

        GlStateManager.pushMatrix();
        GlStateManager.disableLighting();
        GlStateManager.disableDepth();

        for (int i = 0; i < ingredients.size(); i++) {
            GhostIngredient gi = ingredients.get(i);
            int sx = guiLeft + gi.x;
            int sy = guiTop + gi.y;

            if (gi.isOutput && renderFullOutputBg) {
                Gui.drawRect(sx - 4, sy - 4, sx + 20, sy + 20, 0x30FF0000);
            } else {
                Gui.drawRect(sx, sy, sx + 16, sy + 16, 0x30FF0000);
            }
        }

        RenderHelper.enableGUIStandardItemLighting();
        GlStateManager.enableDepth();

        for (GhostIngredient gi : ingredients) {
            ItemStack stack = gi.getDisplayStack(time);
            if (stack == null) {
                continue;
            }
            if (stack.getItemDamage() == net.minecraftforge.oredict.OreDictionary.WILDCARD_VALUE) {
                stack = stack.copy();
                stack.setItemDamage(0);
            }
            int sx = guiLeft + gi.x;
            int sy = guiTop + gi.y;

            GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
            mc.getRenderItem().renderItemAndEffectIntoGUI(stack, sx, sy);

            GlStateManager.depthFunc(GL11.GL_GREATER);
            Gui.drawRect(sx, sy, sx + 16, sy + 16, 0x80FFFFFF);
            GlStateManager.depthFunc(GL11.GL_LEQUAL);

            if (gi.isOutput && stack.stackSize > 1) {
                mc.getRenderItem().renderItemOverlays(mc.fontRendererObj, stack, sx, sy);
            }
        }

        RenderHelper.disableStandardItemLighting();
        GlStateManager.enableLighting();
        GlStateManager.popMatrix();
    }

    public ItemStack getHoveredStack(Container container, int guiLeft, int guiTop, int mouseX, int mouseY) {
        if (!isVisible() || container == null) {
            return null;
        }
        for (GhostIngredient gi : ingredients) {
            int sx = guiLeft + gi.x;
            int sy = guiTop + gi.y;
            if (mouseX >= sx && mouseX < sx + 16 && mouseY >= sy && mouseY < sy + 16) {
                Slot slot = (gi.slotIndex >= 0 && gi.slotIndex < container.inventorySlots.size())
                        ? container.getSlot(gi.slotIndex)
                        : null;
                if (slot == null || !slot.getHasStack()) {
                    return gi.getDisplayStack(time);
                }
            }
        }
        return null;
    }
}
