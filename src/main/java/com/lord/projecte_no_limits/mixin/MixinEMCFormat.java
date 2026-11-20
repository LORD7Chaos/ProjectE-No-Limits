package com.lord.projecte_no_limits.mixin;

import com.latmod.mods.projectex.gui.EMCFormat;
import com.lord.projecte_no_limits.client.ClientEmc;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.math.BigInteger;
import java.text.FieldPosition;

@Mixin(value = EMCFormat.class, remap = false)
public abstract class MixinEMCFormat {

    @Shadow(remap = false)
    @Final
    private boolean ignoreShift;

    @Inject(method = "format(DLjava/lang/StringBuffer;Ljava/text/FieldPosition;)Ljava/lang/StringBuffer;",
            at = @At("HEAD"), cancellable = true, remap = false)
    private void pnl$formatDouble(double number, StringBuffer result, FieldPosition pos,
                                  CallbackInfoReturnable<StringBuffer> cir) {
        if (number == (double) Long.MAX_VALUE) {
            pnl$apply(result, cir);
        }
    }

    @Inject(method = "format(JLjava/lang/StringBuffer;Ljava/text/FieldPosition;)Ljava/lang/StringBuffer;",
            at = @At("HEAD"), cancellable = true, remap = false)
    private void pnl$formatLong(long number, StringBuffer result, FieldPosition pos,
                                CallbackInfoReturnable<StringBuffer> cir) {
        if (number == Long.MAX_VALUE) {
            pnl$apply(result, cir);
        } else if (number == ClientEmc.RATE_MARKER && ClientEmc.bigRateAbs != null) {
            result.append(ClientEmc.formatLikeProjectEX(ClientEmc.bigRateAbs, ignoreShift));
            cir.setReturnValue(result);
        }
    }

    private void pnl$apply(StringBuffer result, CallbackInfoReturnable<StringBuffer> cir) {
        BigInteger total = ClientEmc.totalIfFull();
        if (total == null) {
            return;
        }
        result.append(ClientEmc.formatLikeProjectEX(total, ignoreShift));
        cir.setReturnValue(result);
    }
}
