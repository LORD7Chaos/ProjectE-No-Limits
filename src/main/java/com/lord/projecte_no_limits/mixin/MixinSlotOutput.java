package com.lord.projecte_no_limits.mixin;

import com.lord.projecte_no_limits.bigemc.BigEmc;
import com.lord.projecte_no_limits.item.BigItemEmc;
import moze_intel.projecte.gameObjs.container.inventory.TransmutationInventory;
import moze_intel.projecte.gameObjs.container.slots.transmutation.SlotOutput;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraftforge.items.SlotItemHandler;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.math.BigInteger;

@Mixin(SlotOutput.class)
@SuppressWarnings({"mixin", "target"})
public abstract class MixinSlotOutput extends SlotItemHandler {

    @Shadow(remap = false)
    @Final
    private TransmutationInventory inv;

    protected MixinSlotOutput() {
        super(null, 0, 0, 0);
    }

    @SuppressWarnings({"mixin", "target"})
    @Inject(method = {"decrStackSize(I)Lnet/minecraft/item/ItemStack;", "func_75209_a(I)Lnet/minecraft/item/ItemStack;"},
            at = @At("HEAD"), cancellable = true, remap = false, require = 1)
    private void pnl$take(int amount, CallbackInfoReturnable<ItemStack> cir) {
        ItemStack stack = getStack().copy();
        BigInteger cost = BigItemEmc.get(stack);
        if (cost == null) {
            return;
        }
        stack.setCount(amount);
        BigInteger total = cost.multiply(BigInteger.valueOf(amount));
        if (total.compareTo(BigEmc.getTotal(inv.provider)) > 0) {
            stack.setCount(0);
            cir.setReturnValue(stack);
            return;
        }
        BigEmc.removeBig(inv.provider, total);
        inv.checkForUpdates();
        cir.setReturnValue(stack);
    }

    @SuppressWarnings({"mixin", "target"})
    @Inject(method = {"canTakeStack(Lnet/minecraft/entity/player/EntityPlayer;)Z", "func_82869_a(Lnet/minecraft/entity/player/EntityPlayer;)Z"},
            at = @At("HEAD"), cancellable = true, remap = false, require = 1)
    private void pnl$canTake(EntityPlayer player, CallbackInfoReturnable<Boolean> cir) {
        BigInteger cost = BigItemEmc.get(getStack());
        if (cost != null) {
            cir.setReturnValue(cost.compareTo(BigEmc.getTotal(inv.provider)) <= 0);
        }
    }
}
