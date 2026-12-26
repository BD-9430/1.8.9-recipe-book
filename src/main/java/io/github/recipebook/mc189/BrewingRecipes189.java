package io.github.recipebook.mc189;

import io.github.recipebook.core.RecipeBookTab;
import io.github.recipebook.core.RecipeBookType;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemPotion;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.PotionHelper;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Deque;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public final class BrewingRecipes189 {
    private BrewingRecipes189() {
    }

    private static final class Reagent {
        final ItemStack stack;
        final String effect;
        final boolean isModifier;

        Reagent(Item item, int meta, boolean isModifier) {
            this.stack = new ItemStack(item, 1, meta);
            this.effect = item.getPotionEffect(this.stack);
            this.isModifier = isModifier;
        }
    }

    public static List<RecipeEntry189> buildRecipes() {
        List<RecipeEntry189> out = new ArrayList<RecipeEntry189>();
        List<Reagent> reagents = new ArrayList<Reagent>();

        reagents.add(new Reagent(Items.nether_wart, 0, false));
        reagents.add(new Reagent(Items.sugar, 0, false));
        reagents.add(new Reagent(Items.rabbit_foot, 0, false));
        reagents.add(new Reagent(Items.blaze_powder, 0, false));
        reagents.add(new Reagent(Items.speckled_melon, 0, false));
        reagents.add(new Reagent(Items.spider_eye, 0, false));
        reagents.add(new Reagent(Items.ghast_tear, 0, false));
        reagents.add(new Reagent(Items.magma_cream, 0, false));
        reagents.add(new Reagent(Items.golden_carrot, 0, false));
        reagents.add(new Reagent(Items.fish, 3, false)); // Pufferfish
        reagents.add(new Reagent(Items.fermented_spider_eye, 0, true));
        reagents.add(new Reagent(Items.redstone, 0, true));
        reagents.add(new Reagent(Items.glowstone_dust, 0, true));
        reagents.add(new Reagent(Items.gunpowder, 0, true));

        Set<Integer> visited = new HashSet<Integer>();
        Deque<Integer> queue = new ArrayDeque<Integer>();
        Set<String> seenEdges = new HashSet<String>();

        visited.add(Integer.valueOf(0));
        queue.add(Integer.valueOf(0));

        while (!queue.isEmpty() && visited.size() < 256) {
            int inputMeta = queue.poll().intValue();
            ItemStack inputPotion = new ItemStack(Items.potionitem, 1, inputMeta);
            boolean inputIsSplash = ItemPotion.isSplash(inputMeta);

            for (Reagent reagent : reagents) {
                if (reagent.effect == null || reagent.effect.isEmpty()) {
                    continue;
                }
                if (inputIsSplash && reagent.stack.getItem() == Items.gunpowder) {
                    continue;
                }

                int resultMeta = PotionHelper.applyIngredient(inputMeta, reagent.effect);
                if (resultMeta == inputMeta) {
                    continue;
                }

                boolean resultIsSplash = ItemPotion.isSplash(resultMeta);
                if (inputMeta != 0 && !ItemPotion.isSplash(resultMeta) && inputIsSplash) {
                    continue;
                }

                int prefixIn = PotionHelper.getPotionPrefixIndex(inputMeta);
                int prefixOut = PotionHelper.getPotionPrefixIndex(resultMeta);
                List<?> effIn = PotionHelper.getPotionEffects(inputMeta, false);
                List<?> effOut = PotionHelper.getPotionEffects(resultMeta, false);
                if (effIn == null && effOut == null && prefixIn == prefixOut && inputIsSplash == resultIsSplash) {
                    continue;
                }

                if (effOut == null || effOut.isEmpty()) {
                    if (inputMeta != 0) {
                        continue;
                    }
                    if (resultMeta != 16 && resultMeta != 32 && resultMeta != 64 && resultMeta != 8192) {
                        continue;
                    }
                }

                String edgeKey = inputMeta + ":" + Item.getIdFromItem(reagent.stack.getItem()) + ":" + reagent.stack.getItemDamage() + "->" + resultMeta;
                if (!seenEdges.add(edgeKey)) {
                    continue;
                }

                ItemStack outputPotion = new ItemStack(Items.potionitem, 1, resultMeta);
                RecipeBookTab tab;
                if (resultIsSplash) {
                    tab = RecipeBookTab.BREWING_SPLASH;
                } else if (reagent.isModifier) {
                    tab = RecipeBookTab.BREWING_MODIFIERS;
                } else {
                    tab = RecipeBookTab.BREWING_POTIONS;
                }

                List<List<ItemStack>> ingredients = new ArrayList<List<ItemStack>>(2);
                ingredients.add(Collections.singletonList(reagent.stack.copy()));
                ingredients.add(Collections.singletonList(inputPotion.copy()));

                String groupKey = "brew:" + resultMeta + ":" + Item.getIdFromItem(reagent.stack.getItem());
                out.add(new RecipeEntry189(
                        RecipeBookType.BREWING,
                        tab,
                        outputPotion,
                        1,
                        2,
                        false,
                        ingredients,
                        groupKey
                ));

                if (visited.add(Integer.valueOf(resultMeta))) {
                    queue.add(Integer.valueOf(resultMeta));
                }
            }
        }

        return out;
    }
}
