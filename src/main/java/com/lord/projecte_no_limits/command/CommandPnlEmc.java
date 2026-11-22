package com.lord.projecte_no_limits.command;

import com.lord.projecte_no_limits.ProjectENoLimits;
import com.lord.projecte_no_limits.bigemc.BigEmc;
import com.lord.projecte_no_limits.item.BigItemEmc;
import com.lord.projecte_no_limits.item.BigCraftingEmc;
import com.lord.projecte_no_limits.net.PacketBigItems;
import moze_intel.projecte.api.ProjectEAPI;
import moze_intel.projecte.api.capabilities.IKnowledgeProvider;
import net.minecraft.command.CommandBase;
import net.minecraft.command.CommandException;
import net.minecraft.command.ICommandSender;
import net.minecraft.command.WrongUsageException;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.ItemStack;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.EnumHand;

import java.math.BigInteger;

public class CommandPnlEmc extends CommandBase {

    @Override
    public String getName() {
        return "pnlemc";
    }

    @Override
    public String getUsage(ICommandSender sender) {
        return "/pnlemc <add|remove|set> <amount> | /pnlemc itememc <amount|clear>";
    }

    @Override
    public int getRequiredPermissionLevel() {
        return 2;
    }

    @Override
    public void execute(MinecraftServer server, ICommandSender sender, String[] args) throws CommandException {
        if (args.length < 2) {
            throw new WrongUsageException(getUsage(sender));
        }
        EntityPlayerMP player = getCommandSenderAsPlayer(sender);

        if (args[0].equalsIgnoreCase("itememc")) {
            itemEmc(sender, player, args[1]);
            return;
        }

        IKnowledgeProvider provider = player.getCapability(ProjectEAPI.KNOWLEDGE_CAPABILITY, null);
        if (provider == null) {
            throw new WrongUsageException(getUsage(sender));
        }
        BigInteger n = parse(sender, args[1]);
        switch (args[0].toLowerCase()) {
            case "add":
                BigEmc.addBig(provider, n);
                break;
            case "remove":
                BigEmc.removeBig(provider, n);
                break;
            case "set":
                BigEmc.setTotal(provider, n);
                break;
            default:
                throw new WrongUsageException(getUsage(sender));
        }
        provider.sync(player);
    }

    private void itemEmc(ICommandSender sender, EntityPlayerMP player, String arg) throws CommandException {
        ItemStack held = player.getHeldItem(EnumHand.MAIN_HAND);
        if (held.isEmpty()) {
            held = player.getHeldItem(EnumHand.OFF_HAND);
        }
        if (held.isEmpty() || held.getItem().getRegistryName() == null) {
            throw new WrongUsageException(getUsage(sender));
        }
        String key = BigItemEmc.keyOf(held.getItem().getRegistryName().toString(), held.getItemDamage());
        if (arg.equalsIgnoreCase("clear")) {
            BigItemEmc.remove(key);
        } else {
            BigItemEmc.set(key, parse(sender, arg));
        }
        BigCraftingEmc.recalculate();
        BigItemEmc.refreshTomeCache();
        ProjectENoLimits.NETWORK.sendToAll(new PacketBigItems(BigItemEmc.snapshot()));
    }

    private BigInteger parse(ICommandSender sender, String s) throws CommandException {
        try {
            BigInteger n = new BigInteger(s);
            if (n.signum() >= 0) {
                return n;
            }
        } catch (NumberFormatException ignored) {
        }
        throw new WrongUsageException(getUsage(sender));
    }
}
