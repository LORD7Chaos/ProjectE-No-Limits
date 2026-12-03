package com.lord.projecte_no_limits.sun;

import com.lord.projecte_no_limits.Tags;
import net.minecraft.client.renderer.block.model.ModelResourceLocation;
import net.minecraftforge.client.event.ModelRegistryEvent;
import net.minecraftforge.client.model.ModelLoader;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.relauncher.Side;

@Mod.EventBusSubscriber(modid = Tags.MOD_ID, value = Side.CLIENT)
public final class SunClient {
    @SubscribeEvent public static void models(ModelRegistryEvent event) {
        if (SunRegistry.ITEM == null) return;
        ModelLoader.setCustomModelResourceLocation(SunRegistry.ITEM, 0, new ModelResourceLocation(SunRegistry.ITEM.getRegistryName(), "inventory"));
    }
}
