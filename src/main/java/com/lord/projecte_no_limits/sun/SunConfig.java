package com.lord.projecte_no_limits.sun;

import net.minecraftforge.common.config.Config;
import com.lord.projecte_no_limits.Tags;

@Config(modid = Tags.MOD_ID, name = "projecte_no_limits_sun")
public final class SunConfig {
    @Config.RangeInt(min = 0)
    @Config.Comment("Base multiplicative bonus. Set to 0 and disable price compensation to disable the bonus.")
    public static int compactSunBonus = 10;
    @Config.Comment("Calculate a bonus from the EMC prices of Compact Sun and Final Power Flower, rounded up to the next ten.")
    public static boolean sunMultiplierPriceCompensation = true;
}
