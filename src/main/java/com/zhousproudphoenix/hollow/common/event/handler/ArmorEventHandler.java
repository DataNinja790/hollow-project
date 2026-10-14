package com.zhousproudphoenix.hollow.common.event.handler;

import com.zhousproudphoenix.hollow.Hollow;
import com.zhousproudphoenix.hollow.common.capability.AgentAttributeCapability;
import com.zhousproudphoenix.hollow.common.item.armoritem.ArmorSetEffect;
import com.zhousproudphoenix.hollow.common.item.armoritem.etherward.EtherWardArmor;
import com.zhousproudphoenix.hollow.common.item.armoritem.etherward.EtherWardArmorItem;
import com.zhousproudphoenix.hollow.common.manager.PlayerManager;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.entity.living.LivingEquipmentChangeEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = Hollow.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public class ArmorEventHandler {
    @SubscribeEvent
    public static void onEquipmentChange(LivingEquipmentChangeEvent event) {
        if (!(event.getEntity() instanceof Player player) || !PlayerManager.isValidServerPlayerInOverworld(player)) {
            return;
        }
        // 排除主手的触发
        if (event.getSlot().getType() != EquipmentSlot.Type.ARMOR) {
            return;
        }
        // 获取旧的被替换的盔甲
        ItemStack fromStack = event.getFrom();
        // 获取新替换的盔甲
        ItemStack toStack = event.getTo();
        String fromStackName = null;
        String toStackName = null;
        // 判断旧的被替换的盔甲是不是我这个模组的特殊盔甲，如果是移除效果
        if (!fromStack.isEmpty() && fromStack.getItem() instanceof ArmorSetEffect armor) {
            armor.onUnequip(player);
            if (fromStack.getItem() instanceof ArmorItem armorItem) {
                fromStackName = armorItem.getMaterial().getName();
            }
        }
        // 判断新替换的盔甲的盔甲是不是我这个模组的特殊盔甲，如果是新增效果
        if (!toStack.isEmpty() && toStack.getItem() instanceof ArmorSetEffect armor) {
            armor.onEquip(player);
            if (toStack.getItem() instanceof ArmorItem armorItem) {
                toStackName = armorItem.getMaterial().getName();
            }
        }
        // 遍历四个槽位，根据材质名称，记录和旧盔甲一套的有几个，和新盔甲一套的有几个
        // 如果旧盔甲套有四个并且是我这个模组的特殊盔甲，就取消四件套特殊效果
        // 如果新盔甲套有四个并且是我这个模组的特殊盔甲，就新增四件套效果
        int fromCount = 0;
        int toCount = 0;
        for (ItemStack stack : player.getArmorSlots()) {
            if (stack.isEmpty()) {
                continue;
            }
            if (stack.getItem() instanceof ArmorItem armorItem) {
                String name = armorItem.getMaterial().getName();
                if (fromStackName != null && fromStackName.equals(name)) {
                    fromCount++;
                }
                if (toStackName != null && toStackName.equals(name)) {
                    toCount++;
                }
            }
        }
        if (fromCount == 3) {
            if (!fromStack.isEmpty() && fromStack.getItem() instanceof ArmorSetEffect armor) {
                armor.onFullSetBroken(player);
            }
        }
        if (toCount == 4) {
            if (!toStack.isEmpty() && toStack.getItem() instanceof ArmorSetEffect armor) {
                armor.onFullSetEquipped(player);
            }
        }
    }
}
