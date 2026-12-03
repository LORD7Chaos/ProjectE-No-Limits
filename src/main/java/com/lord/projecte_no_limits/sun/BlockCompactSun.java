package com.lord.projecte_no_limits.sun;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.block.material.MapColor;
import net.minecraft.block.material.EnumPushReaction;
import net.minecraft.block.state.IBlockState;
import net.minecraft.client.resources.I18n;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.ItemStack;
import net.minecraft.util.DamageSource;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import javax.annotation.Nullable;
import java.util.List;

public final class BlockCompactSun extends Block {
    public static final DamageSource WALK_ON_SUN = new DamageSource("walk_on_sun");
    public static final DamageSource STARE_AT_SUN = new DamageSource("stare_at_sun");
    public BlockCompactSun() {
        super(Material.ROCK, MapColor.YELLOW);
        setHardness(2000000F);
        setResistance(10000000F);
        setLightLevel(1F);
        setHarvestLevel("pickaxe", 0);
        setRegistryName("projecte_no_limits", "compact_sun");
        setTranslationKey("projecte_no_limits.compact_sun");
        setCreativeTab(SunRegistry.TAB);
    }
    public EnumPushReaction getMobilityFlag(IBlockState state) { return EnumPushReaction.BLOCK; }
    public EnumPushReaction getPushReaction(IBlockState state) { return EnumPushReaction.BLOCK; }
    @Override public void onEntityWalk(World world, BlockPos pos, Entity entity) {
        if (!world.isRemote && entity instanceof EntityPlayerMP) {
            EntityPlayerMP player = (EntityPlayerMP) entity;
            if (!SunExposure.automaticProtection(player) && !SunExposure.protective(player.inventory.armorInventory.get(0))) {
                player.attackEntityFrom(WALK_ON_SUN, player.getMaxHealth() * 0.6F);
            }
        }
        super.onEntityWalk(world, pos, entity);
    }
    @Override @SideOnly(Side.CLIENT)
    public void addInformation(ItemStack stack, @Nullable World world, List<String> tooltip, ITooltipFlag flag) {
        tooltip.add(TextFormatting.GRAY + I18n.format("tile.projecte_no_limits.compact_sun.tooltip"));
        tooltip.add(TextFormatting.GRAY + I18n.format("tile.projecte_no_limits.compact_sun.tooltip2", SunBonus.multiplier()));
    }
}
