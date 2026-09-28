package com.zhousproudphoenix.hollow.common.data;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;

public class AgentAttributeData implements Data {
    private Long etherCorruption;                       // 以太侵蚀
    private Long etherCorruptionRate;                   // 以太侵蚀速度
    private Float etherRes;                             // 以太侵蚀抗性
    private Long hollowExplorationTickCount;            // 刷新搜索距离玩家最近空洞tick计数器
    private Long etherCorruptionTickCount;              // 以太侵蚀tick计数器
    private Long removeEtherCorruptionTickCount;        // 清除以太侵蚀的tick计数器
    private HollowAttributeData nearestHollow;          // 距离玩家最近的空洞数据
    private float armorEtherRes;                        // 盔甲带来的以太侵蚀抗性

    /**
     * 无参构造方法
     */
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

    /**
     * 存盘方法
     * @param tag 存盘中转站
     */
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

    /**
     * 读盘方法
     * @param tag 存盘中转站
     */
    public void loadNBT(CompoundTag tag) {
        hollowExplorationTickCount = tag.getLong("hollowExplorationTickCount");
        etherCorruption = tag.getLong("etherCorruption");
        etherCorruptionRate = tag.getLong("etherCorruptionRate");
        etherRes = tag.getFloat("etherRes");
        etherCorruptionTickCount = tag.getLong("etherCorruptionTickCount");
        removeEtherCorruptionTickCount = tag.getLong("removeEtherCorruptionTickCount");
        this.nearestHollow = new HollowAttributeData();
        this.nearestHollow.loadNBT(tag);
        this.armorEtherRes = tag.getFloat("armorEtherRes");
    }

    /**
     * 打包逻辑：将所有数据写入网络缓冲区
     * @param buffer 网络包
     */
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

    /**
     * 解包逻辑：从缓冲区读取数据并覆盖
     * @param buffer 网络包
     */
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

    @Override
    public String toString() {
        return "AgentAttributeData{" +
                "etherCorruption=" + etherCorruption +
                ", etherCorruptionRate=" + etherCorruptionRate +
                ", etherRes=" + etherRes +
                ", hollowExplorationTickCount=" + hollowExplorationTickCount +
                ", etherCorruptionTickCount=" + etherCorruptionTickCount +
                ", removeEtherCorruptionTickCount=" + removeEtherCorruptionTickCount +
                ", nearestHollo=" + nearestHollow +
                ", armorEtherRes=" + armorEtherRes +
                '}';
    }

    public Long getHollowExplorationTickCount() {
        return hollowExplorationTickCount;
    }

    public void setHollowExplorationTickCount(Long hollowExplorationTickCount) {
        this.hollowExplorationTickCount = hollowExplorationTickCount;
    }

    public Long getEtherCorruption() {
        return etherCorruption;
    }

    public void setEtherCorruption(Long etherCorruption) {
        this.etherCorruption = etherCorruption;
    }

    public Long getEtherCorruptionRate() {
        return etherCorruptionRate;
    }

    public void setEtherCorruptionRate(Long etherCorruptionRate) {
        this.etherCorruptionRate = etherCorruptionRate;
    }

    public Float getEtherRes() {
        return etherRes;
    }

    public void setEtherRes(Float etherRes) {
        this.etherRes = etherRes;
    }

    public Long getEtherCorruptionTickCount() { return etherCorruptionTickCount; }

    public void setEtherCorruptionTickCount(Long etherCorruptionTickCount) { this.etherCorruptionTickCount = etherCorruptionTickCount; }

    public Long getRemoveEtherCorruptionTickCount() {
        return removeEtherCorruptionTickCount;
    }

    public void setRemoveEtherCorruptionTickCount(Long removeEtherCorruptionTickCount) {
        this.removeEtherCorruptionTickCount = removeEtherCorruptionTickCount;
    }

    public float getArmorEtherRes() {
        return armorEtherRes;
    }

    public void setArmorEtherRes(float armorEtherRes) {
        this.armorEtherRes = armorEtherRes;
    }

    public HollowAttributeData getNearestHollow() {
        return nearestHollow;
    }

    public void setNearestHollow(HollowAttributeData hollowAttributeData) {
        this.nearestHollow = hollowAttributeData;
    }
}
