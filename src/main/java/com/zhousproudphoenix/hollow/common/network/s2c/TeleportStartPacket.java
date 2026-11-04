package com.zhousproudphoenix.hollow.common.network.s2c;

import com.zhousproudphoenix.hollow.client.teleport.TeleportSequence;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

/**
 * 服务端 → 客户端：开始播放传送过场。
 *
 * <p>只带时长和目标坐标；时序由服务端掌握，客户端只负责表现。
 */
public class TeleportStartPacket {

    private final int durationTicks;
    private final double targetX;
    private final double targetY;
    private final double targetZ;

    public TeleportStartPacket(int durationTicks, double targetX, double targetY, double targetZ) {
        this.durationTicks = durationTicks;
        this.targetX = targetX;
        this.targetY = targetY;
        this.targetZ = targetZ;
    }

    public void encode(FriendlyByteBuf buffer) {
        buffer.writeVarInt(durationTicks);
        buffer.writeDouble(targetX);
        buffer.writeDouble(targetY);
        buffer.writeDouble(targetZ);
    }

    public static TeleportStartPacket decode(FriendlyByteBuf buffer) {
        return new TeleportStartPacket(
                buffer.readVarInt(),
                buffer.readDouble(),
                buffer.readDouble(),
                buffer.readDouble());
    }

    public void handle(Supplier<NetworkEvent.Context> contextSupplier) {
        NetworkEvent.Context context = contextSupplier.get();
        context.enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
                () -> () -> TeleportSequence.start(durationTicks, targetX, targetY, targetZ)));
        context.setPacketHandled(true);
    }
}
