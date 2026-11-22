
package com.lord.projecte_no_limits.item;

import moze_intel.projecte.utils.EMCHelper;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.CraftingManager;
import net.minecraft.item.crafting.IRecipe;
import net.minecraft.item.crafting.Ingredient;
import net.minecraftforge.oredict.OreDictionary;

import java.math.BigInteger;
import java.util.HashMap;
import java.util.Map;

public final class BigCraftingEmc {
    private static final BigInteger LONG_MAX = BigInteger.valueOf(Long.MAX_VALUE);
    private static final int MAX_PASSES = 64;

    private BigCraftingEmc() { }

    private static BigInteger price(Map<String, BigInteger> known, ItemStack stack) {
        if (stack == null || stack.isEmpty()) return null;

        BigInteger exact = BigItemEmc.lookup(known, stack);
        if (exact != null) return exact;

        return BigItemEmc.cost(stack);
    }

    public static synchronized void recalculate() {
        Map<String, BigInteger> manual = BigItemEmc.manualValues();
        Map<String, BigInteger> known = new HashMap<>(manual);
        Map<String, BigInteger> derived = new HashMap<>();

        for (int pass = 0; pass < MAX_PASSES; pass++) {
            boolean changed = false;

            for (IRecipe recipe : CraftingManager.REGISTRY) {
                if (recipe == null) continue;

                ItemStack output;

                try {
                    output = recipe.getRecipeOutput();
                } catch (RuntimeException ex) {
                    continue;
                }

                if (output == null || output.isEmpty() || output.getCount() <= 0) continue;

                String key = BigItemEmc.stackKey(output);
                if (key == null || BigItemEmc.manualValue(output) != null) continue;

                BigInteger total = BigInteger.ZERO;
                boolean valid = true;

                try {
                    for (Ingredient ingredient : recipe.getIngredients()) {
                        if (ingredient == null || ingredient == Ingredient.EMPTY) continue;

                        ItemStack[] alternatives = ingredient.getMatchingStacks();

                        if (alternatives == null || alternatives.length == 0) {
                            valid = false;
                            break;
                        }

                        BigInteger cheapest = null;

                        for (ItemStack option : alternatives) {
                            if (option == null || option.isEmpty()) continue;

                            if (option.getMetadata() == OreDictionary.WILDCARD_VALUE) continue;

                            BigInteger value = price(known, option);
                            if (value == null || value.signum() <= 0) continue;

                            if (option.getItem().hasContainerItem(option)) {
                                ItemStack returned = option.getItem().getContainerItem(option);
                                BigInteger refund = price(known, returned);

                                if (refund != null && refund.signum() > 0) {
                                    value = value.subtract(refund);
                                }
                            }

                            if (value.signum() < 0) continue;

                            if (cheapest == null || value.compareTo(cheapest) < 0) {
                                cheapest = value;
                            }
                        }

                        if (cheapest == null) {
                            valid = false;
                            break;
                        }

                        total = total.add(cheapest);
                    }
                } catch (RuntimeException ex) {
                    continue;
                }

                if (!valid || total.signum() <= 0) continue;

                BigInteger result = total.divide(BigInteger.valueOf(output.getCount()));

                if (result.compareTo(LONG_MAX) <= 0) continue;

                long normal = EMCHelper.getEmcValue(output);

                if (normal > 0 && normal < Long.MAX_VALUE) {
                    continue;
                }

                BigInteger previous = derived.get(key);

                if (previous == null || result.compareTo(previous) < 0) {
                    derived.put(key, result);
                    known.put(key, result);
                    changed = true;
                }
            }

            if (!changed) break;
        }

        BigItemEmc.setDerived(derived);
    }
}
