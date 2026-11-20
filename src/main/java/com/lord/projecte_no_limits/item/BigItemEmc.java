package com.lord.projecte_no_limits.item;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import moze_intel.projecte.emc.EMCMapper;
import moze_intel.projecte.playerData.Transmutation;
import moze_intel.projecte.utils.ItemHelper;
import moze_intel.projecte.utils.EMCHelper;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraftforge.fml.common.registry.ForgeRegistries;
import java.util.List;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.common.Loader;

import java.io.File;
import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;

public final class BigItemEmc {

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    private static volatile Map<String, BigInteger> values = Collections.emptyMap();

    private BigItemEmc() {
    }

    public static boolean isEmpty() {
        return values.isEmpty();
    }

    public static BigInteger get(ItemStack stack) {
        Map<String, BigInteger> map = values;
        if (map.isEmpty() || stack == null || stack.isEmpty()) {
            return null;
        }
        ResourceLocation name = stack.getItem().getRegistryName();
        if (name == null) {
            return null;
        }
        BigInteger v = map.get(name.toString() + ":" + stack.getMetadata());
        return v != null ? v : map.get(name.toString());
    }

    public static boolean isBig(ItemStack stack) {
        return get(stack) != null;
    }

    public static BigInteger cost(ItemStack stack) {
        BigInteger big = get(stack);
        if (big != null) {
            return big;
        }
        long l = EMCHelper.getEmcValue(stack);
        return l > 0L ? BigInteger.valueOf(l) : null;
    }

    public static BigInteger sell(BigInteger value) {
        double loss = EMCMapper.covalenceLoss;
        if (loss == 1.0D) {
            return value;
        }
        BigInteger r = new BigDecimal(value).multiply(BigDecimal.valueOf(loss)).toBigInteger();
        if (r.signum() < 1) {
            return EMCMapper.covalenceLossRounding ? BigInteger.ONE : BigInteger.ZERO;
        }
        return r;
    }

    public static BigInteger clampToLong(BigInteger v) {
        return v.compareTo(BigInteger.valueOf(Long.MAX_VALUE)) > 0 ? BigInteger.valueOf(Long.MAX_VALUE) : v;
    }

    public static String keyOf(String registryName, int meta) {
        return registryName + ":" + meta;
    }

    public static synchronized void set(String key, BigInteger value) {
        Map<String, BigInteger> copy = new LinkedHashMap<>(values);
        copy.put(key, value);
        values = copy;
        save();
    }

    public static synchronized boolean remove(String key) {
        if (!values.containsKey(key)) {
            return false;
        }
        Map<String, BigInteger> copy = new LinkedHashMap<>(values);
        copy.remove(key);
        values = copy;
        save();
        return true;
    }

    public static Map<String, String> snapshot() {
        Map<String, String> out = new HashMap<>();
        for (Map.Entry<String, BigInteger> e : values.entrySet()) {
            out.put(e.getKey(), e.getValue().toString());
        }
        return out;
    }

    public static void replaceAll(Map<String, String> incoming) {
        Map<String, BigInteger> copy = new LinkedHashMap<>();
        for (Map.Entry<String, String> e : incoming.entrySet()) {
            try {
                BigInteger v = new BigInteger(e.getValue());
                if (v.signum() > 0) {
                    copy.put(e.getKey(), v);
                }
            } catch (NumberFormatException ignored) {
            }
        }
        values = copy;
    }

    public static void appendTo(List<ItemStack> list) {
        for (String key : values.keySet()) {
            String[] p = key.split(":");
            if (p.length < 2) {
                continue;
            }
            int meta = 0;
            if (p.length >= 3) {
                try {
                    meta = Integer.parseInt(p[2]);
                } catch (NumberFormatException e) {
                    continue;
                }
            }
            Item item = ForgeRegistries.ITEMS.getValue(new ResourceLocation(p[0], p[1]));
            if (item == null) {
                continue;
            }
            ItemStack s = new ItemStack(item, 1, meta);
            if (!s.isEmpty() && !ItemHelper.containsItemStack(list, s)) {
                list.add(s);
            }
        }
    }

    public static void refreshTomeCache() {
        if (!EMCMapper.emc.isEmpty()) {
            Transmutation.cacheFullKnowledge();
        }
    }

    private static File file() {
        return new File(Loader.instance().getConfigDir(), "projecte_no_limits_big_items.json");
    }

    public static synchronized void load() {
        File f = file();
        if (!f.isFile()) {
            values = Collections.emptyMap();
            return;
        }
        try (Reader r = Files.newBufferedReader(f.toPath(), StandardCharsets.UTF_8)) {
            Map<String, String> raw = GSON.fromJson(r, new TypeToken<Map<String, String>>() {
            }.getType());
            replaceAll(raw == null ? Collections.<String, String>emptyMap() : raw);
            refreshTomeCache();
        } catch (IOException | RuntimeException e) {
            System.err.println("[ProjectE No Limits] could not read " + f + ": " + e);
        }
    }

    private static void save() {
        try (Writer w = Files.newBufferedWriter(file().toPath(), StandardCharsets.UTF_8)) {
            GSON.toJson(snapshot(), w);
        } catch (IOException e) {
            System.err.println("[ProjectE No Limits] could not write big item EMC file: " + e);
        }
    }
}
