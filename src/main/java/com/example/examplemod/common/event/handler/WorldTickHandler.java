package com.example.examplemod.common.event.handler;

import com.example.examplemod.ExampleMod;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.LogicalSide;
import net.minecraftforge.fml.common.Mod;
import static com.example.examplemod.common.data.capability.AgentAttributeCapability.AGENT_ATTRIBUTE_CAPABILITY;

@Mod.EventBusSubscriber(modid = ExampleMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public class WorldTickHandler {
    /**
     * 每一刻都触发的事件
     * @param event 世界实例
     */
    @SubscribeEvent
    public static void onWorldTick(TickEvent.LevelTickEvent event) {
        // 判断是不是服务器端，如果不是服务器端直接返回，只在服务器端运行
        if (!(event.side == LogicalSide.SERVER && event.phase == TickEvent.Phase.END)) return;
        Level level = event.level;
        // 判断是不是主世界
        if (level.dimension() != Level.OVERWORLD) return;
    }
}
