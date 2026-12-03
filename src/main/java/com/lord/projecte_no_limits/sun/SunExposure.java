package com.lord.projecte_no_limits.sun;

import com.lord.projecte_no_limits.Tags;
import com.lord.projecte_no_limits.earlymixin.AccessorSunFire;
import moze_intel.projecte.gameObjs.items.armor.DMArmor;
import moze_intel.projecte.gameObjs.items.armor.RMArmor;
import moze_intel.projecte.gameObjs.items.armor.GemArmorBase;
import net.minecraft.advancements.Advancement;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.init.MobEffects;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.util.math.Vec3d;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import net.minecraftforge.fml.common.gameevent.PlayerEvent;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public final class SunExposure {
    private static final Map<UUID, Integer> TIMERS = new HashMap<>();
    public static boolean automaticProtection(EntityPlayerMP player) { return player.isCreative() || player.isSpectator(); }
    public static boolean protective(ItemStack stack) {
        if (stack.isEmpty()) return false;
        Item item = stack.getItem();
        return item instanceof DMArmor || item instanceof RMArmor || item instanceof GemArmorBase;
    }
    private static int protectionLevel(EntityPlayerMP player) {
        int pieces = 0;
        for (ItemStack stack : player.inventory.armorInventory) if (protective(stack)) pieces++;
        // Original 1.16.5 casts its fractional attribute to int before multiplying by 4.
        return pieces == 4 ? 4 : 0;
    }
    private static boolean lookingAtSun(EntityPlayerMP player) {
        Vec3d eye = new Vec3d(player.posX, player.posY + player.getEyeHeight(), player.posZ);
        double yaw = Math.toRadians(player.rotationYaw), pitch = Math.toRadians(player.rotationPitch);
        Vec3d end = new Vec3d(eye.x - Math.sin(yaw)*Math.cos(pitch)*10D, eye.y - Math.sin(pitch)*10D, eye.z + Math.cos(yaw)*Math.cos(pitch)*10D);
        int minX = (int)Math.floor(Math.min(eye.x,end.x)), maxX = (int)Math.floor(Math.max(eye.x,end.x));
        int minZ = (int)Math.floor(Math.min(eye.z,end.z)), maxZ = (int)Math.floor(Math.max(eye.z,end.z));
        int y = player.getPosition().getY();
        if (!player.world.isBlockLoaded(new BlockPos(minX,y,minZ)) || !player.world.isBlockLoaded(new BlockPos(minX,y,maxZ)) ||
            !player.world.isBlockLoaded(new BlockPos(maxX,y,minZ)) || !player.world.isBlockLoaded(new BlockPos(maxX,y,maxZ))) return false;
        RayTraceResult hit = player.world.rayTraceBlocks(eye,end,false,false,true);
        return hit != null && hit.typeOfHit == RayTraceResult.Type.BLOCK && player.world.getBlockState(hit.getBlockPos()).getBlock() == SunRegistry.BLOCK;
    }
    @SubscribeEvent public static void tick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || event.player.world.isRemote || !(event.player instanceof EntityPlayerMP)) return;
        EntityPlayerMP player = (EntityPlayerMP) event.player;
        UUID id = player.getUniqueID();
        if (automaticProtection(player) || player.isDead) { TIMERS.remove(id); return; }
        int protection = protectionLevel(player);
        if (lookingAtSun(player)) {
            int time = TIMERS.getOrDefault(id, 0) + 1;
            TIMERS.put(id, time);
            if (time > 60 && protection < 4) {
                player.addPotionEffect(new PotionEffect(MobEffects.BLINDNESS,50,0,false,false));
                player.addPotionEffect(new PotionEffect(MobEffects.FIRE_RESISTANCE,2,0,false,false));
                ((AccessorSunFire)player).pnl$setFireTicks(2);
                if ((time - 1) % 15 == 0) player.attackEntityFrom(BlockCompactSun.STARE_AT_SUN,player.getMaxHealth()*0.4F);
                Advancement advancement = player.getServerWorld().getMinecraftServer().getAdvancementManager().getAdvancement(new ResourceLocation(Tags.MOD_ID,"blinded_by_the_light"));
                if (advancement != null) player.getAdvancements().grantCriterion(advancement,"blinded_by_the_light");
            }
        } else {
            Integer previous = TIMERS.remove(id);
            if (previous != null && previous >= 60 && protection < 4) ((AccessorSunFire)player).pnl$setFireTicks(10);
        }
        if (protection < 4) {
            boolean carries = player.getHeldItemOffhand().getItem() == SunRegistry.ITEM;
            for (ItemStack stack : player.inventory.mainInventory) if (stack.getItem() == SunRegistry.ITEM) { carries = true; break; }
            if (carries) player.addPotionEffect(new PotionEffect(MobEffects.SLOWNESS,5,3-protection,false,false));
        }
    }
    @SubscribeEvent public static void logout(PlayerEvent.PlayerLoggedOutEvent event) { TIMERS.remove(event.player.getUniqueID()); }
}
