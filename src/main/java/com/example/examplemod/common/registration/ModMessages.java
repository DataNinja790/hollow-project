package com.example.examplemod.common.registration;

import com.example.examplemod.ExampleMod;
import com.example.examplemod.common.data.syncpacket.HollowAttributeSyncPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;

public class ModMessages {
    private final static SimpleChannel INSTANCE = NetworkRegistry.ChannelBuilder
            .named(new ResourceLocation(ExampleMod.MOD_ID, "messages"))
            .networkProtocolVersion(() -> "1.0")
            .clientAcceptedVersions(s -> true)
            .serverAcceptedVersions(s -> true)
            .simpleChannel();;
    private static int packetId = 0; // 包的唯一 ID

    // 注册数据包
    public static void register() {
        // 添加HollowAttributeSyncPacket数据包
        INSTANCE.messageBuilder(HollowAttributeSyncPacket.class, packetId++, NetworkDirection.PLAY_TO_CLIENT)
                .decoder(HollowAttributeSyncPacket::new)                    // 怎么拆包
                .encoder(HollowAttributeSyncPacket::toBytes)                // 怎么打包
                .consumerMainThread(HollowAttributeSyncPacket::handle)      // 收到后交给谁处理
                .add();
    }

    // 封装一个发包给特定玩家的方法
    public static void sendToPlayer(Object message, ServerPlayer player) {
        INSTANCE.send(PacketDistributor.PLAYER.with(() -> player), message);
    }
}
