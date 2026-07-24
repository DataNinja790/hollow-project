package com.example.examplemod.common.event.handler;

import com.example.examplemod.ExampleMod;
import com.example.examplemod.common.data.capability.AgentAttributeCapability;
import com.example.examplemod.item.EtherWardArmor;
import com.example.examplemod.item.EtherWardArmorItem;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingEquipmentChangeEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = ExampleMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public class ArmorEventHandler {
    @SubscribeEvent
    public static void onArmorTick(LivingEquipmentChangeEvent event) {
        if (!(event.getEntity() instanceof Player player && !player.level().isClientSide())) return;
        if (event.getSlot().getType() != EquipmentSlot.Type.ARMOR) return;
        player.getCapability(AgentAttributeCapability.AGENT_ATTRIBUTE_CAPABILITY).ifPresent(data -> {
            // 记录穿了多少件抗以太侵蚀铠甲
            int armorCount = 0;
            float armorEtherResSum = 0f;
            // 循环检查玩家当前身上的 4 个护甲槽
            for (EquipmentSlot slot : EquipmentSlot.values()) {
                if (slot.getType() == EquipmentSlot.Type.ARMOR) {
                    ItemStack stack = player.getItemBySlot(slot);
                    // 检查是不是你这个自定义的铠甲类
                    if (stack.getItem() instanceof ArmorItem armorItem && armorItem instanceof EtherWardArmorItem) {
                        armorCount++;
                        ArmorMaterial material = armorItem.getMaterial();
                        if (material instanceof EtherWardArmor customMaterial) {
                            // 动态获取该部件（头/胸/腿/脚）对应的抗性数值并累加
                            armorEtherResSum += customMaterial.getArmorEtherResType(armorItem.getType());
                        }
                    }
                }
            }
            if (armorCount == 4) {
                data.setArmorEtherRes(-1f);
            }
            else if (armorCount != 0) {
                data.setArmorEtherRes(armorEtherResSum);
            }
            else {
                data.setArmorEtherRes(0f);
            }
        });
    }
}
