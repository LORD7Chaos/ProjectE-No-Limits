package com.lord.projecte_no_limits.mixin;

import com.lord.projecte_no_limits.bigemc.BigEmcFormat;
import com.lord.projecte_no_limits.client.ClientEmc;
import moze_intel.projecte.utils.Constants;
import moze_intel.projecte.utils.TransmutationEMCFormatter;
import net.minecraft.client.resources.I18n;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.math.BigInteger;

@Mixin(value = TransmutationEMCFormatter.class, remap = false)
public abstract class MixinTransmutationEMCFormatter {

    @Inject(method = "EMCFormat(J)Ljava/lang/String;", at = @At("HEAD"), cancellable = true, remap = false)
    private static void pnl$format(long emc, CallbackInfoReturnable<String> cir) {
        if (emc != Long.MAX_VALUE) {
            return;
        }
        BigInteger total = ClientEmc.totalIfFull();
        if (total == null) {
            return;
        }
        int exp = (total.toString().length() - 1) / 3 * 3;
        if (exp > 33) {
            cir.setReturnValue(BigEmcFormat.scientific(total));
            return;
        }
        String postfix = exp == 18 ? I18n.format("pe.emc.postfix.2") : I18n.format("pnl.emc.postfix." + exp);
        cir.setReturnValue(Constants.SINGLE_DP_EMC_FORMATTER.format(BigEmcFormat.mantissa(total, exp)) + " " + postfix);
    }
}
