package com.example.examplemod.common.data.capability;

import com.example.examplemod.common.data.AgentAttributeData;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.CapabilityManager;
import net.minecraftforge.common.capabilities.CapabilityToken;
import net.minecraftforge.common.capabilities.ICapabilitySerializable;
import net.minecraftforge.common.util.LazyOptional;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import static com.example.examplemod.common.event.handler.PlayerCapabilityHandler.AGENT_ATTRIBUTE_ID;

/**
 * 玩家在绝区零中的附加属性
 */
public class AgentAttributeCapability implements ICapabilitySerializable<CompoundTag> {
    // 绝区零玩家的附加属性
    private final AgentAttributeData agentAttributeData = new AgentAttributeData();

    // 创建一个“包装器”用于延迟加载 (LazyOptional)
    private final LazyOptional<AgentAttributeData> lazyOptional = LazyOptional.of(() -> agentAttributeData);

    public static final Capability<AgentAttributeData> AGENT_ATTRIBUTE_CAPABILITY =
            CapabilityManager.get(new CapabilityToken<>(){});

    @Override
    public @NotNull <T> LazyOptional<T> getCapability(@NotNull Capability<T> cap, @Nullable Direction side) {
        if (cap == AGENT_ATTRIBUTE_CAPABILITY) {
            // 返回这个实例的包装器
            return lazyOptional.cast();
        }
        return LazyOptional.empty();
    }

    /**
     * 存盘
     * @return
     */
    @Override
    public CompoundTag serializeNBT() {
        CompoundTag tag = new CompoundTag();
        agentAttributeData.saveNBT(tag);
        return tag;
    }

    /**
     * 读盘
     * @param nbt
     */
    @Override
    public void deserializeNBT(CompoundTag nbt) {
        agentAttributeData.loadNBT(nbt);
    }
}
