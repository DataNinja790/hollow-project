package com.zhousproudphoenix.hollow.common.registration;

import com.zhousproudphoenix.hollow.Hollow;
import com.zhousproudphoenix.hollow.common.network.recipepayload.SelectHollowRecipePayload;
import com.zhousproudphoenix.hollow.common.network.syncpacket.AgentAttributeSyncPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;

public class MessagesRegistration {
    private final static SimpleChannel INSTANCE = NetworkRegistry.ChannelBuilder
            .named(new ResourceLocation(Hollow.MOD_ID, "messages"))
            .networkProtocolVersion(() -> "1.0")
            .clientAcceptedVersions(s -> true)
            .serverAcceptedVersions(s -> true)
            .simpleChannel();
    private static int packetId = 0; // 包的唯一 ID

    // 注册数据包
    public static void register() {
        // 添加AgentAttributeSyncPacker数据包
        INSTANCE.messageBuilder(AgentAttributeSyncPacket.class, packetId++, NetworkDirection.PLAY_TO_CLIENT)
                .decoder(AgentAttributeSyncPacket::decode)                      // 怎么拆包
                .encoder(AgentAttributeSyncPacket::encode)                      // 怎么打包
                .consumerMainThread(AgentAttributeSyncPacket::handle)           // 收到后交给谁处理
                .add();
        // 客户端 → 服务端：切换合成台选中的配方
        INSTANCE.messageBuilder(SelectHollowRecipePayload.class, packetId++, NetworkDirection.PLAY_TO_SERVER)
                .decoder(SelectHollowRecipePayload::decode)
                .encoder(SelectHollowRecipePayload::encode)
                .consumerMainThread(SelectHollowRecipePayload::handle)
                .add();
    }
    /** 客户端 → 服务端：切换合成台选中的配方 */
    public static void sendSelectRecipe(net.minecraft.core.BlockPos pos, int index) {
        INSTANCE.sendToServer(new SelectHollowRecipePayload(pos, index));
    }

    // 封装一个发包给特定玩家的方法
    public static void sendToPlayer(Object message, ServerPlayer player) {
        INSTANCE.send(PacketDistributor.PLAYER.with(() -> player), message);
    }

}
