package com.lord.projecte_no_limits.mixin;

import com.latmod.mods.projectex.gui.ButtonCreateItem;
import com.latmod.mods.projectex.gui.EMCFormat;
import com.lord.projecte_no_limits.bigemc.BigEmc;
import com.lord.projecte_no_limits.bigemc.BigEmcFormat;
import com.lord.projecte_no_limits.client.ClientEmc;
import com.lord.projecte_no_limits.item.BigItemEmc;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.math.RoundingMode;

@Mixin(ButtonCreateItem.class)
@SuppressWarnings({"mixin", "target"})
public abstract class MixinButtonCreateItem {

    @Shadow(remap = false)
    public ItemStack type;

    @SuppressWarnings({"mixin", "target"})
    @Redirect(method = {"drawButton(Lnet/minecraft/client/Minecraft;IIF)V", "func_191745_a(Lnet/minecraft/client/Minecraft;IIF)V"},
            remap = false,
            at = @At(value = "INVOKE", target = "Lcom/latmod/mods/projectex/gui/EMCFormat;format(D)Ljava/lang/String;",
                    remap = false),
            require = 0)
    private String pnl$count(EMCFormat fmt, double d) {
        BigInteger total = ClientEmc.total();
        if (total == null || (total.compareTo(BigEmc.LONG_MAX) <= 0 && !BigItemEmc.isBig(type))) {
            return fmt.format(d);
        }
        BigInteger cost = BigItemEmc.cost(type);
        if (cost == null || cost.signum() <= 0) {
            return fmt.format(d);
        }
        BigInteger count = total.divide(cost);
        if (count.signum() <= 0) {
            return "";
        }
        if (count.compareTo(BigInteger.valueOf(1_000_000L)) >= 0) {
            return BigEmcFormat.compact(count);
        }
        return fmt.format(count.doubleValue());
    }
}
