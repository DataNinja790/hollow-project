package com.example.examplemod.common.event.handler;

import com.example.examplemod.ExampleMod;
import com.example.examplemod.common.data.dto.HollowAttributeDTO;
import com.example.examplemod.common.data.savedata.HollowAttributeSaveData;
import com.example.examplemod.common.data.syncpacket.HollowAttributeSyncPacket;
import com.example.examplemod.common.registration.ModBiomes;
import com.example.examplemod.common.registration.ModMessages;
import com.example.examplemod.common.utils.BiomeUtils;
import com.example.examplemod.common.utils.MathUtils;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.List;

@Mod.EventBusSubscriber(modid = ExampleMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public class PlayerTickEvent {
    private static Long tickCount = 0L;
    // 24000 48000
    private static int nextGenerationTime = MathUtils.getRandomIntInRange(RandomSource.create(), 24000, 48000);

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        // 如果是客户端或不是主世界就直接返回
        if (event.phase != TickEvent.Phase.END || event.player.level().isClientSide()) return;
        Player player = event.player;
        ServerLevel overworld = player.getServer().overworld();
        // 每一秒更新玩家离玩家最近的空洞数据
        if (tickCount % 20 == 0) {
            // 离玩家最近的空洞数据
            HollowAttributeDTO nearestHollow = null;
            double minDistance = Double.MAX_VALUE;
            // 获取存储的空洞数据列表
            HollowAttributeSaveData hollowAttributeSaveData = HollowAttributeSaveData.get(overworld);
            List<HollowAttributeDTO> hollowAttributeDTOList = hollowAttributeSaveData.getHollowAttributeDTOList();
            // 循环找离玩家最近并且已经加载了的空洞中心
            for (HollowAttributeDTO hollowAttributeDTO : hollowAttributeDTOList) {
                // 获取当前空洞和玩家的距离
                double distance = BiomeUtils.getHorizontalDistanceSqr(player.blockPosition(), hollowAttributeDTO.getCenterPos());
                // 判断是否已经加载以及是否是最近的
                if (distance < minDistance) {
                    // 更新最近的空洞数据
                    nearestHollow = hollowAttributeDTO;
                    // 更新最下距离
                    minDistance = distance;
                }
            }
            // 有离当前玩家已加载的空洞
            if (nearestHollow != null) {
                // 获取当前空洞中心的高度
                int y = overworld.getChunkSource().getGenerator().getBaseHeight(
                        nearestHollow.getCenterPos().getX(),
                        nearestHollow.getCenterPos().getZ(),
                        Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                        overworld,
                        overworld.getChunkSource().randomState()
                );
                // 生成新的空洞中心（带有y轴坐标的）
                BlockPos newCenterPos = new BlockPos(
                        nearestHollow.getCenterPos().getX(),
                        y,
                        nearestHollow.getCenterPos().getZ()
                );
                System.out.println("y：" + y);
                // 设置新的空洞中心
                nearestHollow.setCenterPos(newCenterPos);
                System.out.println("nearestHollow：" + nearestHollow);
                // 修改当前空洞范围内的群系
                BiomeUtils.forceSetBiomeInCylinder(
                        overworld,
                        nearestHollow.getCenterPos(),
                        nearestHollow.getRadius(),
                        ModBiomes.HOLLOW_BIOME
                );
                // 通知前端画空洞特效
                ModMessages.sendToPlayer(new HollowAttributeSyncPacket(nearestHollow), (ServerPlayer) player);
            }
        }
        // 生成新的空洞
        if (tickCount % nextGenerationTime == -1) {
            HollowAttributeSaveData hollowAttributeSaveData = HollowAttributeSaveData.get(overworld);
            HollowAttributeDTO hollowAttributeDTO = new HollowAttributeDTO();
            // 生成随机坐标
            BlockPos centerPos = BiomeUtils.generateRandomSurfacePosition(overworld.getRandom(), 20000);
            // 设置空洞中心坐标
            hollowAttributeDTO.setCenterPos(centerPos);
            // 设置空洞半径
            hollowAttributeDTO.setRadius(MathUtils.getRandomIntInRange(RandomSource.create(), 100, 300));
            // 设置空洞名称
            hollowAttributeDTO.setHollowName("未知空洞");
            // 将新空洞添加到空洞列表中
            hollowAttributeSaveData.getHollowAttributeDTOList().add(hollowAttributeDTO);
            // 就当前磁盘数据状态设置为脏数据，后续会自动就内存数据保存到磁盘
            hollowAttributeSaveData.setDirty();
            System.out.println("生成新的空洞：" + hollowAttributeDTO);
        }
        if (tickCount % 1200 == 0) {
            HollowAttributeSaveData hollowAttributeSaveData = HollowAttributeSaveData.get(overworld);
            for (HollowAttributeDTO hollowAttributeDTO : hollowAttributeSaveData.getHollowAttributeDTOList()) {
                System.out.println("到" +
                        hollowAttributeDTO +
                        "的距离是：" +
                        BiomeUtils.getHorizontalDistanceSqr(player.blockPosition(), hollowAttributeDTO.getCenterPos())
                );
            }
        }
        tickCount++;
    }
}
