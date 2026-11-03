package com.zhousproudphoenix.hollow.common.event.mod;

import com.zhousproudphoenix.hollow.Hollow;
import com.zhousproudphoenix.hollow.common.entity.misc.middleman.MiddlemanEntity;
import com.zhousproudphoenix.hollow.common.entity.monster.humanoid.wantedenforcer.WantedEnforcerEntity;
import com.zhousproudphoenix.hollow.common.registration.EntitiesRegistration;
import com.zhousproudphoenix.hollow.common.entity.monster.ethereal.blastspider.BlastSpiderEntity;
import com.zhousproudphoenix.hollow.common.entity.monster.ethereal.dullahan.DullahanEntity;
import com.zhousproudphoenix.hollow.common.entity.monster.ethereal.tyrfing.TyrfingEntity;
import com.zhousproudphoenix.hollow.common.entity.monster.humanoid.hollowthugassault.HollowThugAssaultEntity;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * id和属性绑定（如果是需要前后端数据一致的在这里绑定）
 */
@Mod.EventBusSubscriber(modid = Hollow.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD)
public class ModEventSubscriberHandler {
    /**
     * 把属性绑定到实体上
     * @param event 接受的消息
     */
    @SubscribeEvent
    public static void entityAttributeEvent(EntityAttributeCreationEvent event) {
        event.put(EntitiesRegistration.TYRFING.get(), TyrfingEntity.createAttributes().build());
        event.put(EntitiesRegistration.DULLAHAN.get(), DullahanEntity.createAttributes().build());
        event.put(EntitiesRegistration.HOLLOW_THUG_ASSAULT.get(), HollowThugAssaultEntity.createAttributes().build());
        event.put(EntitiesRegistration.BLAST_SPIDER.get(), BlastSpiderEntity.createAttributes().build());
        event.put(EntitiesRegistration.WANTED_ENFORCER.get(), WantedEnforcerEntity.createAttributes().build());
        event.put(EntitiesRegistration.MIDDLEMAN.get(), MiddlemanEntity.createAttributes().build());
    }
}
