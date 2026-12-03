package com.lord.projecte_no_limits.mixin;

import com.latmod.mods.projectex.block.EnumTier;
import com.latmod.mods.projectex.integration.PersonalEMC;
import com.latmod.mods.projectex.tile.TilePowerFlower;
import com.latmod.mods.projectex.tile.TileRelay;
import com.lord.projecte_no_limits.bigemc.BigEmc;
import com.lord.projecte_no_limits.sun.SunBonus;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumFacing;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.UUID;

@Mixin(value = TilePowerFlower.class, remap = false)
public abstract class MixinTilePowerFlower extends TileEntity {
    @Shadow(remap = false) public UUID owner;
    @Shadow(remap = false) public long storedEMC;
    @Unique private BigInteger pnl$overflow = BigInteger.ZERO;
    @SuppressWarnings({"mixin", "target"})
    @Inject(method = {"readFromNBT(Lnet/minecraft/nbt/NBTTagCompound;)V", "func_145839_a(Lnet/minecraft/nbt/NBTTagCompound;)V"}, at = @At("RETURN"), remap = false, require = 1)
    private void pnl$readSun(NBTTagCompound tag, CallbackInfo ci) {
        pnl$overflow = BigEmc.parse(tag.getString("pnl_flower_overflow"));
        if (tag.hasKey("pnl_flower_wallet")) storedEMC = Math.max(0L, tag.getLong("pnl_flower_wallet"));
    }
    @SuppressWarnings({"mixin", "target"})
    @Inject(method = {"writeToNBT(Lnet/minecraft/nbt/NBTTagCompound;)Lnet/minecraft/nbt/NBTTagCompound;", "func_189515_b(Lnet/minecraft/nbt/NBTTagCompound;)Lnet/minecraft/nbt/NBTTagCompound;"}, at = @At("RETURN"), remap = false, require = 1)
    private void pnl$saveSun(NBTTagCompound tag, CallbackInfoReturnable<NBTTagCompound> cir) {
        NBTTagCompound out = cir.getReturnValue();
        out.setLong("pnl_flower_wallet", storedEMC);
        out.setString("pnl_flower_overflow", pnl$overflow.toString());
    }
    @SuppressWarnings({"mixin", "target"})
    @Inject(method = {"update()V", "func_73660_a()V"}, at = @At("HEAD"), cancellable = true, remap = false, require = 1)
    private void pnl$update(CallbackInfo ci) {
        ci.cancel();
        if (world == null || world.isRemote || world.getTotalWorldTime() % 20L != TileRelay.mod(hashCode(),20)) return;
        double out = EnumTier.byMeta(getBlockMetadata()).properties.powerFlowerOutput();
        BigInteger amount = Double.isNaN(out) || out <= 0 ? BigInteger.ZERO :
                BigDecimal.valueOf(Double.isInfinite(out) ? Double.MAX_VALUE : out).multiply(BigDecimal.valueOf(SunBonus.at(world,pos,EnumFacing.DOWN))).toBigInteger();
        BigInteger total = amount.add(BigInteger.valueOf(Math.max(0L, storedEMC))).add(pnl$overflow);
        EntityPlayerMP player = world.getMinecraftServer().getPlayerList().getPlayerByUUID(owner);
        if (player != null) {
            BigEmc.addBig(PersonalEMC.get(player),total);
            storedEMC = 0L;
            pnl$overflow = BigInteger.ZERO;
        } else {
            storedEMC = total.min(BigEmc.LONG_MAX).longValue();
            pnl$overflow = total.subtract(BigInteger.valueOf(storedEMC));
        }
        markDirty();
    }
}
