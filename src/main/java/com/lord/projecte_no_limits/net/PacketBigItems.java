package com.lord.projecte_no_limits.net;

import com.lord.projecte_no_limits.item.BigItemEmc;
import io.netty.buffer.ByteBuf;
import net.minecraftforge.fml.common.network.ByteBufUtils;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;

import java.util.HashMap;
import java.util.Map;

public class PacketBigItems implements IMessage {

    private Map<String, String> data = new HashMap<>();

    public PacketBigItems() {
    }

    public PacketBigItems(Map<String, String> data) {
        this.data = data;
    }

    @Override
    public void fromBytes(ByteBuf buf) {
        int n = buf.readInt();
        data = new HashMap<>();
        for (int i = 0; i < n; i++) {
            String k = ByteBufUtils.readUTF8String(buf);
            String v = ByteBufUtils.readUTF8String(buf);
            data.put(k, v);
        }
    }

    @Override
    public void toBytes(ByteBuf buf) {
        buf.writeInt(data.size());
        for (Map.Entry<String, String> e : data.entrySet()) {
            ByteBufUtils.writeUTF8String(buf, e.getKey());
            ByteBufUtils.writeUTF8String(buf, e.getValue());
        }
    }

    public static class Handler implements IMessageHandler<PacketBigItems, IMessage> {
        @Override
        public IMessage onMessage(PacketBigItems msg, MessageContext ctx) {
            BigItemEmc.replaceAll(msg.data);
            net.minecraft.client.Minecraft.getMinecraft().addScheduledTask(BigItemEmc::refreshTomeCache);
            return null;
        }
    }
}
