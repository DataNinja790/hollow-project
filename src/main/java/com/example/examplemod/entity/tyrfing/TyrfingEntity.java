package com.example.examplemod.entity.tyrfing;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.RangedAttribute;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.core.animatable.GeoAnimatable;
import software.bernie.geckolib.core.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.core.animation.AnimatableManager;
import software.bernie.geckolib.util.GeckoLibUtil;

/**
 * 提尔锋怪物实体类
 */
public class TyrfingEntity extends Monster implements GeoEntity {
    // 初始化动画缓存
    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);

    /**
     * 构造方法，直接调用父类构造方法
     * @param type 实体类型
     * @param level 世界，有当前世界的所有信息
     */
    public TyrfingEntity(EntityType<TyrfingEntity> type, Level level) {
        super(type, level);
    }

    /**
     * 必须有这个静态方法创建属性
     * @return 实体属性
     */
    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 20.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.25D)
                .add(Attributes.ATTACK_DAMAGE, 5.0D)
                .add(Attributes.FOLLOW_RANGE, 32.0D);
    }

    /**
     * 怪物的行动逻辑
     */
    @Override
    protected void registerGoals() {
        super.registerGoals();
        // 【核心攻击逻辑】让生物寻找并攻击距离最近的玩家
        // 参数说明：(目标实体类, 是否无视视野, 是否随机选择)
        this.targetSelector.addGoal(1, new NearestAttackableTargetGoal<>(this, Player.class, true));
        // 【近战攻击】当靠近目标时，执行近战攻击（挥动手臂并造成伤害）
        // 参数说明：(攻击速度, 冷却时间)
        this.goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.0D, false));
        // 【随机走动】不攻击时，让它像普通生物一样到处逛逛
        this.goalSelector.addGoal(3, new WaterAvoidingRandomStrollGoal(this, 1.0D));
        // 【看向玩家】让它时不时转头看向附近的玩家（增加互动感）
        this.goalSelector.addGoal(4, new LookAtPlayerGoal(this, Player.class, 8.0F));
        // 【被攻击后反击】如果它被其他生物打了，会转头去攻击那个生物
        this.targetSelector.addGoal(2, new HurtByTargetGoal(this));
    }

    /**
     * 动画控制器
     * @param controllers 构造器
     */
    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
    }

    /**
     * 动画缓存返回
     * @return 动画缓存
     */
    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return cache;
    }
}
