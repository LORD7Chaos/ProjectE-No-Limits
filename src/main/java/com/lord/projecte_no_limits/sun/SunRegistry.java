package com.lord.projecte_no_limits.sun;

import com.lord.projecte_no_limits.Tags;
import net.minecraft.block.Block;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.fml.common.Loader;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

@Mod.EventBusSubscriber(modid = Tags.MOD_ID)
public final class SunRegistry {
    public static CreativeTabs TAB;
    public static BlockCompactSun BLOCK;
    public static ItemCompactSun ITEM;

    @SubscribeEvent public static void blocks(RegistryEvent.Register<Block> event) {
        if (!Loader.isModLoaded("projectex")) return;
        TAB = new CreativeTabs(Tags.MOD_ID) {
            @Override public ItemStack createIcon() { return ITEM == null ? ItemStack.EMPTY : new ItemStack(ITEM); }
        };
        BLOCK = new BlockCompactSun();
        event.getRegistry().register(BLOCK);
    }

    @SubscribeEvent public static void items(RegistryEvent.Register<Item> event) {
        if (BLOCK == null) return;
        ITEM = new ItemCompactSun(BLOCK);
        event.getRegistry().register(ITEM);
        MinecraftForge.EVENT_BUS.register(SunExposure.class);
    }
}
