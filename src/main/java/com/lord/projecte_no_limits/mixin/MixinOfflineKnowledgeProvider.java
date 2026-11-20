package com.lord.projecte_no_limits.mixin;

import com.latmod.mods.projectex.integration.OfflineKnowledgeProvider;
import com.lord.projecte_no_limits.bigemc.BigEmc;
import com.lord.projecte_no_limits.bigemc.IBigEmcHolder;
import moze_intel.projecte.api.capabilities.IKnowledgeProvider;
import net.minecraft.nbt.NBTTagCompound;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.math.BigInteger;

@Mixin(value = OfflineKnowledgeProvider.class, remap = false)
public abstract class MixinOfflineKnowledgeProvider implements IBigEmcHolder {

    @Shadow(remap = false)
    public boolean shouldSave;

    @Unique
    private BigInteger pnl$reserve = BigInteger.ZERO;

    @Override
    public BigInteger getPnlReserve() {
        return pnl$reserve;
    }

    @Override
    public void setPnlReserve(BigInteger value) {
        pnl$reserve = value == null ? BigInteger.ZERO : value;
        shouldSave = true;
    }

    @Inject(method = "serializeNBT()Lnet/minecraft/nbt/NBTTagCompound;", at = @At("RETURN"), remap = false)
    private void pnl$save(CallbackInfoReturnable<NBTTagCompound> cir) {
        if (pnl$reserve.signum() > 0) {
            cir.getReturnValue().setString(BigEmc.NBT_KEY, pnl$reserve.toString());
        }
    }

    @Inject(method = "deserializeNBT(Lnet/minecraft/nbt/NBTTagCompound;)V", at = @At("HEAD"), remap = false)
    private void pnl$loadHead(NBTTagCompound tag, CallbackInfo ci) {
        pnl$reserve = BigEmc.parse(tag.getString(BigEmc.NBT_KEY));
    }

    @Inject(method = "deserializeNBT(Lnet/minecraft/nbt/NBTTagCompound;)V", at = @At("RETURN"), remap = false)
    private void pnl$loadTail(NBTTagCompound tag, CallbackInfo ci) {
        BigEmc.refill((IKnowledgeProvider) (Object) this);
    }
}
