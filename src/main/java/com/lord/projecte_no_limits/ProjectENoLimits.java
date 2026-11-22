package com.lord.projecte_no_limits;

import com.lord.projecte_no_limits.command.CommandPnlEmc;
import com.lord.projecte_no_limits.item.BigItemEmc;
import com.lord.projecte_no_limits.item.BigCraftingEmc;
import com.lord.projecte_no_limits.net.PacketBigItems;
import com.lord.projecte_no_limits.net.PacketReserve;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.event.FMLServerStartingEvent;
import net.minecraftforge.fml.common.network.NetworkRegistry;
import net.minecraftforge.fml.common.network.simpleimpl.SimpleNetworkWrapper;
import net.minecraftforge.fml.relauncher.Side;

@Mod(modid = Tags.MOD_ID, name = Tags.MOD_NAME, version = Tags.VERSION,
        dependencies = "required-after:mixinbooter;required-after:projecte;after:projectex")
public class ProjectENoLimits {

    public static final SimpleNetworkWrapper NETWORK = NetworkRegistry.INSTANCE.newSimpleChannel(Tags.MOD_ID);

    @Mod.EventHandler
    public void init(FMLInitializationEvent event) {
        NETWORK.registerMessage(PacketReserve.Handler.class, PacketReserve.class, 0, Side.CLIENT);
        NETWORK.registerMessage(PacketBigItems.Handler.class, PacketBigItems.class, 1, Side.CLIENT);
    }

    @Mod.EventHandler
    public void serverStarting(FMLServerStartingEvent event) {
        BigItemEmc.load();
        BigCraftingEmc.recalculate();
        event.registerServerCommand(new CommandPnlEmc());
    }
}
