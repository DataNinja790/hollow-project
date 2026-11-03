package com.zhousproudphoenix.hollow.common.data;

import com.zhousproudphoenix.hollow.common.entity.misc.hollowfissureleading.HollowFissureLeadingType;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.Tag;
import net.minecraft.network.FriendlyByteBuf;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Getter
@Setter
public class HollowAttributeData implements IData {
    // NBT 键名常量
    public static final String NBT_CENTER_POS = "centerPos";
    public static final String NBT_RADIUS = "radius";
    public static final String NBT_HOLLOW_NAME = "hollowName";
    public static final String NBT_FISSURE_LEADING = "hollowFissureLeading";
    public static final String NBT_FISSURE_SPAWN_COOLDOWN = "hollowFissureSpawnCooldown";
    public static final String NBT_TICK = "tick";

    // 裂隙内部 NBT 结构键名
    public static final String NBT_FISSURE_TYPE = "type";
    public static final String NBT_FISSURE_UUID = "uuid";
    public static final String NBT_FISSURE_POS = "pos";

    // 空洞圆心坐标（给一个默认值防止空指针）
    private BlockPos centerPos = BlockPos.ZERO;
    // 空洞半径
    private int radius;
    // 空洞名称
    private String hollowName = "";
    // 空洞裂隙 (外层Key: 裂隙类型, 内层Key: 实体UUID, Value: 坐标)
    private Map<HollowFissureLeadingType, Map<UUID, BlockPos>> hollowFissureLeading = new HashMap<>();
    // 空洞裂隙生成间隔
    private int fissureSpawnCooldown;
    // 记录从出生到现在有几个tick
    private int tick;

    @Override
    public void saveNBT(CompoundTag tag) {
        tag.put(NBT_CENTER_POS, NbtUtils.writeBlockPos(centerPos));
        tag.putInt(NBT_RADIUS, radius);
        tag.putString(NBT_HOLLOW_NAME, hollowName);
        if (hollowFissureLeading != null && !hollowFissureLeading.isEmpty()) {
            ListTag listTag = new ListTag();
            for (Map.Entry<HollowFissureLeadingType, Map<UUID, BlockPos>> outerEntry : hollowFissureLeading.entrySet()) {
                HollowFissureLeadingType type = outerEntry.getKey();
                for (Map.Entry<UUID, BlockPos> innerEntry : outerEntry.getValue().entrySet()) {
                    CompoundTag fissureTag = new CompoundTag();
                    fissureTag.putInt(NBT_FISSURE_TYPE, type.getId());
                    fissureTag.putUUID(NBT_FISSURE_UUID, innerEntry.getKey());
                    fissureTag.put(NBT_FISSURE_POS, NbtUtils.writeBlockPos(innerEntry.getValue()));
                    listTag.add(fissureTag);
                }
            }
            tag.put(NBT_FISSURE_LEADING, listTag);
        }
        tag.putInt(NBT_FISSURE_SPAWN_COOLDOWN, fissureSpawnCooldown);
        tag.putInt(NBT_TICK, tick);
    }

    @Override
    public void loadNBT(CompoundTag tag) {
        if (tag.contains(NBT_CENTER_POS)) {
            centerPos = NbtUtils.readBlockPos(tag.getCompound(NBT_CENTER_POS));
        }
        radius = tag.getInt(NBT_RADIUS);
        hollowName = tag.getString(NBT_HOLLOW_NAME);
        hollowFissureLeading = new HashMap<>();
        if (tag.contains(NBT_FISSURE_LEADING, Tag.TAG_LIST)) {
            ListTag listTag = tag.getList(NBT_FISSURE_LEADING, Tag.TAG_COMPOUND);
            for (int i = 0; i < listTag.size(); i++) {
                CompoundTag fissureTag = listTag.getCompound(i);
                int typeId = fissureTag.getInt(NBT_FISSURE_TYPE);
                HollowFissureLeadingType type = HollowFissureLeadingType.byId(typeId);
                if (fissureTag.hasUUID(NBT_FISSURE_UUID)) {
                    UUID uuid = fissureTag.getUUID(NBT_FISSURE_UUID);
                    BlockPos pos = NbtUtils.readBlockPos(fissureTag.getCompound(NBT_FISSURE_POS));
                    hollowFissureLeading.computeIfAbsent(type, k -> new HashMap<>()).put(uuid, pos);
                }
            }
        }
        fissureSpawnCooldown = tag.getInt(NBT_FISSURE_SPAWN_COOLDOWN);
        tick = tag.getInt(NBT_TICK);
    }

    @Override
    public void encode(FriendlyByteBuf buffer) {
        buffer.writeBlockPos(centerPos);
        buffer.writeInt(radius);
        buffer.writeUtf(hollowName);
        if (hollowFissureLeading != null) {
            buffer.writeVarInt(hollowFissureLeading.size());
            for (Map.Entry<HollowFissureLeadingType, Map<UUID, BlockPos>> outerEntry : hollowFissureLeading.entrySet()) {
                HollowFissureLeadingType type = outerEntry.getKey();
                Map<UUID, BlockPos> innerMap = outerEntry.getValue();
                buffer.writeVarInt(type.getId());
                buffer.writeVarInt(innerMap.size());
                for (Map.Entry<UUID, BlockPos> innerEntry : innerMap.entrySet()) {
                    buffer.writeUUID(innerEntry.getKey());
                    buffer.writeBlockPos(innerEntry.getValue());
                }
            }
        }
        else {
            buffer.writeVarInt(0);
        }
        buffer.writeInt(fissureSpawnCooldown);
        buffer.writeInt(tick);
    }

    @Override
    public void decode(FriendlyByteBuf buffer) {
        centerPos = buffer.readBlockPos();
        radius = buffer.readInt();
        hollowName = buffer.readUtf();
        hollowFissureLeading = new HashMap<>();
        int outerSize = buffer.readVarInt();
        for (int i = 0; i < outerSize; i++) {
            int typeId = buffer.readVarInt();
            HollowFissureLeadingType type = HollowFissureLeadingType.byId(typeId);
            int innerSize = buffer.readVarInt();
            Map<UUID, BlockPos> innerMap = new HashMap<>();
            for (int j = 0; j < innerSize; j++) {
                UUID uuid = buffer.readUUID();
                BlockPos pos = buffer.readBlockPos();
                innerMap.put(uuid, pos);
            }
            hollowFissureLeading.put(type, innerMap);
        }
        fissureSpawnCooldown = buffer.readInt();
        tick = buffer.readInt();
    }
}