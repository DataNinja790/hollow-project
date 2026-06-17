package com.example.examplemod.common.event.handler;

import com.example.examplemod.ExampleMod;
import com.example.examplemod.common.data.AgentAttributeData;
import com.example.examplemod.common.data.HollowAttributeData;
import com.example.examplemod.common.data.savedata.HollowManagerSaveData;
import com.example.examplemod.common.data.syncpacket.AgentAttributeSyncPacket;
import com.example.examplemod.common.registration.ModBiomes;
import com.example.examplemod.common.registration.ModEffects;
import com.example.examplemod.common.registration.ModMessages;
import com.example.examplemod.common.service.BiomeService;
import com.example.examplemod.common.service.impl.BiomeServiceImpl;
import com.example.examplemod.common.utils.BiomeUtils;
import com.example.examplemod.common.utils.MathUtils;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.biome.Biome;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.List;
import java.util.Objects;

import static com.example.examplemod.common.data.capability.AgentAttributeCapability.AGENT_ATTRIBUTE_CAPABILITY;

@Mod.EventBusSubscriber(modid = ExampleMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public class PlayerTickEvent {
    private static final BiomeService biomeService = new BiomeServiceImpl();
    // 24000 48000
    private static int nextGenerationTime = MathUtils.getRandomIntInRange(RandomSource.create(), 24000, 48000);

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        // 如果是客户端或不是主世界就直接返回
        if (event.phase != TickEvent.Phase.END || event.player.level().isClientSide()) return;
        Player player = event.player;
        if (!player.isAlive()) return;
        ServerLevel overworld = Objects.requireNonNull(player.getServer()).overworld();
        AgentAttributeData agentAttributeData = null;
        // 1. 获取 Optional 容器
        var optionalData = player.getCapability(AGENT_ATTRIBUTE_CAPABILITY);
        // 2. 检查是否存在
        if (optionalData.isPresent()) {
            // 3. 提取出真正的实例对象
            agentAttributeData = optionalData.resolve().get();
        }
        // 获取当前玩家的更新搜索距离玩家最近的tick计数
        long hollowExplorationTickCount = player.getCapability(AGENT_ATTRIBUTE_CAPABILITY)
                .map(AgentAttributeData::getHollowExplorationTickCount)
                .orElse(1L);
        long etherCorruptionTickCount = player.getCapability(AGENT_ATTRIBUTE_CAPABILITY)
                .map(AgentAttributeData::getEtherCorruptionTickCount)
                .orElse(1L);
        long etherCorruptionRate = player.getCapability(AGENT_ATTRIBUTE_CAPABILITY)
                .map(AgentAttributeData::getEtherCorruptionRate)
                .orElse(400L);
        Float etherRes = player.getCapability(AGENT_ATTRIBUTE_CAPABILITY)
                .map(AgentAttributeData::getEtherRes)
                .orElse(1f);
        // 每一秒更新玩家离玩家最近的空洞数据
        if (hollowExplorationTickCount % 20 == 0) {
            // 离玩家最近的空洞数据
            HollowAttributeData nearestHollow = null;
            double minDistance = Double.MAX_VALUE;
            // 获取存储的空洞数据列表
            HollowManagerSaveData hollowManagerSaveData = HollowManagerSaveData.get(overworld);
            List<HollowAttributeData> hollowAttributeDataList =
                    hollowManagerSaveData.getHollowManagerData().getHollowAttributeDataList();
            // 循环找离玩家最近并且已经加载了的空洞中心
            for (HollowAttributeData hollowAttributeData : hollowAttributeDataList) {
                // 获取当前空洞和玩家的距离
                double distance = BiomeUtils.getHorizontalDistanceSqr(player.blockPosition(), hollowAttributeData.getCenterPos());
                // 判断是否是最近的
                if (distance < minDistance) {
                    // 更新最近的空洞数据
                    nearestHollow = hollowAttributeData;
                    // 更新最小距离
                    minDistance = distance;
                }
            }
            // 有离当前玩家已加载的空洞
            if (nearestHollow != null) {
                // 更新距离玩家最近的空洞信息
                if (agentAttributeData != null) {
                    agentAttributeData.setNearestHollow(nearestHollow);
                }
                // 修改当前空洞范围内的群系
                BiomeUtils.forceSetBiomeInCylinder(
                        overworld,
                        nearestHollow.getCenterPos(),
                        nearestHollow.getRadius(),
                        ModBiomes.HOLLOW_BIOME
                );
                // 通知前端画空洞特效
                ModMessages.sendToPlayer(new AgentAttributeSyncPacket(agentAttributeData), (ServerPlayer) player);
            }
            // 重置搜索距离玩家最近的tick
            if (agentAttributeData != null) {
                agentAttributeData.setHollowExplorationTickCount(0L);
            }
        }
        // 判断当前是不是空洞群系，如果是则判断以太侵蚀是否加1
        // 生成新的空洞
//        if (tickCount % nextGenerationTime == 0) {
//            // 生成新的空洞
//            HollowAttributeData hollowAttributeData = biomeService.generateRandomHollow(
//                    overworld,
//                    "未知空洞",
//                    null
//            );
//            // 更新下次刷新空洞的时间
//            nextGenerationTime = MathUtils.getRandomIntInRange(RandomSource.create(), 24000, 48000);
//            System.out.println("生成新的空洞：" + hollowAttributeData);
//        }
        // 判断以太侵蚀有多少了，如果到上限了，给玩家一个以太buff
        if (agentAttributeData != null) {
            if (agentAttributeData.getEtherCorruption() >= 2) {
                MobEffectInstance infiniteEffect = new MobEffectInstance(
                        ModEffects.ETHER_CORRUPTION.get(),
                        -1,        // -1 代表无限，玩家不死或不主动移除就会一直存在
                        1,                  // 等级
                        false,              // isAmbient
                        true,               // isVisible (显示在右上角)
                        true                // showIcon
                );
                // 施加给玩家
                player.addEffect(infiniteEffect);
            }
            else {
                player.removeEffect(ModEffects.ETHER_CORRUPTION.get());
            }
        }
        // 获取当前位置的生物群系信息
        Holder<Biome> biomeHolder = player.level().getBiome(player.blockPosition());
        // 获取生物群系的 ResourceKey
        ResourceKey<Biome> biomeKey = biomeHolder.unwrapKey().orElse(null);
        if (biomeKey != null && agentAttributeData != null) {
            // 判断是不是在空洞群系，如果是给以太侵蚀tick计数器加一
            if (biomeKey.equals(ModBiomes.HOLLOW_BIOME) && agentAttributeData.getEtherCorruption() < 100) {
                // 判断以太侵蚀tick是否等待上限，达到了加1以太侵蚀
                if (etherCorruptionTickCount == etherCorruptionRate * etherRes) {
                    // 重置以太侵蚀的计数器
                    agentAttributeData.setEtherCorruptionTickCount(0L);
                    // 让以太侵蚀加1
                    agentAttributeData.setEtherCorruption(agentAttributeData.getEtherCorruption() + 1);
                    // 通知客户端以太侵蚀变化了
                    ModMessages.sendToPlayer(new AgentAttributeSyncPacket(agentAttributeData), (ServerPlayer) player);
                }
                // 侵蚀计数加1
                agentAttributeData.setEtherCorruptionTickCount(agentAttributeData.getEtherCorruptionTickCount() + 1);
            }
            else if (!biomeKey.equals(ModBiomes.HOLLOW_BIOME) && agentAttributeData.getEtherCorruption() > 0) {
                // 判断当前实体是否可以减少1点以太侵蚀
                if (agentAttributeData.getRemoveEtherCorruptionTickCount() % 100 == 0) {
                    // 重置移除以太侵蚀的计数器
                    agentAttributeData.setRemoveEtherCorruptionTickCount(0L);
                    // 让以太侵蚀减1
                    agentAttributeData.setEtherCorruption(agentAttributeData.getEtherCorruption() - 1);
                    // 通知客户端以太侵蚀变化了
                    ModMessages.sendToPlayer(new AgentAttributeSyncPacket(agentAttributeData), (ServerPlayer) player);
                }
                // 移除以太侵蚀的计数加1
                agentAttributeData.setRemoveEtherCorruptionTickCount(agentAttributeData.getRemoveEtherCorruptionTickCount() + 1);
            }
        }
        // 更新搜索距离玩家最近的tick
        if (agentAttributeData != null) {
            agentAttributeData.setHollowExplorationTickCount(agentAttributeData.getHollowExplorationTickCount() + 1);
        }
    }
}
