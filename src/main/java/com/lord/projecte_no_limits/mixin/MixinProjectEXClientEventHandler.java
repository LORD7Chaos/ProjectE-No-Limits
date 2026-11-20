package com.lord.projecte_no_limits.mixin;

import com.latmod.mods.projectex.client.ProjectEXClientEventHandler;
import com.lord.projecte_no_limits.client.ClientEmc;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = ProjectEXClientEventHandler.class, remap = false)
public abstract class MixinProjectEXClientEventHandler {

    @Shadow(remap = false)
    private static int timer;

    @Shadow(remap = false)
    private static long[] emcsa;

    @Shadow(remap = false)
    public static long emcs;

    @Inject(method = "clientTick(Lnet/minecraftforge/fml/common/gameevent/TickEvent$ClientTickEvent;)V",
            at = @At("RETURN"), remap = false)
    private static void pnl$rate(TickEvent.ClientTickEvent event, CallbackInfo ci) {
        if (event.phase != TickEvent.Phase.END || timer != 0) {
            return;
        }
        Long rate = ClientEmc.sampleRate(emcsa.length);
        if (rate != null) {
            emcs = rate;
        }
    }
}
