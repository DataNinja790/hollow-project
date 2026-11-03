package com.zhousproudphoenix.hollow.common.entity.monster.base;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;
import software.bernie.geckolib.animatable.GeoEntity;

import static com.zhousproudphoenix.hollow.common.entity.monster.ethereal.dullahan.DullahanConfig.*;
import static com.zhousproudphoenix.hollow.common.entity.monster.ethereal.dullahan.DullahanConfig.CHARGING_THRUST_ATTACK_DAMAGE;
import static com.zhousproudphoenix.hollow.common.entity.monster.ethereal.dullahan.DullahanConfig.SHIELD_BASH_ATTACK_DAMAGE;
import static com.zhousproudphoenix.hollow.common.entity.monster.ethereal.dullahan.DullahanConfig.SHIELD_SWEEP_ATTACK_DAMAGE;
import static com.zhousproudphoenix.hollow.common.entity.monster.ethereal.dullahan.DullahanConfig.SHIELD_SWEEP_ATTACK_STATUS;

public abstract class BaseMonsterEntity extends Monster implements GeoEntity {
    protected BaseMonsterEntity(EntityType<? extends Monster> pEntityType, Level pLevel) {
        super(pEntityType, pLevel);
    }

    /**
     * 根据当前攻击状态返回对应的伤害值
     * @return 对应攻击的伤害值
     */
    public float getAttackDamage() {
        return (float) getAttributeValue(Attributes.ATTACK_DAMAGE);
    }

    /**
     * 对当前攻击目标造成
     * @param hurt      伤害
     * @param repel     击退多少（单位：格）
     * @param scope     出害范围（单位：格）
     */
    public void hitTarget(float hurt, double repel, double scope) {
        // 获取当前锁定的目标
        LivingEntity target = getTarget();
        // 检查目标是否在范围内且目标存活
        if (target != null && distanceToSqr(target) <= scope) {
            // 执行伤害判定
            target.hurt(damageSources().mobAttack(this), hurt);
            // 击退效果
            target.knockback(repel, this.getX() - target.getX(), this.getZ() - target.getZ());
        }
    }

    /**
     * 对当前攻击目标造成（伤害是默认值）
     * @param repel   击退多少（单位：格）
     * @param scope   出害范围（单位：格）
     */
    public void hitTarget(double repel, double scope) {
        hitTarget(getAttackDamage(), repel, scope);
    }
}
