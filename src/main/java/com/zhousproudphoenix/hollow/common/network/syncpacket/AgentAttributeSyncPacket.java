package com.zhousproudphoenix.hollow.common.network.syncpacket;

import com.zhousproudphoenix.hollow.common.data.AgentAttributeData;
import net.minecraft.client.Minecraft;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

import static com.zhousproudphoenix.hollow.common.capability.AgentAttributeCapability.AGENT_ATTRIBUTE_CAPABILITY;

public class AgentAttributeSyncPacket {
    private final AgentAttributeData agentAttributeData;

    /**
     * 有参构造
     * @param agentAttributeData 需要发出的数据包
     */
    public AgentAttributeSyncPacket(AgentAttributeData agentAttributeData) {
        this.agentAttributeData = agentAttributeData;
    }

    /**
     * 打包到网络包的方法
     * @param buffer 网络包
     */
    public void encode(FriendlyByteBuf buffer) {
        agentAttributeData.encode(buffer);
    }

    /**
     * 从网络包中解包
     * @param buffer 网络包
     */
    public static AgentAttributeSyncPacket decode(FriendlyByteBuf buffer) {
        AgentAttributeData agentAttributeData = new AgentAttributeData();
        agentAttributeData.decode(buffer);
        return new AgentAttributeSyncPacket(agentAttributeData);
    }

    /**
     * 客户端收到后的处理方法
     * @param contextSupplier 参数
     */
    public void handle(Supplier<NetworkEvent.Context> contextSupplier) {
        NetworkEvent.Context context = contextSupplier.get();
        context.enqueueWork(() -> {
            // 在客户端逻辑线程中执行
            Player player = Minecraft.getInstance().player;
            if (player != null) {
                player.getCapability(AGENT_ATTRIBUTE_CAPABILITY).ifPresent(clientData -> {
                    clientData.setEtherCorruption(this.agentAttributeData.getEtherCorruption());
                    clientData.setEtherCorruptionTickThreshold(this.agentAttributeData.getEtherCorruptionTickThreshold());
                    clientData.setEtherRes(this.agentAttributeData.getEtherRes());
                    clientData.setHollowExplorationTickCount(this.agentAttributeData.getHollowExplorationTickCount());
                    clientData.setEtherCorruptionTickCount(this.agentAttributeData.getEtherCorruptionTickCount());
                    clientData.setNearestHollow(this.agentAttributeData.getNearestHollow());
                });
            }
        });
        context.setPacketHandled(true);
    }
}
