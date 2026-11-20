package com.lord.projecte_no_limits.mixin;

import net.minecraftforge.fml.common.Loader;
import zone.rong.mixinbooter.ILateMixinLoader;
import zone.rong.mixinbooter.MixinLoader;

import java.util.ArrayList;
import java.util.List;

@SuppressWarnings("deprecation")
@MixinLoader
public class PNLMixinLoader implements ILateMixinLoader {

    public static final String CORE_CONFIG = "mixins.projecte_no_limits.json";
    public static final String PROJECTEX_CONFIG = "mixins.projecte_no_limits.projectex.json";

    @Override
    public List<String> getMixinConfigs() {
        List<String> list = new ArrayList<>();
        list.add(CORE_CONFIG);
        if (Loader.isModLoaded("projectex")) {
            list.add(PROJECTEX_CONFIG);
        }
        return list;
    }

    public boolean shouldMixinConfigQueue(String mixinConfig) {
        return !PROJECTEX_CONFIG.equals(mixinConfig) || Loader.isModLoaded("projectex");
    }
}
