package com.zhousproudphoenix.hollow.common.registration;

import com.zhousproudphoenix.hollow.Hollow;
import com.zhousproudphoenix.hollow.common.network.recipepayload.SelectHollowRecipePayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.simple.SimpleChannel;

public class NetworkRegistration {

    private static final String PROTOCOL_VERSION = "1";

    public static final SimpleChannel INSTANCE = NetworkRegistry.newSimpleChannel(
            new ResourceLocation(Hollow.MOD_ID, "main"),
            () -> PROTOCOL_VERSION,
            PROTOCOL_VERSION::equals,
            PROTOCOL_VERSION::equals
    );

    private static int id = 0;

    public static void register() {
        INSTANCE.registerMessage(
                id++,
                SelectHollowRecipePayload.class,
                SelectHollowRecipePayload::encode,
                SelectHollowRecipePayload::decode,
                SelectHollowRecipePayload::handle
        );

        // 如果你还有 AgentAttributeSyncPacket，也在这里一起注册：
        // INSTANCE.registerMessage(id++, AgentAttributeSyncPacket.class,
        //         AgentAttributeSyncPacket::encode,
        //         AgentAttributeSyncPacket::decode,
        //         AgentAttributeSyncPacket::handle);
    }
}