package com.lord.projecte_no_limits.mixin;

import com.lord.projecte_no_limits.bigemc.BigEmc;
import com.lord.projecte_no_limits.item.BigItemEmc;
import moze_intel.projecte.gameObjs.container.inventory.TransmutationInventory;
import moze_intel.projecte.gameObjs.container.slots.transmutation.SlotConsume;
import net.minecraft.item.ItemStack;
import net.minecraftforge.items.SlotItemHandler;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.math.BigInteger;

@Mixin(SlotConsume.class)
@SuppressWarnings({"mixin", "target"})
public abstract class MixinSlotConsume extends SlotItemHandler {

    @Shadow(remap = false)
    @Final
    private TransmutationInventory inv;

    protected MixinSlotConsume() {
        super(null, 0, 0, 0);
    }

    @SuppressWarnings({"mixin", "target"})
    @Inject(method = {"putStack(Lnet/minecraft/item/ItemStack;)V", "func_75215_d(Lnet/minecraft/item/ItemStack;)V"},
            at = @At("HEAD"), cancellable = true, remap = false, require = 1)
    private void pnl$burn(ItemStack stack, CallbackInfo ci) {
        BigInteger value = BigItemEmc.get(stack);
        if (value == null || stack.isEmpty()) {
            return;
        }
        ci.cancel();
        ItemStack cache = stack.copy();
        BigInteger credit = BigItemEmc.sell(value).multiply(BigInteger.valueOf(stack.getCount()));
        stack.setCount(0);
        BigEmc.addBig(inv.provider, credit);
        inv.handleKnowledge(cache);
    }
}
