package io.github.recipebook.mc189;

import io.github.recipebook.core.RecipeBookTab;
import io.github.recipebook.core.RecipeBookType;
import net.minecraft.init.Items;
import net.minecraft.init.PotionTypes;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.PotionHelper;
import net.minecraft.potion.PotionType;
import net.minecraft.potion.PotionUtils;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Deque;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Generates all valid vanilla 1.9+/1.10.x brewing recipes using {@link PotionHelper#doReaction}.
 */
public final class BrewingRecipes189 {
    private BrewingRecipes189() {
    }

    private static final class Reagent {
        final ItemStack stack;
        final boolean isModifier;

        Reagent(Item item, int meta, boolean isModifier) {
            this.stack = new ItemStack(item, 1, meta);
            this.isModifier = isModifier;
        }
    }

    public static List<RecipeEntry189> buildRecipes() {
        List<RecipeEntry189> out = new ArrayList<RecipeEntry189>();
        List<Reagent> reagents = new ArrayList<Reagent>();

        reagents.add(new Reagent(Items.NETHER_WART, 0, false));
        reagents.add(new Reagent(Items.SUGAR, 0, false));
        reagents.add(new Reagent(Items.RABBIT_FOOT, 0, false));
        reagents.add(new Reagent(Items.BLAZE_POWDER, 0, false));
        reagents.add(new Reagent(Items.SPECKLED_MELON, 0, false));
        reagents.add(new Reagent(Items.SPIDER_EYE, 0, false));
        reagents.add(new Reagent(Items.GHAST_TEAR, 0, false));
        reagents.add(new Reagent(Items.MAGMA_CREAM, 0, false));
        reagents.add(new Reagent(Items.GOLDEN_CARROT, 0, false));
        reagents.add(new Reagent(Items.FISH, 3, false));
        reagents.add(new Reagent(Items.FERMENTED_SPIDER_EYE, 0, true));
        reagents.add(new Reagent(Items.REDSTONE, 0, true));
        reagents.add(new Reagent(Items.GLOWSTONE_DUST, 0, true));
        reagents.add(new Reagent(Items.GUNPOWDER, 0, true));
        reagents.add(new Reagent(Items.DRAGON_BREATH, 0, true));

        Set<String> visited = new HashSet<String>();
        Set<String> seenEdges = new HashSet<String>();
        Deque<ItemStack> queue = new ArrayDeque<ItemStack>();

        ItemStack water = PotionUtils.addPotionToItemStack(new ItemStack(Items.POTIONITEM), PotionTypes.WATER);
        visited.add(stackKey(water));
        queue.add(water);

        while (!queue.isEmpty() && visited.size() < 256) {
            ItemStack input = queue.poll();
            String inKey = stackKey(input);

            for (Reagent reagent : reagents) {
                if (!PotionHelper.hasConversions(input, reagent.stack)) {
                    continue;
                }
                ItemStack result = PotionHelper.doReaction(reagent.stack, input.copy());
                if (result == null || result.getItem() == null) {
                    continue;
                }
                String resKey = stackKey(result);
                if (resKey.equals(inKey)) {
                    continue;
                }
                String edgeKey = inKey + "+" + Item.getIdFromItem(reagent.stack.getItem()) + ":" + reagent.stack.getMetadata() + "->" + resKey;
                if (!seenEdges.add(edgeKey)) {
                    continue;
                }

                RecipeBookTab tab;
                if (result.getItem() == Items.SPLASH_POTION || result.getItem() == Items.LINGERING_POTION) {
                    tab = RecipeBookTab.BREWING_SPLASH;
                } else if (reagent.isModifier) {
                    tab = RecipeBookTab.BREWING_MODIFIERS;
                } else {
                    tab = RecipeBookTab.BREWING_POTIONS;
                }

                List<List<ItemStack>> ingredients = new ArrayList<List<ItemStack>>(2);
                ingredients.add(Collections.singletonList(reagent.stack.copy()));
                ingredients.add(Collections.singletonList(input.copy()));

                out.add(new RecipeEntry189(
                        RecipeBookType.BREWING,
                        tab,
                        result.copy(),
                        1,
                        2,
                        false,
                        ingredients,
                        "brew:" + resKey + ":" + Item.getIdFromItem(reagent.stack.getItem())
                ));

                if (visited.add(resKey)) {
                    queue.add(result.copy());
                }
            }
        }

        return out;
    }

    private static String stackKey(ItemStack s) {
        PotionType pt = PotionUtils.getPotionFromItem(s);
        String name = (pt != null && pt.getRegistryName() != null) ? pt.getRegistryName().toString() : "none";
        return Item.getIdFromItem(s.getItem()) + ":" + name;
    }
}
