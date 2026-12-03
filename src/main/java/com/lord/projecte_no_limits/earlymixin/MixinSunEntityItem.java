package com.lord.projecte_no_limits.earlymixin;

import com.lord.projecte_no_limits.sun.SunRegistry;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.util.DamageSource;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(EntityItem.class)
public abstract class MixinSunEntityItem {
    @Inject(method = "attackEntityFrom", at = @At("HEAD"), cancellable = true)
    private void pnl$fireproof(DamageSource source, float amount, CallbackInfoReturnable<Boolean> cir) {
        if (SunRegistry.ITEM == null || !source.isFireDamage()) return;
        EntityItem self = (EntityItem)(Object)this;
        if (self.getItem().getItem() == SunRegistry.ITEM) cir.setReturnValue(false);
    }
    @Inject(method = "onUpdate", at = @At("RETURN"))
    private void pnl$extinguish(CallbackInfo ci) {
        if (SunRegistry.ITEM == null) return;
        EntityItem self = (EntityItem)(Object)this;
        if (self.getItem().getItem() == SunRegistry.ITEM) self.extinguish();
    }
}
