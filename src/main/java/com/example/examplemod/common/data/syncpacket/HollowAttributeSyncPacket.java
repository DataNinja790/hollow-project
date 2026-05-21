package com.example.examplemod.common.data.syncpacket;

import com.example.examplemod.client.event.handler.ClientForgeEvents;
import com.example.examplemod.common.data.dto.HollowAttributeDTO;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.network.NetworkEvent;
import java.util.function.Supplier;

// HollowAttributeDTO的数据包裹
public record HollowAttributeSyncPacket(HollowAttributeDTO hollowAttributeDTO) {
    // 构造函数，解包
    public HollowAttributeSyncPacket(FriendlyByteBuf buffer) {
        this(new HollowAttributeDTO());
        hollowAttributeDTO.setCenterPos(buffer.readBlockPos());
        hollowAttributeDTO.setRadius(buffer.readInt());
        hollowAttributeDTO.setHollowName(buffer.readUtf());
    }

    // 打包方法
    public void toBytes(FriendlyByteBuf buffer) {
        buffer.writeBlockPos(hollowAttributeDTO.getCenterPos());
        buffer.writeInt(hollowAttributeDTO.getRadius());
        buffer.writeUtf(hollowAttributeDTO.getHollowName());
    }

    // 客户端收到包裹后的处理逻辑
    public void handle(Supplier<NetworkEvent.Context> contextSupplier) {
        NetworkEvent.Context context = contextSupplier.get();
        // 确保逻辑在客户端的主线程（渲染线程）里安全执行
        context.enqueueWork(() -> {

            // 收到服务端的坐标了！把它存进你渲染类里的全局静态变量中
            // 假设你在 ClientForgeEvents 里写了一个 public static BlockPos currentBlackHole = null;
            ClientForgeEvents.hollowAttributeDTO = this.hollowAttributeDTO;

        });
        context.setPacketHandled(true); // 告诉系统：包裹已签收
    }
}
