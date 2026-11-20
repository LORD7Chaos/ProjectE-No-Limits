package com.lord.projecte_no_limits.mixin;

import com.latmod.mods.projectex.block.EnumTier;
import com.latmod.mods.projectex.integration.PersonalEMC;
import com.latmod.mods.projectex.tile.TilePowerFlower;
import com.latmod.mods.projectex.tile.TileRelay;
import com.lord.projecte_no_limits.bigemc.BigEmc;
import net.minecraft.server.management.PlayerList;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.tileentity.TileEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.UUID;

@Mixin(TilePowerFlower.class)
@SuppressWarnings({"mixin", "target"})
public abstract class MixinTilePowerFlower extends TileEntity {

    @Shadow(remap = false)
    public UUID owner;

    @Shadow(remap = false)
    public long storedEMC;

    @SuppressWarnings({"mixin", "target"})
    @Inject(method = {"update()V", "func_73660_a()V"}, at = @At("HEAD"), cancellable = true, remap = false, require = 1)
    private void pnl$update(CallbackInfo ci) {
        double out = EnumTier.byMeta(getBlockMetadata()).properties.powerFlowerOutput();
        if (!(out >= 9.0E18D)) {
            return;
        }
        ci.cancel();
        if (world.isRemote || world.getTotalWorldTime() % 20L != TileRelay.mod(hashCode(), 20)) {
            return;
        }
        BigInteger amount = new BigDecimal(Double.isInfinite(out) ? Double.MAX_VALUE : out).toBigInteger();
        PlayerList list = world.getMinecraftServer().getPlayerList();
        EntityPlayerMP player = list.getPlayerByUUID(owner);
        if (player != null) {
            BigEmc.addBig(PersonalEMC.get(player), amount.add(BigInteger.valueOf(storedEMC)));
            storedEMC = 0L;
        } else {
            storedEMC = Long.MAX_VALUE;
            world.markChunkDirty(pos, this);
        }
    }
}
