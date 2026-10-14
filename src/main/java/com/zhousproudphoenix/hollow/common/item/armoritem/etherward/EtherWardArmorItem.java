package com.zhousproudphoenix.hollow.common.item.armoritem.etherward;

import com.zhousproudphoenix.hollow.common.data.AgentAttributeData;
import com.zhousproudphoenix.hollow.common.item.armoritem.ArmorSetEffect;
import com.zhousproudphoenix.hollow.common.manager.PlayerManager;
import com.zhousproudphoenix.hollow.common.registration.EffectsRegistration;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ArmorItem;

public class EtherWardArmorItem extends ArmorItem implements ArmorSetEffect {
    // 以太守护 Buff 持续时间（-1 代表无限持续）
    public static final int ETHER_WARD_DURATION = -1;
    // 以太守护 Buff 等级
    public static final int ETHER_WARD_AMPLIFIER = 0;
    // 是否为环境效果（信标等提供的效果，通常为 false）
    public static final boolean ETHER_WARD_IS_AMBIENT = false;
    // 是否显示药水粒子（玩家身上是否冒烟）
    public static final boolean ETHER_WARD_IS_VISIBLE = true;
    // 是否在右上角显示 buff 图标
    public static final boolean ETHER_WARD_SHOW_ICON = true;

    public EtherWardArmorItem(ArmorItem.Type type, Properties properties) {
        super(EtherWardArmor.ETHER_WARD, type, properties);
    }

    @Override
    public void onEquip(Player player) {
        AgentAttributeData data = PlayerManager.getAgentAttributeData(player);
        if (data == null) {
            return;
        }
        float cachedArmorEtherRes = data.getCachedArmorEtherRes();
        data.setCachedArmorEtherRes(cachedArmorEtherRes + EtherWardArmor.ETHER_WARD.getArmorEtherResType(getType()));
    }

    @Override
    public void onUnequip(Player player) {
        if (!PlayerManager.isValidServerPlayerInOverworld(player)) {
            return;
        }
        AgentAttributeData data = PlayerManager.getAgentAttributeData(player);
        if (data == null) {
            return;
        }
        float cachedArmorEtherRes = data.getCachedArmorEtherRes();
        data.setCachedArmorEtherRes(cachedArmorEtherRes - EtherWardArmor.ETHER_WARD.getArmorEtherResType(getType()));
    }

    @Override
    public void onFullSetEquipped(Player player) {
        if (!PlayerManager.isValidServerPlayerInOverworld(player)) {
            return;
        }
        player.addEffect(new MobEffectInstance(
                EffectsRegistration.ETHER_WARD.get(),
                ETHER_WARD_DURATION,
                ETHER_WARD_AMPLIFIER,
                ETHER_WARD_IS_AMBIENT,
                ETHER_WARD_IS_VISIBLE,
                ETHER_WARD_SHOW_ICON
        ));
    }

    @Override
    public void onFullSetBroken(Player player) {
        if (!PlayerManager.isValidServerPlayerInOverworld(player)) {
            return;
        }
        player.removeEffect(EffectsRegistration.ETHER_WARD.get());
    }
}
