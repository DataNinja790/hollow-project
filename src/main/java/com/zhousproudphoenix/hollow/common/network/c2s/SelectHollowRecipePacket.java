package com.zhousproudphoenix.hollow.common.network.c2s;

import com.zhousproudphoenix.hollow.common.block.hollowcraftingtable.HollowCraftingTableBlockEntity;
import lombok.Getter;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

@Getter
public class SelectHollowRecipePacket {

    private final BlockPos pos;
    private final int index;

    public SelectHollowRecipePacket(BlockPos pos, int index) {
        this.pos = pos;
        this.index = index;
    }

    public void encode(FriendlyByteBuf buf) {
        buf.writeBlockPos(pos);
        buf.writeVarInt(index);
    }

    public static SelectHollowRecipePacket decode(FriendlyByteBuf buf) {
        BlockPos pos = buf.readBlockPos();
        int index = buf.readVarInt();
        return new SelectHollowRecipePacket(pos, index);
    }

    public static void handle(SelectHollowRecipePacket msg, Supplier<NetworkEvent.Context> ctxSupplier) {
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