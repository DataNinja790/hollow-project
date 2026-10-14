package com.zhousproudphoenix.hollow.common.item.armoritem.etherward;

import com.zhousproudphoenix.hollow.Hollow;
import com.zhousproudphoenix.hollow.common.registration.ItemsRegistration;
import io.netty.util.internal.shaded.org.jctools.queues.MessagePassingQueue;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.crafting.Ingredient;
import org.jetbrains.annotations.NotNull;

public enum EtherWardArmor implements ArmorMaterial {
    // 材质名称（全小写），总耐久系数，各部位防御力[靴子, 腿甲, 胸甲, 头盔]，附魔能力，装备音效，韧性，击退抗性，修复材料
    ETHER_WARD(
            "ether_ward",
            33, new int[] { 3, 6, 8, 3 },
            15,
            SoundEvents.ARMOR_EQUIP_DIAMOND,
            2.0F,
            0.0F,
            () -> Ingredient.of(ItemsRegistration.MILD_ETHER_CRYSTAL.get()),
            new float[] { 0.3f, 0.6f, 0.4f, 0.2f }
    );

    private static final int[] BASE_DURABILITY = new int[] { 13, 15, 16, 11 };

    private final String name;
    private final int durabilityMultiplier;
    private final int[] protectionAmounts;
    private final int enchantmentValue;
    private final SoundEvent equipSound;
    private final float toughness;
    private final float knockbackResistance;
    private final MessagePassingQueue.Supplier<Ingredient> repairIngredient;
    private final float[] armorEtherRes;

    EtherWardArmor(String name,
                   int durabilityMultiplier,
                   int[] protectionAmounts,
                   int enchantmentValue,
                   SoundEvent equipSound,
                   float toughness,
                   float knockbackResistance,
                   MessagePassingQueue.Supplier<Ingredient> repairIngredient,
                   float[] armorEtherRes) {
        this.name = name;
        this.durabilityMultiplier = durabilityMultiplier;
        this.protectionAmounts = protectionAmounts;
        this.enchantmentValue = enchantmentValue;
        this.equipSound = equipSound;
        this.toughness = toughness;
        this.knockbackResistance = knockbackResistance;
        this.repairIngredient = repairIngredient;
        this.armorEtherRes = armorEtherRes;
    }

    @Override
    public int getDurabilityForType(ArmorItem.Type type) {
        return BASE_DURABILITY[type.ordinal()] * this.durabilityMultiplier;
    }

    @Override
    public int getDefenseForType(ArmorItem.Type type) {
        return this.protectionAmounts[type.ordinal()];
    }

    @Override
    public int getEnchantmentValue() { return this.enchantmentValue; }

    @Override
    public @NotNull SoundEvent getEquipSound() { return this.equipSound; }

    @Override
    public @NotNull Ingredient getRepairIngredient() { return this.repairIngredient.get(); }

    @Override
    public @NotNull String getName() { return Hollow.MOD_ID + ":" + this.name; } // 务必加上你的模组ID前缀

    @Override
    public float getToughness() { return this.toughness; }

    @Override
    public float getKnockbackResistance() { return this.knockbackResistance; }

    public float getArmorEtherResType(ArmorItem.Type type) {
        return switch (type) {
            case HELMET -> this.armorEtherRes[0];     // 头盔
            case CHESTPLATE -> this.armorEtherRes[1]; // 胸甲
            case LEGGINGS -> this.armorEtherRes[2];   // 护腿
            case BOOTS -> this.armorEtherRes[3];      // 靴子
        };
    }
}
