package com.zhousproudphoenix.hollow.common.data;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import lombok.Data;

@Data
public class AgentAttributeData implements IData {
    // NBT 键名常量
    public static final String NBT_ETHER_CORRUPTION = "etherCorruption";
    public static final String NBT_ETHER_CORRUPTION_TICK_THRESHOLD = "etherCorruptionTickThreshold";
    public static final String NBT_ETHER_RES = "etherRes";
    public static final String NBT_HOLLOW_EXPLORATION_TICK_COUNT = "hollowExplorationTickCount";
    public static final String NBT_ETHER_CORRUPTION_TICK_COUNT = "etherCorruptionTickCount";
    public static final String NBT_REMOVE_ETHER_CORRUPTION_TICK_COUNT = "removeEtherCorruptionTickCount";
    public static final String NBT_NEAREST_HOLLOW = "nearestHollow";
    public static final String NBT_ARMOR_ETHER_RES = "armorEtherRes";
    public static final String NBT_ETHER_CORRUPTION_STATE = "etherCorruptionState";
    public static final String NBT_ETHER_CORRUPTION_LEVEL = "etherCorruptionLevel";

    private float etherRes;                             // 以太侵蚀抗性
    private float cachedArmorEtherRes;                  // 派生数据，不持久化（比如装备的以太侵蚀抗性）
    private HollowAttributeData nearestHollow;          // 距离玩家最近的空洞数据
    private long etherCorruption;                       // 以太侵蚀度
    private long etherCorruptionTickThreshold;          // 以太侵蚀tick阈值，每累积多少 tick 增加 1 点侵蚀度
    private long etherCorruptionTickCount;              // 以太侵蚀tick计数器
    private int etherCorruptionLevel;                   // 以太侵蚀等级
    private long removeEtherCorruptionTickCount;        // 清除以太侵蚀的tick计数器
    private long hollowExplorationTickCount;            // 刷新搜索距离玩家最近空洞tick计数器
    private float armorEtherRes;                        // 盔甲带来的以太侵蚀抗性
    private EtherCorruptionState etherCorruptionState;  // 玩家当前对于以太的状态
    private int hollowTeleportEffectCountdown;          // 空洞裂隙传送特效倒计时

    public AgentAttributeData() {
        etherCorruption = 0L;
        etherCorruptionTickThreshold = 20 * 2;
        etherRes = 1f;
        hollowExplorationTickCount = 1L;
        etherCorruptionTickCount = 1L;
        removeEtherCorruptionTickCount = 1L;
        nearestHollow = null;
        armorEtherRes = 0f;
        etherCorruptionState = EtherCorruptionState.DECREASING;
        hollowTeleportEffectCountdown = 0;
        etherCorruptionLevel = -1;
    }

    @Override
    public void saveNBT(CompoundTag tag) {
        tag.putLong(NBT_ETHER_CORRUPTION, etherCorruption);
        tag.putLong(NBT_ETHER_CORRUPTION_TICK_THRESHOLD, etherCorruptionTickThreshold);
        tag.putFloat(NBT_ETHER_RES, etherRes);
        tag.putLong(NBT_HOLLOW_EXPLORATION_TICK_COUNT, hollowExplorationTickCount);
        tag.putLong(NBT_ETHER_CORRUPTION_TICK_COUNT, etherCorruptionTickCount);
        tag.putLong(NBT_REMOVE_ETHER_CORRUPTION_TICK_COUNT, removeEtherCorruptionTickCount);
        tag.putFloat(NBT_ARMOR_ETHER_RES, armorEtherRes);
        tag.putInt(NBT_ETHER_CORRUPTION_STATE, etherCorruptionState.getValue());
        if (nearestHollow != null) {
            CompoundTag nearestHollowTag = new CompoundTag();
            nearestHollow.saveNBT(nearestHollowTag);
            tag.put(NBT_NEAREST_HOLLOW, nearestHollowTag);
        }
        tag.putInt(NBT_ETHER_CORRUPTION_LEVEL, etherCorruptionLevel);
    }

    @Override
    public void loadNBT(CompoundTag tag) {
        etherCorruption = tag.getLong(NBT_ETHER_CORRUPTION);
        etherCorruptionTickThreshold = tag.getLong(NBT_ETHER_CORRUPTION_TICK_THRESHOLD);
        etherRes = tag.getFloat(NBT_ETHER_RES);
        hollowExplorationTickCount = tag.getLong(NBT_HOLLOW_EXPLORATION_TICK_COUNT);
        etherCorruptionTickCount = tag.getLong(NBT_ETHER_CORRUPTION_TICK_COUNT);
        removeEtherCorruptionTickCount = tag.getLong(NBT_REMOVE_ETHER_CORRUPTION_TICK_COUNT);
        armorEtherRes = tag.getFloat(NBT_ARMOR_ETHER_RES);
        etherCorruptionState = EtherCorruptionState.fromValue(tag.getInt(NBT_ETHER_CORRUPTION_STATE));
        nearestHollow = new HollowAttributeData();
        if (tag.contains(NBT_NEAREST_HOLLOW)) {
            nearestHollow.loadNBT(tag.getCompound(NBT_NEAREST_HOLLOW));
        }
        if (tag.contains(NBT_ETHER_CORRUPTION_LEVEL)) {
            etherCorruptionLevel = tag.getInt(NBT_ETHER_CORRUPTION_LEVEL);
        }
        else {
            etherCorruptionLevel = 0;
        }
    }

    @Override
    public void encode(FriendlyByteBuf buffer) {
        buffer.writeLong(etherCorruption);
        buffer.writeLong(etherCorruptionTickThreshold);
        buffer.writeFloat(etherRes);
        buffer.writeLong(hollowExplorationTickCount);
        buffer.writeLong(etherCorruptionTickCount);
        buffer.writeLong(removeEtherCorruptionTickCount);
        if (nearestHollow != null) {
            nearestHollow.encode(buffer);
        }
        buffer.writeFloat(armorEtherRes);
        buffer.writeInt(hollowTeleportEffectCountdown);
        buffer.writeInt(etherCorruptionLevel);
    }

    @Override
    public void decode(FriendlyByteBuf buffer) {
        etherCorruption = buffer.readLong();
        etherCorruptionTickThreshold = buffer.readLong();
        etherRes = buffer.readFloat();
        hollowExplorationTickCount = buffer.readLong();
        etherCorruptionTickCount = buffer.readLong();
        removeEtherCorruptionTickCount = buffer.readLong();
        nearestHollow = new HollowAttributeData();
        nearestHollow.decode(buffer);
        armorEtherRes = buffer.readFloat();
        hollowTeleportEffectCountdown = buffer.readInt();
        etherCorruptionLevel = buffer.readInt();
    }

    public void copyFrom(AgentAttributeData source) {
        if (source == null) return;
        this.etherRes = source.etherRes;
        this.cachedArmorEtherRes = source.cachedArmorEtherRes;
        this.etherCorruption = source.etherCorruption;
        this.etherCorruptionTickThreshold = source.etherCorruptionTickThreshold;
        this.etherCorruptionTickCount = source.etherCorruptionTickCount;
        this.removeEtherCorruptionTickCount = source.removeEtherCorruptionTickCount;
        this.hollowExplorationTickCount = source.hollowExplorationTickCount;
        this.armorEtherRes = source.armorEtherRes;
        this.hollowTeleportEffectCountdown = source.hollowTeleportEffectCountdown;
        this.etherCorruptionState = source.etherCorruptionState;
        this.nearestHollow = source.nearestHollow;

    }

    /**
     * 以太侵蚀计数器自增 1
     */
    public void incrementEtherCorruption() {
        etherCorruption++;
    }

    /**
     * 以太侵蚀度自减 1（不低于 0）
     */
    public void decrementEtherCorruption() {
        etherCorruption--;
    }

    /**
     * 以太侵蚀 Tick 计数器自增 1
     */
    public void incrementEtherCorruptionTickCount() {
        etherCorruptionTickCount++;
    }

    /**
     * 清除以太侵蚀 Tick 计数器自增 1
     */
    public void incrementRemoveEtherCorruptionTickCount() {
        removeEtherCorruptionTickCount++;
    }

    /**
     * 刷新搜索最近空洞 Tick 计数器自增 1
     */
    public void incrementHollowExplorationTickCount() {
        hollowExplorationTickCount++;
    }

    public void incrementEtherCorruptionLevel() { etherCorruptionLevel++; }

    public void decrementEtherCorruptionLevel() {
        if (etherCorruptionLevel == -1) return;
        etherCorruptionLevel--;
    }

    /**
     * 空洞传送特效倒计时自减
     */
    public void decrementHollowTeleportEffectCountdown() {
        hollowTeleportEffectCountdown--;
    }
}
