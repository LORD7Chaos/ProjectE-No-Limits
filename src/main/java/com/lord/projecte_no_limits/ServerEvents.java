package com.lord.projecte_no_limits;

import com.lord.projecte_no_limits.bigemc.BigEmc;
import com.lord.projecte_no_limits.item.BigItemEmc;
import com.lord.projecte_no_limits.item.BigCraftingEmc;
import moze_intel.projecte.api.event.EMCRemapEvent;
import net.minecraftforge.fml.common.eventhandler.EventPriority;
import com.lord.projecte_no_limits.net.PacketBigItems;
import com.lord.projecte_no_limits.net.PacketReserve;
import moze_intel.projecte.api.ProjectEAPI;
import moze_intel.projecte.api.capabilities.IKnowledgeProvider;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.PlayerEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

import java.math.BigInteger;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Mod.EventBusSubscriber(modid = Tags.MOD_ID)
public class ServerEvents {

    private static final Map<UUID, BigInteger> LAST_SENT = new HashMap<>();

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onEmcRemap(EMCRemapEvent event) {
        BigCraftingEmc.recalculate();
        ProjectENoLimits.NETWORK.sendToAll(new PacketBigItems(BigItemEmc.snapshot()));
    }

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || event.player.world.isRemote
                || !(event.player instanceof EntityPlayerMP)) {
            return;
        }
        EntityPlayerMP player = (EntityPlayerMP) event.player;
        IKnowledgeProvider provider = player.getCapability(ProjectEAPI.KNOWLEDGE_CAPABILITY, null);
        if (provider == null) {
            return;
        }
        BigEmc.refill(provider);

        BigInteger reserve = BigEmc.getReserve(provider);
        BigInteger last = LAST_SENT.get(player.getUniqueID());
        if (last == null) {
            last = BigInteger.ZERO;
        }
        if (!reserve.equals(last)) {
            LAST_SENT.put(player.getUniqueID(), reserve);
            ProjectENoLimits.NETWORK.sendTo(new PacketReserve(reserve), player);
        }
    }

    @SubscribeEvent
    public static void onLogout(PlayerEvent.PlayerLoggedOutEvent event) {
        LAST_SENT.remove(event.player.getUniqueID());
    }

    @SubscribeEvent
    public static void onLogin(PlayerEvent.PlayerLoggedInEvent event) {
        LAST_SENT.remove(event.player.getUniqueID());
        if (event.player instanceof EntityPlayerMP) {
            ProjectENoLimits.NETWORK.sendTo(new PacketBigItems(BigItemEmc.snapshot()), (EntityPlayerMP) event.player);
        }
    }
}
