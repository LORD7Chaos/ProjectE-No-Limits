package com.lord.projecte_no_limits.bigemc;

import java.math.BigDecimal;
import java.math.BigInteger;

public final class BigEmcFormat {

    private static final char[] LETTERS = {'M', 'G', 'T', 'P', 'E', 'Z', 'Y', 'R', 'Q'};

    private BigEmcFormat() {
    }

    public static String full(BigInteger v) {
        String s = v.toString();
        StringBuilder sb = new StringBuilder();
        int first = s.length() % 3;
        if (first > 0) {
            sb.append(s, 0, first);
        }
        for (int i = first; i < s.length(); i += 3) {
            if (sb.length() > 0) {
                sb.append(',');
            }
            sb.append(s, i, i + 3);
        }
        return sb.toString();
    }

    public static double mantissa(BigInteger v, int exp) {
        return new BigDecimal(v).movePointLeft(exp).doubleValue();
    }

    public static String compact(BigInteger v) {
        if (v.compareTo(BigInteger.valueOf(1_000_000L)) < 0) {
            return full(v);
        }
        int digits = v.toString().length();
        int exp = (digits - 1) / 3 * 3;
        if (exp > 30) {
            return scientific(v);
        }
        return String.format("%.02f", mantissa(v, exp)) + LETTERS[exp / 3 - 2];
    }

    public static String scientific(BigInteger v) {
        int e = v.toString().length() - 1;
        return String.format("%.02fe%d", mantissa(v, e), e);
    }
}
