package com.zhousproudphoenix.hollow.common.data;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import lombok.Data;

@Data
public class AgentAttributeData implements IData {
    private Long etherCorruption;                       // 以太侵蚀
    private Long etherCorruptionRate;                   // 以太侵蚀速度
    private Float etherRes;                             // 以太侵蚀抗性
    private Long hollowExplorationTickCount;            // 刷新搜索距离玩家最近空洞tick计数器
    private Long etherCorruptionTickCount;              // 以太侵蚀tick计数器
    private Long removeEtherCorruptionTickCount;        // 清除以太侵蚀的tick计数器
    private HollowAttributeData nearestHollow;          // 距离玩家最近的空洞数据
    private float armorEtherRes;                        // 盔甲带来的以太侵蚀抗性

    public AgentAttributeData() {
        etherCorruption = 0L;
        etherCorruptionRate = 400L;
        etherRes = 1f;
        hollowExplorationTickCount = 1L;
        etherCorruptionTickCount = 1L;
        removeEtherCorruptionTickCount = 1L;
        nearestHollow = null;
        armorEtherRes = 0f;
    }

    @Override
    public void saveNBT(CompoundTag tag) {
        if (hollowExplorationTickCount != null) {
            tag.putLong("hollowExplorationTickCount", hollowExplorationTickCount);
        }
        if (etherCorruption != null) {
            tag.putLong("etherCorruption", etherCorruption);
        }
        if (etherCorruptionRate != null) {
            tag.putLong("etherCorruptionRate", etherCorruptionRate);
        }
        if (etherRes != null) {
            tag.putFloat("etherRes", etherRes);
        }
        if (etherCorruptionTickCount != null) {
            tag.putLong("etherCorruptionTickCount", etherCorruptionTickCount);
        }
        if (removeEtherCorruptionTickCount != null) {
            tag.putLong("removeEtherCorruptionTickCount", removeEtherCorruptionTickCount);
        }
        if (nearestHollow != null) {
            nearestHollow.saveNBT(tag);
        }
        tag.putFloat("armorEtherRes", armorEtherRes);
    }

    @Override
    public void loadNBT(CompoundTag tag) {
        hollowExplorationTickCount = tag.getLong("hollowExplorationTickCount");
        etherCorruption = tag.getLong("etherCorruption");
        etherCorruptionRate = tag.getLong("etherCorruptionRate");
        etherRes = tag.getFloat("etherRes");
        etherCorruptionTickCount = tag.getLong("etherCorruptionTickCount");
        removeEtherCorruptionTickCount = tag.getLong("removeEtherCorruptionTickCount");
        nearestHollow = new HollowAttributeData();
        nearestHollow.loadNBT(tag);
        armorEtherRes = tag.getFloat("armorEtherRes");
    }

    @Override
    public void encode(FriendlyByteBuf buffer) {
        buffer.writeLong(etherCorruption);
        buffer.writeLong(etherCorruptionRate);
        buffer.writeFloat(etherRes);
        buffer.writeLong(hollowExplorationTickCount);
        buffer.writeLong(etherCorruptionTickCount);
        buffer.writeLong(removeEtherCorruptionTickCount);
        if (nearestHollow != null) {
            nearestHollow.encode(buffer);
        }
        buffer.writeFloat(armorEtherRes);
    }

    @Override
    public void decode(FriendlyByteBuf buffer) {
        etherCorruption = buffer.readLong();
        etherCorruptionRate = buffer.readLong();
        etherRes = buffer.readFloat();
        hollowExplorationTickCount = buffer.readLong();
        etherCorruptionTickCount = buffer.readLong();
        removeEtherCorruptionTickCount = buffer.readLong();
        nearestHollow = new HollowAttributeData();
        nearestHollow.decode(buffer);
        armorEtherRes = buffer.readFloat();
    }
}
