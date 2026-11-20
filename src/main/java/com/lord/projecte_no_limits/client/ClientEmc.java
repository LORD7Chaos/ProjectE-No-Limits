package com.lord.projecte_no_limits.client;

import com.lord.projecte_no_limits.bigemc.BigEmc;
import com.lord.projecte_no_limits.bigemc.BigEmcFormat;
import moze_intel.projecte.api.ProjectEAPI;
import moze_intel.projecte.api.capabilities.IKnowledgeProvider;
import net.minecraft.client.Minecraft;
import net.minecraftforge.fml.common.Loader;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import java.math.BigInteger;

@SideOnly(Side.CLIENT)
public final class ClientEmc {

    public static final long RATE_MARKER = Long.MAX_VALUE - 1L;
    public static volatile BigInteger bigRateAbs = null;

    private static BigInteger lastTotal = null;
    private static BigInteger[] ring = new BigInteger[0];

    private ClientEmc() {
    }

    private static IKnowledgeProvider provider() {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.player == null) {
            return null;
        }
        return mc.player.getCapability(ProjectEAPI.KNOWLEDGE_CAPABILITY, null);
    }

    public static BigInteger totalIfFull() {
        IKnowledgeProvider p = provider();
        if (p == null || p.getEmc() < Long.MAX_VALUE) {
            return null;
        }
        BigInteger reserve = BigEmc.getReserve(p);
        return reserve.signum() > 0 ? BigEmc.LONG_MAX.add(reserve) : null;
    }

    public static BigInteger total() {
        IKnowledgeProvider p = provider();
        return p == null ? null : BigEmc.getTotal(p);
    }

    public static String formatLikeProjectEX(BigInteger v, boolean ignoreShift) {
        if (!Loader.isModLoaded("projectex")) {
            return BigEmcFormat.full(v);
        }
        return ProjectEXCompat.format(v, ignoreShift);
    }

    public static Long sampleRate(int samples) {
        IKnowledgeProvider p = provider();
        if (p == null) {
            lastTotal = null;
            return null;
        }
        BigInteger total = BigEmc.getTotal(p);
        if (ring.length != samples) {
            ring = new BigInteger[samples];
            java.util.Arrays.fill(ring, BigInteger.ZERO);
        }
        if (lastTotal == null) {
            lastTotal = total;
            return null;
        }
        System.arraycopy(ring, 1, ring, 0, ring.length - 1);
        ring[ring.length - 1] = total.subtract(lastTotal);
        lastTotal = total;
        if (total.compareTo(BigEmc.LONG_MAX) <= 0) {
            bigRateAbs = null;
            return null;
        }
        BigInteger sum = BigInteger.ZERO;
        for (BigInteger b : ring) {
            sum = sum.add(b);
        }
        BigInteger avg = sum.divide(BigInteger.valueOf(ring.length));
        if (avg.abs().compareTo(BigInteger.valueOf(RATE_MARKER)) >= 0) {
            bigRateAbs = avg.abs();
            return avg.signum() > 0 ? RATE_MARKER : -RATE_MARKER;
        }
        bigRateAbs = null;
        return avg.longValue();
    }
}
