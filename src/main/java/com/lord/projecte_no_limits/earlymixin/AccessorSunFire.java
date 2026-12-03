package com.lord.projecte_no_limits.earlymixin;

import net.minecraft.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(Entity.class)
public interface AccessorSunFire {
    @Accessor("fire") void pnl$setFireTicks(int ticks);
}
