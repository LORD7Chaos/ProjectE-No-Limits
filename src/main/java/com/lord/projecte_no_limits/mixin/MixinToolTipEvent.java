package com.lord.projecte_no_limits.mixin;

import com.lord.projecte_no_limits.client.ClientEmc;
import com.lord.projecte_no_limits.item.BigItemEmc;
import moze_intel.projecte.events.ToolTipEvent;
import net.minecraft.item.ItemStack;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.math.BigInteger;
import java.text.DecimalFormat;

@Mixin(value = ToolTipEvent.class, remap = false)
public abstract class MixinToolTipEvent {

    private static final ThreadLocal<ItemStack> PNL_STACK = new ThreadLocal<>();

    @Inject(method = "tTipEvent(Lnet/minecraftforge/event/entity/player/ItemTooltipEvent;)V",
            at = @At("HEAD"), remap = false)
    private static void pnl$begin(ItemTooltipEvent event, CallbackInfo ci) {
        PNL_STACK.set(event.getItemStack());
    }

    @Inject(method = "tTipEvent(Lnet/minecraftforge/event/entity/player/ItemTooltipEvent;)V",
            at = @At("RETURN"), remap = false)
    private static void pnl$end(ItemTooltipEvent event, CallbackInfo ci) {
        PNL_STACK.remove();
    }

    @Redirect(method = "tTipEvent(Lnet/minecraftforge/event/entity/player/ItemTooltipEvent;)V",
            at = @At(value = "INVOKE", target = "Ljava/text/DecimalFormat;format(J)Ljava/lang/String;",
                    ordinal = 0, remap = false),
            remap = false, require = 0)
    private static String pnl$single(DecimalFormat fmt, long value) {
        ItemStack stack = PNL_STACK.get();
        BigInteger big = stack == null ? null : BigItemEmc.get(stack);
        if (big == null) {
            return fmt.format(value);
        }
        return ClientEmc.formatLikeProjectEX(big, false);
    }

    @Redirect(method = "tTipEvent(Lnet/minecraftforge/event/entity/player/ItemTooltipEvent;)V",
            at = @At(value = "INVOKE", target = "Ljava/text/DecimalFormat;format(Ljava/lang/Object;)Ljava/lang/String;",
                    remap = false),
            remap = false, require = 0)
    private static String pnl$stack(DecimalFormat fmt, Object number) {
        ItemStack stack = PNL_STACK.get();
        BigInteger big = stack == null ? null : BigItemEmc.get(stack);
        if (big == null || !(number instanceof BigInteger)) {
            return fmt.format(number);
        }
        return fmt.format(big.multiply(BigInteger.valueOf(stack.getCount())));
    }
}
