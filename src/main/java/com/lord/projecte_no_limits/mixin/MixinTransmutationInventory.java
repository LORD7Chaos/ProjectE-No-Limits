package com.lord.projecte_no_limits.mixin;

import com.lord.projecte_no_limits.bigemc.BigEmc;
import moze_intel.projecte.api.capabilities.IKnowledgeProvider;
import moze_intel.projecte.api.item.IItemEmc;
import moze_intel.projecte.gameObjs.container.inventory.TransmutationInventory;
import moze_intel.projecte.utils.PlayerHelper;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.MathHelper;
import net.minecraftforge.items.IItemHandlerModifiable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = TransmutationInventory.class, remap = false)
public abstract class MixinTransmutationInventory {

    @Shadow(remap = false)
    @Final
    public IKnowledgeProvider provider;

    @Shadow(remap = false)
    @Final
    public EntityPlayer player;

    @Shadow(remap = false)
    @Final
    private IItemHandlerModifiable inputLocks;

    private static final int PNL_LOCK_INDEX = 8;

    @Inject(method = "addEmc(J)V", at = @At("HEAD"), cancellable = true, remap = false)
    private void pnl$addEmc(long value, CallbackInfo ci) {
        if (value <= 0L) {
            return;
        }
        ci.cancel();

        for (int i = 0; i < inputLocks.getSlots(); i++) {
            if (i == PNL_LOCK_INDEX) {
                continue;
            }
            ItemStack stack = inputLocks.getStackInSlot(i);
            if (!stack.isEmpty() && stack.getItem() instanceof IItemEmc) {
                IItemEmc itemEmc = (IItemEmc) stack.getItem();
                long needed = itemEmc.getMaximumEmc(stack) - itemEmc.getStoredEmc(stack);
                if (value <= needed) {
                    itemEmc.addEmc(stack, value);
                    return;
                }
                itemEmc.addEmc(stack, needed);
                value -= needed;
            }
        }

        BigEmc.add(provider, value);

        if (!player.getEntityWorld().isRemote) {
            PlayerHelper.updateScore((EntityPlayerMP) player, PlayerHelper.SCOREBOARD_EMC,
                    MathHelper.floor((double) provider.getEmc()));
        }
    }

    @Inject(method = "removeEmc(J)V", at = @At("RETURN"), remap = false)
    private void pnl$afterRemove(long value, CallbackInfo ci) {
        BigEmc.refill(provider);
    }

    @Inject(method = "hasMaxedEmc()Z", at = @At("HEAD"), cancellable = true, remap = false)
    private void pnl$neverMaxed(CallbackInfoReturnable<Boolean> cir) {
        cir.setReturnValue(Boolean.FALSE);
    }
}
