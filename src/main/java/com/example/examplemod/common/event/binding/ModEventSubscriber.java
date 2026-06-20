package com.example.examplemod.common.event.binding;

import com.example.examplemod.ExampleMod;
import com.example.examplemod.common.registration.ModEntities;
import com.example.examplemod.entity.monster.ethereal.blastspider.BlastSpiderEntity;
import com.example.examplemod.entity.monster.ethereal.dullahan.DullahanEntity;
import com.example.examplemod.entity.monster.ethereal.tyrfing.TyrfingEntity;
import com.example.examplemod.entity.monster.humanoid.hollow_thug_assault.HollowThugAssaultEntity;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * id和属性绑定（如果是需要前后端数据一致的在这里绑定）
 */
@Mod.EventBusSubscriber(modid = ExampleMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD)
public class ModEventSubscriber {
    /**
     * 把属性绑定到实体上
     * @param event 接受的消息
     */
    @SubscribeEvent
    public static void entityAttributeEvent(EntityAttributeCreationEvent event) {
        event.put(ModEntities.TYRFING.get(), TyrfingEntity.createAttributes().build());
        event.put(ModEntities.DULLAHAN.get(), DullahanEntity.createAttributes().build());
        event.put(ModEntities.HOLLOW_THUG_ASSAULT.get(), HollowThugAssaultEntity.createAttributes().build());
        event.put(ModEntities.BLAST_SPIDER.get(), BlastSpiderEntity.createAttributes().build());
    }
}
