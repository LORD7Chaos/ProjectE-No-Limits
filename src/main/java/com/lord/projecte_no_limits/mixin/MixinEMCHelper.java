package com.lord.projecte_no_limits.mixin;

import com.lord.projecte_no_limits.item.BigItemEmc;
import moze_intel.projecte.utils.Constants;
import moze_intel.projecte.utils.EMCHelper;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.math.BigInteger;

@Mixin(value = EMCHelper.class, remap = false)
public abstract class MixinEMCHelper {

    @Inject(method = "getEmcValue(Lnet/minecraft/item/ItemStack;)J", at = @At("HEAD"), cancellable = true, remap = false)
    private static void pnl$value(ItemStack stack, CallbackInfoReturnable<Long> cir) {
        if (BigItemEmc.get(stack) != null) {
            cir.setReturnValue(Long.MAX_VALUE);
        }
    }

    @Inject(method = "doesItemHaveEmc(Lnet/minecraft/item/ItemStack;)Z", at = @At("HEAD"), cancellable = true, remap = false)
    private static void pnl$has(ItemStack stack, CallbackInfoReturnable<Boolean> cir) {
        if (BigItemEmc.get(stack) != null) {
            cir.setReturnValue(Boolean.TRUE);
        }
    }

    @Inject(method = "getEmcSellValue(Lnet/minecraft/item/ItemStack;)J", at = @At("HEAD"), cancellable = true, remap = false)
    private static void pnl$sell(ItemStack stack, CallbackInfoReturnable<Long> cir) {
        BigInteger big = BigItemEmc.get(stack);
        if (big != null) {
            cir.setReturnValue(BigItemEmc.clampToLong(BigItemEmc.sell(big)).longValue());
        }
    }

    @Inject(method = "getEmcSellString(Lnet/minecraft/item/ItemStack;I)Ljava/lang/String;", at = @At("HEAD"),
            cancellable = true, remap = false)
    private static void pnl$sellString(ItemStack stack, int stackSize, CallbackInfoReturnable<String> cir) {
        BigInteger big = BigItemEmc.get(stack);
        if (big != null) {
            if (moze_intel.projecte.emc.EMCMapper.covalenceLoss == 1.0D) {
                cir.setReturnValue(" ");
                return;
            }
            BigInteger total = BigItemEmc.sell(big).multiply(BigInteger.valueOf(stackSize));
            cir.setReturnValue(" (" + Constants.EMC_FORMATTER.format(total) + ")");
        }
    }
}
