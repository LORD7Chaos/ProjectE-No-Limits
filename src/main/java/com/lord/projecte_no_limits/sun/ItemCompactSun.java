package com.lord.projecte_no_limits.sun;

import net.minecraft.block.Block;
import net.minecraft.item.EnumRarity;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;

public final class ItemCompactSun extends ItemBlock {
    public ItemCompactSun(Block block) {
        super(block);
        setRegistryName(block.getRegistryName());
    }
    @Override public EnumRarity getRarity(ItemStack stack) { return EnumRarity.EPIC; }
}
