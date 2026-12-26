package io.github.recipebook.mc189;

import io.github.recipebook.core.RecipeBookType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;

import java.util.ArrayList;
import java.util.List;

/**
 * Places recipe ingredients into the container using vanilla windowClick packets.
 * Works identically in Singleplayer and on vanilla 1.8.9 Multiplayer servers with no server-side mod.
 */
public final class SlotPlacer189 {
    private SlotPlacer189() {
    }

    public static void placeRecipe(Minecraft mc, Container container, RecipeBookType type, RecipeEntry189 recipe, boolean placeAll) {
        EntityPlayerSP player = mc.player;
        if (player == null || container == null || recipe == null) {
            return;
        }
        // Cannot automate cleanly while holding an item on cursor; try to put it back first.
        if (player.inventory.getItemStack() != ItemStack.EMPTY && !mc.player.inventory.getItemStack().isEmpty()) {
            if (!returnCursorToInventory(mc, container, getPlayerInvStart(type))) {
                return;
            }
        }

        int invStart = getPlayerInvStart(type);
        int invEnd = container.inventorySlots.size();

        if (type == RecipeBookType.INVENTORY || type == RecipeBookType.CRAFTING) {
            placeCraftingRecipe(mc, container, type, recipe, placeAll, invStart, invEnd);
        } else if (type == RecipeBookType.FURNACE) {
            placeFurnaceRecipe(mc, container, recipe, placeAll, invStart, invEnd);
        } else if (type == RecipeBookType.BREWING) {
            placeBrewingRecipe(mc, container, recipe, placeAll, invStart, invEnd);
        }
    }

    public static int getPlayerInvStart(RecipeBookType type) {
        switch (type) {
            case INVENTORY:
                return 9;
            case CRAFTING:
                return 10;
            case FURNACE:
                return 3;
            case BREWING:
                return 5;
            default:
                return 9;
        }
    }

    public static List<ItemStack> collectAvailableStacks(Container container, RecipeBookType type) {
        List<ItemStack> stacks = new ArrayList<ItemStack>();
        int invStart = getPlayerInvStart(type);
        int invEnd = container.inventorySlots.size();

        // Include items currently in the input grid / slots
        if (type == RecipeBookType.INVENTORY) {
            addSlotStack(stacks, container, 1, 5);
        } else if (type == RecipeBookType.CRAFTING) {
            addSlotStack(stacks, container, 1, 10);
        } else if (type == RecipeBookType.FURNACE) {
            addSlotStack(stacks, container, 0, 1);
        } else if (type == RecipeBookType.BREWING) {
            addSlotStack(stacks, container, 0, 4);
        }

        // Include player inventory + hotbar
        addSlotStack(stacks, container, invStart, invEnd);
        return stacks;
    }

    private static void addSlotStack(List<ItemStack> out, Container container, int start, int end) {
        for (int i = start; i < end && i < container.inventorySlots.size(); i++) {
            Slot slot = container.getSlot(i);
            if (slot != null && slot.getHasStack()) {
                ItemStack s = slot.getStack();
                if (s != null && s.getCount() > 0) {
                    out.add(s.copy());
                }
            }
        }
    }

    private static void placeCraftingRecipe(
            Minecraft mc,
            Container container,
            RecipeBookType type,
            RecipeEntry189 recipe,
            boolean placeAll,
            int invStart,
            int invEnd) {
        int gridW = (type == RecipeBookType.INVENTORY) ? 2 : 3;
        int gridH = (type == RecipeBookType.INVENTORY) ? 2 : 3;
        int gridEnd = 1 + gridW * gridH;

        // Build target ingredient list for each grid slot index (1..gridW*gridH)
        int gridSize = gridW * gridH;
        @SuppressWarnings("unchecked")
        List<ItemStack>[] targets = new List[gridSize];
        List<List<ItemStack>> list = recipe.getIngredients();

        if (recipe.isShapeless()) {
            int pos = 0;
            for (List<ItemStack> alts : list) {
                if (alts != null && !alts.isEmpty() && pos < gridSize) {
                    targets[pos++] = alts;
                }
            }
        } else {
            int w = recipe.getWidth();
            int h = recipe.getHeight();
            for (int r = 0; r < h && r < gridH; r++) {
                for (int c = 0; c < w && c < gridW; c++) {
                    int idx = r * w + c;
                    if (idx < list.size() && list.get(idx) != null && !list.get(idx).isEmpty()) {
                        targets[r * gridW + c] = list.get(idx);
                    }
                }
            }
        }

        // Check if current grid already matches this recipe (for additive clicking like 1.13!)
        boolean gridMatches = true;
        boolean gridEmpty = true;
        for (int i = 0; i < gridSize; i++) {
            ItemStack inSlot = container.getSlot(1 + i).getStack();
            if (!inSlot.isEmpty()) {
                gridEmpty = false;
                if (targets[i] == null || !RecipeMatcher189.stackMatchesIngredient(inSlot, targets[i])) {
                    gridMatches = false;
                    break;
                }
            } else if (targets[i] != null) {
                gridMatches = false;
            }
        }

        // Clear incompatible grid items first
        if (!gridEmpty && !gridMatches) {
            for (int i = 1; i < gridEnd; i++) {
                if (container.getSlot(i).getHasStack()) {
                    shiftClick(mc, container, i);
                }
            }
            // If grid still has items (inventory full), stop cleanly
            for (int i = 1; i < gridEnd; i++) {
                if (container.getSlot(i).getHasStack()) {
                    return;
                }
            }
        }

        int iterations = placeAll ? 64 : 1;
        for (int iter = 0; iter < iterations; iter++) {
            // Verify we can place at least one more item into every target slot
            boolean canPlaceMore = true;
            for (int i = 0; i < gridSize; i++) {
                if (targets[i] == null) {
                    continue;
                }
                ItemStack existing = container.getSlot(1 + i).getStack();
                if (!existing.isEmpty() && existing.getCount() >= existing.getMaxStackSize()) {
                    canPlaceMore = false;
                    break;
                }
                if (findMatchingSlot(container, invStart, invEnd, targets[i], existing) == -1) {
                    canPlaceMore = false;
                    break;
                }
            }
            if (!canPlaceMore) {
                break;
            }

            for (int i = 0; i < gridSize; i++) {
                if (targets[i] == null) {
                    continue;
                }
                int targetSlot = 1 + i;
                ItemStack existing = container.getSlot(targetSlot).getStack();
                int srcSlot = findMatchingSlot(container, invStart, invEnd, targets[i], existing);
                if (srcSlot == -1) {
                    return;
                }
                placeOneFromSlot(mc, container, srcSlot, targetSlot);
            }
        }
    }

    private static void placeFurnaceRecipe(
            Minecraft mc,
            Container container,
            RecipeEntry189 recipe,
            boolean placeAll,
            int invStart,
            int invEnd) {
        if (recipe.getIngredients().isEmpty() || recipe.getIngredients().get(0).isEmpty()) {
            return;
        }
        List<ItemStack> inputAlts = recipe.getIngredients().get(0);
        int inputSlot = 0;
        ItemStack current = container.getSlot(inputSlot).getStack();

        if (current != null && !RecipeMatcher189.stackMatchesIngredient(current, inputAlts)) {
            shiftClick(mc, container, inputSlot);
            if (container.getSlot(inputSlot).getHasStack()) {
                return;
            }
            current = ItemStack.EMPTY;
        }

        if (placeAll) {
            int guard = 0;
            while (guard++ < 64) {
                current = container.getSlot(inputSlot).getStack();
                if (current != null && current.getCount() >= current.getMaxStackSize()) {
                    break;
                }
                int src = findMatchingSlot(container, invStart, invEnd, inputAlts, current);
                if (src == -1) {
                    break;
                }
                moveAllPossible(mc, container, src, inputSlot);
            }
        } else {
            int src = findMatchingSlot(container, invStart, invEnd, inputAlts, current);
            if (src != -1) {
                placeOneFromSlot(mc, container, src, inputSlot);
            }
        }
    }

    private static void placeBrewingRecipe(
            Minecraft mc,
            Container container,
            RecipeEntry189 recipe,
            boolean placeAll,
            int invStart,
            int invEnd) {
        List<List<ItemStack>> list = recipe.getIngredients();
        if (list.size() < 2) {
            return;
        }
        List<ItemStack> reagentAlts = list.get(0);
        List<ItemStack> bottleAlts = list.get(1);

        // Place reagent into slot 3
        int reagentSlot = 3;
        ItemStack curReagent = container.getSlot(reagentSlot).getStack();
        if (!curReagent.isEmpty() && !RecipeMatcher189.stackMatchesIngredient(curReagent, reagentAlts)) {
            shiftClick(mc, container, reagentSlot);
            curReagent = container.getSlot(reagentSlot).getStack();
        }
        if (curReagent.isEmpty() || RecipeMatcher189.stackMatchesIngredient(curReagent, reagentAlts)) {
            if (placeAll) {
                int guard = 0;
                while (guard++ < 64) {
                    curReagent = container.getSlot(reagentSlot).getStack();
                    if (!curReagent.isEmpty() && curReagent.getCount() >= curReagent.getMaxStackSize()) {
                        break;
                    }
                    int src = findMatchingSlot(container, invStart, invEnd, reagentAlts, curReagent);
                    if (src == -1) {
                        break;
                    }
                    moveAllPossible(mc, container, src, reagentSlot);
                }
            } else if (curReagent.isEmpty() || curReagent.getCount() < curReagent.getMaxStackSize()) {
                int src = findMatchingSlot(container, invStart, invEnd, reagentAlts, curReagent);
                if (src != -1) {
                    placeOneFromSlot(mc, container, src, reagentSlot);
                }
            }
        }

        // Place matching potion bottles into slots 0..2 (up to 3 if Shift+click, or 1 if normal click)
        int maxBottles = placeAll ? 3 : 1;
        int placed = 0;
        for (int bSlot = 0; bSlot < 3 && placed < maxBottles; bSlot++) {
            ItemStack cur = container.getSlot(bSlot).getStack();
            if (!cur.isEmpty()) {
                continue;
            }
            int src = findMatchingSlot(container, invStart, invEnd, bottleAlts, ItemStack.EMPTY);
            if (src == -1) {
                break;
            }
            placeOneFromSlot(mc, container, src, bSlot);
            placed++;
        }
    }

    private static int findMatchingSlot(Container container, int start, int end, List<ItemStack> alts, ItemStack mustMergeWith) {
        for (int i = start; i < end && i < container.inventorySlots.size(); i++) {
            Slot slot = container.getSlot(i);
            if (slot == null || !slot.getHasStack()) {
                continue;
            }
            ItemStack stack = slot.getStack();
            if (!RecipeMatcher189.stackMatchesIngredient(stack, alts)) {
                continue;
            }
            if (!mustMergeWith.isEmpty() && !canStackMerge(mustMergeWith, stack)) {
                continue;
            }
            return i;
        }
        return -1;
    }

    private static boolean canStackMerge(ItemStack a, ItemStack b) {
        if (a.isEmpty() || b.isEmpty()) {
            return true;
        }
        if (a.getItem() != b.getItem() || a.getMetadata() != b.getMetadata()) {
            return false;
        }
        return ItemStack.areItemStackTagsEqual(a, b);
    }

    private static void placeOneFromSlot(Minecraft mc, Container container, int srcSlot, int destSlot) {
        int winId = container.windowId;
        // Left click src (pick up stack), right click dest (place 1), left click src (put remainder back)
        mc.playerController.windowClick(winId, srcSlot, 0, net.minecraft.inventory.ClickType.PICKUP, mc.player);
        mc.playerController.windowClick(winId, destSlot, 1, net.minecraft.inventory.ClickType.PICKUP, mc.player);
        if (!mc.player.inventory.getItemStack().isEmpty()) {
            mc.playerController.windowClick(winId, srcSlot, 0, net.minecraft.inventory.ClickType.PICKUP, mc.player);
        }
    }

    private static void moveAllPossible(Minecraft mc, Container container, int srcSlot, int destSlot) {
        int winId = container.windowId;
        mc.playerController.windowClick(winId, srcSlot, 0, net.minecraft.inventory.ClickType.PICKUP, mc.player);
        mc.playerController.windowClick(winId, destSlot, 0, net.minecraft.inventory.ClickType.PICKUP, mc.player);
        if (!mc.player.inventory.getItemStack().isEmpty()) {
            mc.playerController.windowClick(winId, srcSlot, 0, net.minecraft.inventory.ClickType.PICKUP, mc.player);
        }
    }

    private static void shiftClick(Minecraft mc, Container container, int slotIndex) {
        mc.playerController.windowClick(container.windowId, slotIndex, 0, net.minecraft.inventory.ClickType.QUICK_MOVE, mc.player);
    }

    private static boolean returnCursorToInventory(Minecraft mc, Container container, int invStart) {
        int winId = container.windowId;
        for (int i = invStart; i < container.inventorySlots.size(); i++) {
            Slot s = container.getSlot(i);
            ItemStack held = mc.player.inventory.getItemStack();
            if (held.isEmpty()) {
                return true;
            }
            if (!s.getHasStack() || (canStackMerge(s.getStack(), held) && s.getStack().getCount() < s.getStack().getMaxStackSize())) {
                mc.playerController.windowClick(winId, i, 0, net.minecraft.inventory.ClickType.PICKUP, mc.player);
            }
        }
        return mc.player.inventory.getItemStack().isEmpty();
    }
}
