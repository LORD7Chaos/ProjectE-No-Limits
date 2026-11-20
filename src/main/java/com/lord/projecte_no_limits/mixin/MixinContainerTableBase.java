package com.lord.projecte_no_limits.mixin;

import com.latmod.mods.projectex.ProjectEXUtils;
import com.latmod.mods.projectex.gui.ContainerTableBase;
import com.lord.projecte_no_limits.bigemc.BigEmc;
import com.lord.projecte_no_limits.item.BigItemEmc;
import moze_intel.projecte.api.capabilities.IKnowledgeProvider;
import moze_intel.projecte.api.item.IItemEmc;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;
import net.minecraftforge.items.ItemHandlerHelper;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.math.BigInteger;

@Mixin(value = ContainerTableBase.class, remap = false)
@SuppressWarnings({"mixin", "target"})
public abstract class MixinContainerTableBase extends Container {

    @Shadow(remap = false)
    @Final
    public EntityPlayer player;

    @Shadow(remap = false)
    @Final
    public IKnowledgeProvider playerData;

    @Shadow(remap = false)
    public ContainerTableBase.KnowledgeUpdate knowledgeUpdate;

    @Shadow(remap = false)
    public abstract boolean isItemValid(ItemStack stack);

    @SuppressWarnings({"mixin", "target"})
    @Inject(method = {"transferStackInSlot(Lnet/minecraft/entity/player/EntityPlayer;I)Lnet/minecraft/item/ItemStack;",
            "func_82846_b(Lnet/minecraft/entity/player/EntityPlayer;I)Lnet/minecraft/item/ItemStack;"},
            at = @At("HEAD"), cancellable = true, remap = false, require = 1)
    private void pnl$shiftBurn(EntityPlayer p, int index, CallbackInfoReturnable<ItemStack> cir) {
        Slot slot = inventorySlots.get(index);
        ItemStack stack = slot == null ? ItemStack.EMPTY : slot.getStack();
        BigInteger value = stack.isEmpty() ? null : BigItemEmc.get(stack);
        if (value == null) {
            return;
        }
        ItemStack fixed = ProjectEXUtils.fixOutput(stack);
        if (!isItemValid(fixed)) {
            cir.setReturnValue(ItemStack.EMPTY);
            return;
        }
        int k = ProjectEXUtils.addKnowledge(p, playerData, fixed);
        if (k == 0) {
            cir.setReturnValue(ItemStack.EMPTY);
            return;
        } else if (k == 2 && knowledgeUpdate != null) {
            knowledgeUpdate.updateKnowledge();
        }
        BigEmc.addBig(playerData, BigItemEmc.sell(value).multiply(BigInteger.valueOf(stack.getCount())));
        slot.putStack(ItemStack.EMPTY);
        cir.setReturnValue(fixed);
    }

    private boolean pnl$needsBig(ItemStack one) {
        return BigItemEmc.isBig(one) || BigEmc.getReserve(playerData).signum() > 0;
    }

    @Inject(method = "clickGuiSlot(Lnet/minecraft/item/ItemStack;I)Z", at = @At("HEAD"), cancellable = true, remap = false)
    private void pnl$click(ItemStack type, int mode, CallbackInfoReturnable<Boolean> cir) {
        ItemStack held = player.inventory.getItemStack();

        if (mode == ContainerTableBase.TAKE_STACK) {
            if (type.isEmpty()) {
                return;
            }
            ItemStack one = ItemHandlerHelper.copyStackWithSize(type, 1);
            BigInteger cost = BigItemEmc.cost(one);
            if (cost == null || cost.signum() <= 0 || !pnl$needsBig(one)) {
                return;
            }
            int amount = type.getMaxStackSize();
            BigInteger max = BigEmc.getTotal(playerData).divide(cost);
            if (max.compareTo(BigInteger.valueOf(amount)) < 0) {
                amount = max.intValue();
            }
            if (amount <= 0) {
                cir.setReturnValue(Boolean.FALSE);
                return;
            }
            BigEmc.removeBig(playerData, cost.multiply(BigInteger.valueOf(amount)));
            one.setCount(amount);
            player.inventory.placeItemBackInInventory(player.world, one);
            cir.setReturnValue(Boolean.TRUE);
        } else if (mode == ContainerTableBase.TAKE_ONE) {
            if (type.isEmpty()) {
                return;
            }
            ItemStack one = ItemHandlerHelper.copyStackWithSize(type, 1);
            BigInteger cost = BigItemEmc.cost(one);
            if (cost == null || cost.signum() <= 0 || !pnl$needsBig(one)) {
                return;
            }
            if (!held.isEmpty() && (!ItemHandlerHelper.canItemStacksStack(type, held)
                    || held.getCount() >= held.getMaxStackSize())) {
                cir.setReturnValue(Boolean.FALSE);
                return;
            }
            if (BigEmc.getTotal(playerData).compareTo(cost) < 0) {
                cir.setReturnValue(Boolean.FALSE);
                return;
            }
            BigEmc.removeBig(playerData, cost);
            if (!held.isEmpty()) {
                held.grow(1);
            } else {
                player.inventory.setItemStack(one);
            }
            cir.setReturnValue(Boolean.TRUE);
        } else if (mode == ContainerTableBase.BURN || mode == ContainerTableBase.BURN_ALT) {
            BigInteger value = BigItemEmc.get(held);
            if (value == null || held.getItem() instanceof IItemEmc) {
                return;
            }
            ItemStack fixed = ProjectEXUtils.fixOutput(held);
            if (!isItemValid(fixed)) {
                cir.setReturnValue(Boolean.FALSE);
                return;
            }
            int k = ProjectEXUtils.addKnowledge(player, playerData, fixed);
            if (k == 0) {
                cir.setReturnValue(Boolean.FALSE);
                return;
            } else if (k == 2 && knowledgeUpdate != null) {
                knowledgeUpdate.updateKnowledge();
            }
            BigEmc.addBig(playerData, BigItemEmc.sell(value).multiply(BigInteger.valueOf(held.getCount())));
            player.inventory.setItemStack(ItemStack.EMPTY);
            cir.setReturnValue(Boolean.TRUE);
        }
    }
}
