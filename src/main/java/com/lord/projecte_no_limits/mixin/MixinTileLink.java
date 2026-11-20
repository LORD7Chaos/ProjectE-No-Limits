package com.lord.projecte_no_limits.mixin;

import com.latmod.mods.projectex.ProjectEXConfig;
import com.latmod.mods.projectex.ProjectEXUtils;
import com.latmod.mods.projectex.integration.PersonalEMC;
import com.latmod.mods.projectex.tile.TileLink;
import com.lord.projecte_no_limits.bigemc.BigEmc;
import com.lord.projecte_no_limits.item.BigItemEmc;
import moze_intel.projecte.api.capabilities.IKnowledgeProvider;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.math.BigInteger;
import java.util.UUID;

@Mixin(value = TileLink.class, remap = false)
@SuppressWarnings({"mixin", "target"})
public abstract class MixinTileLink extends TileEntity {

    @Shadow(remap = false)
    @Final
    public ItemStack[] inputSlots;

    @Shadow(remap = false)
    @Final
    public ItemStack[] outputSlots;

    @Shadow(remap = false)
    public UUID owner;

    @Shadow(remap = false)
    public long storedEMC;

    @Shadow(remap = false)
    public abstract boolean hasOwner();

    @Shadow(remap = false)
    public abstract boolean learnItems();

    @SuppressWarnings({"mixin", "target"})
    @Inject(method = {"update()V", "func_73660_a()V"}, at = @At("HEAD"), remap = false, require = 1)
    private void pnl$importBig(CallbackInfo ci) {
        if (world.isRemote || BigItemEmc.isEmpty() || !hasOwner()) {
            return;
        }
        IKnowledgeProvider provider = PersonalEMC.get(world, owner);
        if (provider == null) {
            return;
        }
        boolean learned = false;
        for (int i = 0; i < inputSlots.length; i++) {
            ItemStack stack = inputSlots[i];
            BigInteger value = stack.isEmpty() ? null : BigItemEmc.get(stack);
            if (value == null) {
                continue;
            }
            if (learnItems()) {
                learned |= provider.addKnowledge(ProjectEXUtils.fixOutput(stack));
            }
            BigEmc.addBig(provider, BigItemEmc.sell(value).multiply(BigInteger.valueOf(stack.getCount())));
            inputSlots[i] = ItemStack.EMPTY;
            markDirty();
        }
        if (learned) {
            EntityPlayerMP player = world.getMinecraftServer().getPlayerList().getPlayerByUUID(owner);
            if (player != null) {
                provider.sync(player);
            }
        }
    }

    @Inject(method = "getStackInSlot(I)Lnet/minecraft/item/ItemStack;", at = @At("HEAD"), cancellable = true, remap = false)
    private void pnl$slotCount(int slot, CallbackInfoReturnable<ItemStack> cir) {
        int index = slot - inputSlots.length;
        int limit = ProjectEXConfig.general.emc_link_max_out;
        if (index < 0 || index >= outputSlots.length || limit <= 0 || world.isRemote || !hasOwner()) {
            return;
        }
        ItemStack out = outputSlots[index];
        BigInteger cost = out.isEmpty() ? null : BigItemEmc.get(out);
        if (cost == null) {
            return;
        }
        IKnowledgeProvider provider = PersonalEMC.get(world, owner);
        BigInteger pool = provider == null ? BigInteger.valueOf(storedEMC) : BigEmc.getTotal(provider);
        BigInteger count = pool.divide(cost).min(BigInteger.valueOf(limit));
        if (count.signum() <= 0) {
            cir.setReturnValue(ItemStack.EMPTY);
            return;
        }
        out.setCount(count.intValue());
        cir.setReturnValue(out);
    }

    @Inject(method = "extractItem(IIZ)Lnet/minecraft/item/ItemStack;", at = @At("HEAD"), cancellable = true,
            remap = false, require = 1)
    private void pnl$exportBig(int slot, int amount, boolean simulate, CallbackInfoReturnable<ItemStack> cir) {
        int index = slot - inputSlots.length;
        if (index < 0 || index >= outputSlots.length || amount <= 0 || world.isRemote || !hasOwner()) {
            return;
        }
        ItemStack out = outputSlots[index];
        BigInteger cost = out.isEmpty() ? null : BigItemEmc.get(out);
        if (cost == null) {
            return;
        }
        IKnowledgeProvider provider = PersonalEMC.get(world, owner);
        BigInteger pool = BigInteger.valueOf(storedEMC);
        if (provider != null) {
            pool = pool.add(BigEmc.getTotal(provider));
        }
        BigInteger affordable = pool.divide(cost);
        int count = Math.min(Math.min(amount, out.getMaxStackSize()), affordable.min(BigInteger.valueOf(Integer.MAX_VALUE)).intValue());
        if (count <= 0) {
            cir.setReturnValue(ItemStack.EMPTY);
            return;
        }
        if (!simulate) {
            BigInteger pay = cost.multiply(BigInteger.valueOf(count));
            long fromStored = pay.min(BigInteger.valueOf(storedEMC)).longValue();
            if (fromStored > 0L) {
                storedEMC -= fromStored;
                markDirty();
            }
            BigInteger rest = pay.subtract(BigInteger.valueOf(fromStored));
            if (rest.signum() > 0 && provider != null) {
                BigEmc.removeBig(provider, rest);
            }
        }
        ItemStack result = out.copy();
        result.setCount(count);
        cir.setReturnValue(result);
    }

    @Inject(method = "getCount(Lmoze_intel/projecte/api/capabilities/IKnowledgeProvider;JI)I",
            at = @At("HEAD"), cancellable = true, remap = false)
    private void pnl$count(IKnowledgeProvider provider, long value, int limit, CallbackInfoReturnable<Integer> cir) {
        if (provider == null || value <= 0L || BigEmc.getReserve(provider).signum() <= 0) {
            return;
        }
        BigInteger count = BigEmc.getTotal(provider).divide(BigInteger.valueOf(value));
        cir.setReturnValue(count.compareTo(BigInteger.valueOf(limit)) >= 0 ? limit : count.intValue());
    }
}
