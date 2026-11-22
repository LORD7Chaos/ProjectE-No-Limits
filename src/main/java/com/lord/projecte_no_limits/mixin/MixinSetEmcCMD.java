package com.lord.projecte_no_limits.mixin;

import com.lord.projecte_no_limits.ProjectENoLimits;
import com.lord.projecte_no_limits.bigemc.BigEmc;
import com.lord.projecte_no_limits.item.BigItemEmc;
import com.lord.projecte_no_limits.item.BigCraftingEmc;
import com.lord.projecte_no_limits.net.PacketBigItems;
import moze_intel.projecte.network.commands.SetEmcCMD;
import net.minecraft.command.CommandException;
import net.minecraft.command.CommandBase;
import net.minecraft.command.ICommandSender;
import net.minecraft.item.ItemStack;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.EnumHand;
import net.minecraft.util.text.TextComponentTranslation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.math.BigInteger;

@Mixin(SetEmcCMD.class)
@SuppressWarnings({"mixin", "target"})
public abstract class MixinSetEmcCMD {

    @SuppressWarnings({"mixin", "target"})
    @Inject(method = {"execute(Lnet/minecraft/server/MinecraftServer;Lnet/minecraft/command/ICommandSender;[Ljava/lang/String;)V",
            "func_184881_a(Lnet/minecraft/server/MinecraftServer;Lnet/minecraft/command/ICommandSender;[Ljava/lang/String;)V"},
            at = @At("HEAD"), cancellable = true, remap = false, require = 1)
    private void pnl$execute(MinecraftServer server, ICommandSender sender, String[] params, CallbackInfo ci)
            throws CommandException {
        if (params.length < 1) {
            return;
        }
        BigInteger value;
        try {
            value = new BigInteger(params[params.length - 1]);
        } catch (NumberFormatException e) {
            return;
        }
        if (value.compareTo(BigEmc.LONG_MAX) <= 0) {
            return;
        }

        String name;
        int meta = 0;
        if (params.length == 1) {
            ItemStack held = CommandBase.getCommandSenderAsPlayer(sender).getHeldItem(EnumHand.MAIN_HAND);
            if (held.isEmpty()) {
                held = CommandBase.getCommandSenderAsPlayer(sender).getHeldItem(EnumHand.OFF_HAND);
            }
            if (held.isEmpty() || held.getItem().getRegistryName() == null) {
                return;
            }
            name = held.getItem().getRegistryName().toString();
            meta = held.getItemDamage();
        } else {
            name = params[0];
            if (!name.contains(":")) {
                return;
            }
            if (params.length > 2) {
                try {
                    meta = Integer.parseInt(params[1]);
                } catch (NumberFormatException e) {
                    return;
                }
            }
        }

        ci.cancel();
        BigItemEmc.set(BigItemEmc.keyOf(name, meta), value);
        BigCraftingEmc.recalculate();
        BigItemEmc.refreshTomeCache();
        ProjectENoLimits.NETWORK.sendToAll(new PacketBigItems(BigItemEmc.snapshot()));
        sender.sendMessage(new TextComponentTranslation("pe.command.set.success", name, value.toString()));
    }
}
