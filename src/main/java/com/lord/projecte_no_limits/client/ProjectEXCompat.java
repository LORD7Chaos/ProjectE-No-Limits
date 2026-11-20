package com.lord.projecte_no_limits.client;

import com.latmod.mods.projectex.ProjectEXConfig;
import com.lord.projecte_no_limits.bigemc.BigEmcFormat;
import net.minecraft.client.gui.GuiScreen;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import java.math.BigInteger;

@SideOnly(Side.CLIENT)
final class ProjectEXCompat {

    private ProjectEXCompat() {
    }

    static String format(BigInteger v, boolean ignoreShift) {
        boolean compact = ProjectEXConfig.general.override_emc_formatter && (ignoreShift || !GuiScreen.isShiftKeyDown());
        return compact ? BigEmcFormat.compact(v) : BigEmcFormat.full(v);
    }
}
