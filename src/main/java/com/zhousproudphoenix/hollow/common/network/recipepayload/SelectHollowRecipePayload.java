package com.zhousproudphoenix.hollow.common.network.recipepayload;

import com.zhousproudphoenix.hollow.common.block.HollowCraftingTableBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public class SelectHollowRecipePayload {

    private final BlockPos pos;
    private final int index;

    public SelectHollowRecipePayload(BlockPos pos, int index) {
        this.pos = pos;
        this.index = index;
    }

    public BlockPos getPos() { return pos; }
    public int getIndex() { return index; }

    // ==================== 编码 ====================
    public void encode(FriendlyByteBuf buf) {
        buf.writeBlockPos(pos);
        buf.writeVarInt(index);
    }

    // ==================== 解码 ====================
    public static SelectHollowRecipePayload decode(FriendlyByteBuf buf) {
        BlockPos pos = buf.readBlockPos();
        int index = buf.readVarInt();
        return new SelectHollowRecipePayload(pos, index);
    }

    // ==================== 处理 ====================
    public static void handle(SelectHollowRecipePayload msg, Supplier<NetworkEvent.Context> ctxSupplier) {
        NetworkEvent.Context ctx = ctxSupplier.get();
        ctx.enqueueWork(() -> {
            ServerPlayer player = ctx.getSender();
            if (player != null
                    && player.level().getBlockEntity(msg.getPos())
                    instanceof HollowCraftingTableBlockEntity be) {
                be.setSelectedRecipe(msg.getIndex());
            }
        });
        ctx.setPacketHandled(true);
    }
}