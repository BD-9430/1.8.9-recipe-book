package io.github.recipebook.mc189;

import io.github.recipebook.core.RecipeVisibility;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraftforge.oredict.OreDictionary;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Matches recipes against available player/container item stacks.
 * Enforces the strict visibility rule:
 * - All required ingredients present -> CRAFTABLE
 * - At least one required ingredient present -> PARTIAL (displayed, non-craftable)
 * - Zero required ingredients present -> HIDDEN (not displayed)
 */
public final class RecipeMatcher189 {
    private RecipeMatcher189() {
    }

    private static final class Bucket {
        final ItemStack sample;
        int count;

        Bucket(ItemStack sample, int count) {
            this.sample = sample;
            this.count = count;
        }
    }

    private static final class ItemKey {
        final Item item;
        final int meta;

        ItemKey(Item item, int meta) {
            this.item = item;
            this.meta = meta;
        }

        @Override
        public boolean equals(Object obj) {
            if (this == obj) return true;
            if (!(obj instanceof ItemKey)) return false;
            ItemKey other = (ItemKey) obj;
            return this.item == other.item && this.meta == other.meta;
        }

        @Override
        public int hashCode() {
            return System.identityHashCode(item) * 31 + meta;
        }
    }

    public static boolean stackMatchesIngredient(ItemStack candidate, List<ItemStack> alternatives) {
        if (candidate == null || candidate.stackSize <= 0 || alternatives == null || alternatives.isEmpty()) {
            return false;
        }
        for (ItemStack alt : alternatives) {
            if (stackMatches(candidate, alt)) {
                return true;
            }
        }
        return false;
    }

    public static boolean stackMatches(ItemStack candidate, ItemStack required) {
        if (candidate == null || required == null) {
            return false;
        }
        if (candidate.getItem() != required.getItem()) {
            return false;
        }
        int reqMeta = required.getItemDamage();
        if (reqMeta != OreDictionary.WILDCARD_VALUE && candidate.getItemDamage() != reqMeta) {
            return false;
        }
        return true;
    }

    public static RecipeVisibility evaluate(RecipeEntry189 recipe, List<ItemStack> available) {
        if (available == null || available.isEmpty()) {
            return RecipeVisibility.HIDDEN;
        }

        // Group available stacks into (item, meta) buckets for fast exact matching.
        Map<ItemKey, Bucket> map = new HashMap<ItemKey, Bucket>();
        for (ItemStack stack : available) {
            if (stack == null || stack.stackSize <= 0 || stack.getItem() == null) {
                continue;
            }
            ItemKey key = new ItemKey(stack.getItem(), stack.getItemDamage());
            Bucket bucket = map.get(key);
            if (bucket == null) {
                map.put(key, new Bucket(stack, stack.stackSize));
            } else {
                bucket.count += stack.stackSize;
            }
        }

        if (map.isEmpty()) {
            return RecipeVisibility.HIDDEN;
        }

        List<Bucket> buckets = new ArrayList<Bucket>(map.values());
        List<List<ItemStack>> required = new ArrayList<List<ItemStack>>();
        boolean anyMatched = false;

        for (List<ItemStack> alts : recipe.getIngredients()) {
            if (alts == null || alts.isEmpty()) {
                continue;
            }
            required.add(alts);
            if (!anyMatched) {
                for (Bucket b : buckets) {
                    if (stackMatchesIngredient(b.sample, alts)) {
                        anyMatched = true;
                        break;
                    }
                }
            }
        }

        if (required.isEmpty() || !anyMatched) {
            return RecipeVisibility.HIDDEN;
        }

        // Pre-compute matching buckets for each required slot.
        List<List<Bucket>> slotOptions = new ArrayList<List<Bucket>>(required.size());
        for (List<ItemStack> alts : required) {
            List<Bucket> matching = new ArrayList<Bucket>();
            for (Bucket b : buckets) {
                if (stackMatchesIngredient(b.sample, alts)) {
                    matching.add(b);
                }
            }
            if (matching.isEmpty()) {
                return RecipeVisibility.PARTIAL;
            }
            slotOptions.add(matching);
        }

        // Simple MRV sort: most constrained ingredient slots first.
        slotOptions.sort((a, b) -> Integer.compare(a.size(), b.size()));

        boolean allMatched = tryAssign(slotOptions, 0);
        return allMatched ? RecipeVisibility.CRAFTABLE : RecipeVisibility.PARTIAL;
    }

    private static boolean tryAssign(List<List<Bucket>> slotOptions, int index) {
        if (index >= slotOptions.size()) {
            return true;
        }
        List<Bucket> options = slotOptions.get(index);
        for (Bucket b : options) {
            if (b.count > 0) {
                b.count--;
                if (tryAssign(slotOptions, index + 1)) {
                    b.count++;
                    return true;
                }
                b.count++;
            }
        }
        return false;
    }
}
