package com.lord.projecte_no_limits.mixin;

import com.lord.projecte_no_limits.bigemc.BigEmc;
import com.lord.projecte_no_limits.item.BigItemEmc;
import moze_intel.projecte.api.capabilities.IKnowledgeProvider;
import moze_intel.projecte.api.item.IItemEmc;
import moze_intel.projecte.emc.FuelMapper;
import moze_intel.projecte.utils.ItemHelper;
import moze_intel.projecte.utils.NBTWhitelist;
import moze_intel.projecte.utils.PlayerHelper;
import moze_intel.projecte.gameObjs.container.inventory.TransmutationInventory;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.MathHelper;
import net.minecraftforge.items.IItemHandlerModifiable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.math.BigInteger;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.IdentityHashMap;
import java.util.Map;
import java.util.List;
import java.util.Locale;

@Mixin(value = TransmutationInventory.class, remap = false)
public abstract class MixinTransmutationInventory {

    @Shadow(remap = false) @Final public IKnowledgeProvider provider;
    @Shadow(remap = false) @Final public EntityPlayer player;
    @Shadow(remap = false) @Final private IItemHandlerModifiable inputLocks;
    @Shadow(remap = false) @Final public IItemHandlerModifiable outputs;
    @Shadow(remap = false) @Final public List<ItemStack> knowledge;
    @Shadow(remap = false) public String filter;
    @Shadow(remap = false) public int searchpage;
    @Shadow(remap = false) public abstract long getAvailableEMC();

    private static final int PNL_LOCK_INDEX = 8;
    private static final int PNL_FUEL_START = 12;

    @Inject(method = "addEmc(J)V", at = @At("HEAD"), cancellable = true, remap = false)
    private void pnl$addEmc(long value, CallbackInfo ci) {
        if (value <= 0L) {
            return;
        }
        ci.cancel();
        for (int i = 0; i < inputLocks.getSlots(); i++) {
            if (i == PNL_LOCK_INDEX) {
                continue;
            }
            ItemStack stack = inputLocks.getStackInSlot(i);
            if (!stack.isEmpty() && stack.getItem() instanceof IItemEmc) {
                IItemEmc itemEmc = (IItemEmc) stack.getItem();
                long needed = itemEmc.getMaximumEmc(stack) - itemEmc.getStoredEmc(stack);
                if (value <= needed) {
                    itemEmc.addEmc(stack, value);
                    return;
                }
                itemEmc.addEmc(stack, needed);
                value -= needed;
            }
        }
        BigEmc.add(provider, value);
        if (!player.getEntityWorld().isRemote) {
            PlayerHelper.updateScore((EntityPlayerMP) player, PlayerHelper.SCOREBOARD_EMC,
                    MathHelper.floor((double) provider.getEmc()));
        }
    }

    @Inject(method = "removeEmc(J)V", at = @At("RETURN"), remap = false)
    private void pnl$afterRemove(long value, CallbackInfo ci) {
        BigEmc.refill(provider);
    }

    @Inject(method = "hasMaxedEmc()Z", at = @At("HEAD"), cancellable = true, remap = false)
    private void pnl$neverMaxed(CallbackInfoReturnable<Boolean> cir) {
        cir.setReturnValue(Boolean.FALSE);
    }

    // ProjectE's original GUI uses EMCHelper.getEmcValue (long) to filter and sort.
    // Big-item prices are represented there as Long.MAX_VALUE, losing their real
    // value and making the order/affordability incorrect after using the Tome.
    // Both the transmutation table and tablet share this inventory method.
    @Inject(method = "updateClientTargets()V", at = @At("HEAD"), cancellable = true, remap = false)
    private void pnl$updateTargetsWithExactPrices(CallbackInfo ci) {
        if (!player.getEntityWorld().isRemote) {
            return;
        }
        ci.cancel();

        final BigInteger normalBudget = BigInteger.valueOf(Math.max(0L, getAvailableEMC()));
        final BigInteger bigItemBudget = BigEmc.getTotal(provider);
        final List<ItemStack> matches = new ArrayList<>();
        final Map<ItemStack, BigInteger> prices = new IdentityHashMap<>();

        for (int i = 0; i < outputs.getSlots(); i++) {
            outputs.setStackInSlot(i, ItemStack.EMPTY);
        }

        ItemStack locked = inputLocks.getStackInSlot(PNL_LOCK_INDEX);
        ItemStack normalizedLock = ItemStack.EMPTY;
        BigInteger lockPrice = null;
        if (!locked.isEmpty()) {
            normalizedLock = ItemHelper.getNormalizedStack(locked);
            if (ItemHelper.isDamageable(normalizedLock)) {
                normalizedLock.setItemDamage(0);
            }
            if (normalizedLock.hasTagCompound() && !NBTWhitelist.shouldDupeWithNBT(normalizedLock)) {
                normalizedLock.setTagCompound(null);
            }
            lockPrice = pnl$price(locked);
            // Keep the original lock-slot behavior: no results if the locked
            // item cannot actually be purchased.
            if (lockPrice == null || lockPrice.signum() <= 0
                    || !pnl$canPurchase(locked, lockPrice, normalBudget, bigItemBudget)) {
                knowledge.clear();
                return;
            }
        }

        for (ItemStack stack : provider.getKnowledge()) {
            if (stack == null || stack.isEmpty()) {
                continue;
            }
            BigInteger cost = pnl$price(stack);
            if (cost == null || cost.signum() <= 0 || !pnl$canPurchase(stack, cost, normalBudget, bigItemBudget)) {
                continue;
            }
            if (lockPrice != null) {
                if (lockPrice.signum() <= 0 || cost.compareTo(lockPrice) > 0
                        || ItemHelper.basicAreStacksEqual(normalizedLock, stack)) {
                    continue;
                }
            }
            if (!pnl$matchesFilter(stack)) {
                continue;
            }
            matches.add(stack);
            prices.put(stack, cost);
        }

        // Exact prices first, then a deterministic tie-breaker. This keeps the
        // order stable when the Tome unlocks thousands of items.
        Collections.sort(matches, new Comparator<ItemStack>() {
            @Override
            public int compare(ItemStack a, ItemStack b) {
                int byEmc = prices.get(b).compareTo(prices.get(a));
                if (byEmc != 0) {
                    return byEmc;
                }
                return pnl$sortKey(a).compareTo(pnl$sortKey(b));
            }
        });

        // Clamp the page after the player's EMC changes or a search is applied.
        int maxPage = matches.isEmpty() ? 0 : (matches.size() - 1) / 12;
        searchpage = Math.max(0, Math.min(searchpage, maxPage));
        int skipped = searchpage * 12;
        knowledge.clear();
        knowledge.addAll(matches.subList(skipped, matches.size()));

        int matterCounter = 0;
        int fuelCounter = 0;
        if (!normalizedLock.isEmpty() && provider.hasKnowledge(normalizedLock)
                && lockPrice != null && lockPrice.signum() > 0
                && pnl$canPurchase(locked, lockPrice, normalBudget, bigItemBudget)) {
            if (FuelMapper.isStackFuel(normalizedLock)) {
                outputs.setStackInSlot(PNL_FUEL_START, normalizedLock);
                fuelCounter++;
            } else {
                outputs.setStackInSlot(0, normalizedLock);
                matterCounter++;
            }
        }

        for (ItemStack stack : knowledge) {
            if (FuelMapper.isStackFuel(stack)) {
                if (fuelCounter < 4) {
                    outputs.setStackInSlot(PNL_FUEL_START + fuelCounter++, stack);
                }
            } else if (matterCounter < 12) {
                outputs.setStackInSlot(matterCounter++, stack);
            }
            if (matterCounter >= 12 && fuelCounter >= 4) {
                break;
            }
        }
    }

    @Unique
    private static BigInteger pnl$price(ItemStack stack) {
        return stack == null || stack.isEmpty() ? null : BigItemEmc.cost(stack);
    }

    @Unique
    private static boolean pnl$canPurchase(ItemStack stack, BigInteger cost,
                                          BigInteger normalBudget, BigInteger bigItemBudget) {
        // The ProjectE No Limits output-slot handler charges big items directly
        // from the BigEmc provider, while vanilla items may also use Klein stars.
        BigInteger budget = BigItemEmc.get(stack) == null ? normalBudget : bigItemBudget;
        return cost.compareTo(budget) <= 0;
    }

    @Unique
    private boolean pnl$matchesFilter(ItemStack stack) {
        if (filter == null || filter.isEmpty()) {
            return true;
        }
        try {
            return stack.getDisplayName().toLowerCase(Locale.ROOT)
                    .contains(filter.toLowerCase(Locale.ROOT));
        } catch (RuntimeException ignored) {
            return false;
        }
    }

    @Unique
    private static String pnl$sortKey(ItemStack stack) {
        String registry = stack.getItem().getRegistryName() == null
                ? "" : stack.getItem().getRegistryName().toString();
        String tag = stack.hasTagCompound() ? stack.getTagCompound().toString() : "";
        return registry + ":" + stack.getMetadata() + ":" + tag;
    }
}
