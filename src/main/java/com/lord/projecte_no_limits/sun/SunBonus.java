package com.lord.projecte_no_limits.sun;

import com.lord.projecte_no_limits.item.BigItemEmc;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockAccess;
import net.minecraftforge.fml.common.registry.ForgeRegistries;
import java.math.BigInteger;

public final class SunBonus {
    private SunBonus() {}
    public static boolean adjacent(IBlockAccess world, BlockPos pos, EnumFacing side) {
        return SunRegistry.BLOCK != null && world != null && world.getBlockState(pos.offset(side)).getBlock() == SunRegistry.BLOCK;
    }
    public static int multiplier() {
        if (SunRegistry.BLOCK == null || SunRegistry.ITEM == null) return 1;
        int base = Math.max(0, SunConfig.compactSunBonus);
        if (!SunConfig.sunMultiplierPriceCompensation) return base;
        Item flower = ForgeRegistries.ITEMS.getValue(new ResourceLocation("projectex", "power_flower"));
        if (flower == null) return base;
        BigInteger pf = BigItemEmc.cost(new ItemStack(flower, 1, 15));
        BigInteger sun = BigItemEmc.cost(new ItemStack(SunRegistry.BLOCK));
        if (pf == null || sun == null || pf.signum() <= 0 || sun.signum() <= 0) return base;
        return priceMultiplier(sun, pf, base);
    }
    public static int priceMultiplier(BigInteger sun, BigInteger flower, int base) {
        BigInteger ten = BigInteger.TEN;
        BigInteger diff = sun.add(flower).subtract(BigInteger.ONE).divide(flower).add(BigInteger.ONE);
        BigInteger rounded = diff.add(BigInteger.valueOf(9)).divide(ten).multiply(ten);
        return rounded.max(BigInteger.valueOf(base)).min(BigInteger.valueOf(Integer.MAX_VALUE)).intValue();
    }
    public static int at(IBlockAccess world, BlockPos pos, EnumFacing side) {
        if (!adjacent(world, pos, side)) return 1;
        return Math.max(1, multiplier());
    }
}
