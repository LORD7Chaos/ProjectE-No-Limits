package com.lord.projecte_no_limits.mixin;

import com.lord.projecte_no_limits.bigemc.BigEmc;
import com.lord.projecte_no_limits.item.BigItemEmc;
import moze_intel.projecte.gameObjs.container.TransmutationContainer;
import moze_intel.projecte.gameObjs.container.inventory.TransmutationInventory;
import moze_intel.projecte.utils.ItemHelper;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumFacing;
import net.minecraftforge.items.CapabilityItemHandler;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.ItemHandlerHelper;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.math.BigInteger;

@Mixin(TransmutationContainer.class)
@SuppressWarnings({"mixin", "target"})
public abstract class MixinTransmutationContainer extends Container {

    @Shadow(remap = false)
    @Final
    public TransmutationInventory transmutationInventory;

    @SuppressWarnings({"mixin", "target"})
    @Inject(method = {"transferStackInSlot(Lnet/minecraft/entity/player/EntityPlayer;I)Lnet/minecraft/item/ItemStack;",
            "func_82846_b(Lnet/minecraft/entity/player/EntityPlayer;I)Lnet/minecraft/item/ItemStack;"},
            at = @At("HEAD"), cancellable = true, remap = false, require = 1)
    private void pnl$transfer(EntityPlayer player, int slotIndex, CallbackInfoReturnable<ItemStack> cir) {
        Slot slot = getSlot(slotIndex);
        if (slot == null || !slot.getHasStack() || slotIndex <= 7) {
            return;
        }
        ItemStack stack = slot.getStack();
        BigInteger value = BigItemEmc.get(stack);
        if (value == null) {
            return;
        }

        if (slotIndex >= 11 && slotIndex <= 26) {
            ItemStack newStack = stack.copy();
            IItemHandler inv = player.getCapability(CapabilityItemHandler.ITEM_HANDLER_CAPABILITY, EnumFacing.UP);
            int stackSize = 0;
            while (stackSize < newStack.getMaxStackSize()
                    && BigEmc.getTotal(transmutationInventory.provider).compareTo(value) >= 0
                    && ItemHelper.hasSpace(player.inventory.mainInventory, newStack)) {
                BigEmc.removeBig(transmutationInventory.provider, value);
                ItemHandlerHelper.insertItemStacked(inv, ItemHelper.getNormalizedStack(stack), false);
                stackSize++;
            }
            transmutationInventory.updateClientTargets();
        } else if (slotIndex > 26) {
            ItemStack newStack = stack.copy();
            BigInteger credit = BigItemEmc.sell(value).multiply(BigInteger.valueOf(stack.getCount()));
            stack.setCount(0);
            BigEmc.addBig(transmutationInventory.provider, credit);
            transmutationInventory.handleKnowledge(newStack);
            slot.putStack(ItemStack.EMPTY);
        } else {
            return;
        }
        cir.setReturnValue(ItemStack.EMPTY);
    }
}
