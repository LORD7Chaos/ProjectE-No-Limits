package com.lord.projecte_no_limits.bigemc;

import moze_intel.projecte.api.capabilities.IKnowledgeProvider;

import java.math.BigInteger;

public final class BigEmc {

    public static final String NBT_KEY = "pnl_reserve";
    public static final BigInteger LONG_MAX = BigInteger.valueOf(Long.MAX_VALUE);

    private BigEmc() {
    }

    public static BigInteger getReserve(IKnowledgeProvider p) {
        if (p instanceof IBigEmcHolder) {
            BigInteger r = ((IBigEmcHolder) p).getPnlReserve();
            return r == null ? BigInteger.ZERO : r;
        }
        return BigInteger.ZERO;
    }

    public static BigInteger getTotal(IKnowledgeProvider p) {
        return BigInteger.valueOf(p.getEmc()).add(getReserve(p));
    }

    public static BigInteger parse(String s) {
        if (s == null || s.isEmpty()) {
            return BigInteger.ZERO;
        }
        try {
            BigInteger v = new BigInteger(s);
            return v.signum() < 0 ? BigInteger.ZERO : v;
        } catch (NumberFormatException e) {
            return BigInteger.ZERO;
        }
    }

    public static void add(IKnowledgeProvider p, long value) {
        if (value <= 0L) {
            return;
        }
        long wallet = p.getEmc();
        long room = Long.MAX_VALUE - wallet;
        if (value <= room) {
            p.setEmc(wallet + value);
            return;
        }
        addBig(p, BigInteger.valueOf(value));
    }

    public static void addBig(IKnowledgeProvider p, BigInteger value) {
        if (value.signum() <= 0) {
            return;
        }
        BigInteger wallet = BigInteger.valueOf(p.getEmc());
        BigInteger room = LONG_MAX.subtract(wallet);
        if (value.compareTo(room) <= 0) {
            p.setEmc(wallet.add(value).longValue());
            return;
        }
        p.setEmc(Long.MAX_VALUE);
        if (p instanceof IBigEmcHolder) {
            IBigEmcHolder h = (IBigEmcHolder) p;
            h.setPnlReserve(getReserve(p).add(value.subtract(room)));
        }
    }

    public static void removeBig(IKnowledgeProvider p, BigInteger value) {
        if (value.signum() <= 0) {
            return;
        }
        BigInteger total = getTotal(p);
        setTotal(p, value.compareTo(total) >= 0 ? BigInteger.ZERO : total.subtract(value));
    }

    public static void setTotal(IKnowledgeProvider p, BigInteger total) {
        if (total.signum() < 0) {
            total = BigInteger.ZERO;
        }
        if (total.compareTo(LONG_MAX) <= 0) {
            p.setEmc(total.longValue());
            if (p instanceof IBigEmcHolder) {
                ((IBigEmcHolder) p).setPnlReserve(BigInteger.ZERO);
            }
        } else if (p instanceof IBigEmcHolder) {
            p.setEmc(Long.MAX_VALUE);
            ((IBigEmcHolder) p).setPnlReserve(total.subtract(LONG_MAX));
        } else {
            p.setEmc(Long.MAX_VALUE);
        }
    }

    public static void refill(IKnowledgeProvider p) {
        if (!(p instanceof IBigEmcHolder)) {
            return;
        }
        IBigEmcHolder h = (IBigEmcHolder) p;
        BigInteger reserve = h.getPnlReserve();
        if (reserve == null || reserve.signum() <= 0) {
            return;
        }
        long wallet = p.getEmc();
        if (wallet >= Long.MAX_VALUE) {
            return;
        }
        long need = Long.MAX_VALUE - wallet;
        BigInteger needBig = BigInteger.valueOf(need);
        if (reserve.compareTo(needBig) <= 0) {
            p.setEmc(wallet + reserve.longValue());
            h.setPnlReserve(BigInteger.ZERO);
        } else {
            p.setEmc(Long.MAX_VALUE);
            h.setPnlReserve(reserve.subtract(needBig));
        }
    }
}
