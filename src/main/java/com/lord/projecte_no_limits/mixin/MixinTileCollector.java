package com.lord.projecte_no_limits.mixin;

import com.latmod.mods.projectex.ProjectEXConfig;
import com.latmod.mods.projectex.tile.TileCollector;
import com.lord.projecte_no_limits.sun.SunBonus;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumFacing;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(value = TileCollector.class, remap = false)
public abstract class MixinTileCollector extends TileEntity {
    @SuppressWarnings({"mixin", "target"})
    @Redirect(method = {"update()V", "func_73660_a()V"}, at = @At(value = "FIELD",
            target = "Lcom/latmod/mods/projectex/ProjectEXConfig$BlockTier;collector_output:D", remap = false), remap = false, require = 1)
    private double pnl$sunOutput(ProjectEXConfig.BlockTier tier) {
        return tier.collector_output * SunBonus.at(world, pos, EnumFacing.UP);
    }
}
