package com.lord.projecte_no_limits.net;

import com.lord.projecte_no_limits.bigemc.BigEmc;
import com.lord.projecte_no_limits.bigemc.IBigEmcHolder;
import io.netty.buffer.ByteBuf;
import moze_intel.projecte.api.ProjectEAPI;
import moze_intel.projecte.api.capabilities.IKnowledgeProvider;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraftforge.fml.common.network.ByteBufUtils;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;

import java.math.BigInteger;

public class PacketReserve implements IMessage {

    private String value = "0";

    public PacketReserve() {
    }

    public PacketReserve(BigInteger reserve) {
        this.value = reserve.toString();
    }

    @Override
    public void fromBytes(ByteBuf buf) {
        value = ByteBufUtils.readUTF8String(buf);
    }

    @Override
    public void toBytes(ByteBuf buf) {
        ByteBufUtils.writeUTF8String(buf, value);
    }

    public static class Handler implements IMessageHandler<PacketReserve, IMessage> {
        @Override
        public IMessage onMessage(PacketReserve msg, MessageContext ctx) {
            final BigInteger reserve = BigEmc.parse(msg.value);
            Minecraft.getMinecraft().addScheduledTask(() -> {
                EntityPlayer player = Minecraft.getMinecraft().player;
                if (player == null) {
                    return;
                }
                IKnowledgeProvider provider = player.getCapability(ProjectEAPI.KNOWLEDGE_CAPABILITY, null);
                if (provider instanceof IBigEmcHolder) {
                    ((IBigEmcHolder) provider).setPnlReserve(reserve);
                }
            });
            return null;
        }
    }
}
