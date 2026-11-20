package com.lord.projecte_no_limits.mixin;

import com.lord.projecte_no_limits.item.BigItemEmc;
import moze_intel.projecte.playerData.Transmutation;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;

@Mixin(value = Transmutation.class, remap = false)
public abstract class MixinTransmutation {

    @Shadow(remap = false)
    @Final
    private static List<ItemStack> CACHED_TOME_KNOWLEDGE;

    @Inject(method = "cacheFullKnowledge()V", at = @At("RETURN"), remap = false)
    private static void pnl$addBigItems(CallbackInfo ci) {
        BigItemEmc.appendTo(CACHED_TOME_KNOWLEDGE);
    }
}
