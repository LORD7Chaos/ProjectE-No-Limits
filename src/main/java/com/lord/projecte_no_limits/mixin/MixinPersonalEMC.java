package com.lord.projecte_no_limits.mixin;

import com.latmod.mods.projectex.integration.PersonalEMC;
import com.lord.projecte_no_limits.bigemc.BigEmc;
import com.lord.projecte_no_limits.bigemc.IBigEmcHolder;
import moze_intel.projecte.api.capabilities.IKnowledgeProvider;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = PersonalEMC.class, remap = false)
public abstract class MixinPersonalEMC {

    @Inject(method = "add(Lmoze_intel/projecte/api/capabilities/IKnowledgeProvider;J)V",
            at = @At("HEAD"), cancellable = true, remap = false)
    private static void pnl$add(IKnowledgeProvider provider, long add, CallbackInfo ci) {
        if (!(provider instanceof IBigEmcHolder)) {
            return;
        }
        ci.cancel();
        BigEmc.add(provider, add);
    }

    @Inject(method = "remove(Lmoze_intel/projecte/api/capabilities/IKnowledgeProvider;J)V",
            at = @At("HEAD"), cancellable = true, remap = false)
    private static void pnl$remove(IKnowledgeProvider provider, long remove, CallbackInfo ci) {
        if (!(provider instanceof IBigEmcHolder)) {
            return;
        }
        ci.cancel();
        if (remove <= 0L) {
            return;
        }
        long wallet = provider.getEmc();
        long taken = Math.min(wallet, remove);
        if (taken > 0L) {
            provider.setEmc(wallet - taken);
        }
        BigEmc.refill(provider);
    }
}
