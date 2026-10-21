package com.zhousproudphoenix.hollow.common.entity.monster.ethereal.blastspider;

import com.zhousproudphoenix.hollow.common.entity.monster.ethereal.BaseEtherealEntity;
import com.zhousproudphoenix.hollow.common.entity.monster.ethereal.blastspider.goal.BlastSpiderBoomGoal;
import com.zhousproudphoenix.hollow.common.entity.monster.ethereal.blastspider.goal.BlastSpiderChaseGoal;
import com.zhousproudphoenix.hollow.common.entity.monster.ethereal.blastspider.goal.BlastSpiderNowBoomGoal;
import lombok.Data;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.core.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.core.animation.AnimatableManager;
import software.bernie.geckolib.core.animation.AnimationController;
import software.bernie.geckolib.core.animation.AnimationState;
import software.bernie.geckolib.core.animation.RawAnimation;
import software.bernie.geckolib.core.object.PlayState;
import software.bernie.geckolib.util.GeckoLibUtil;
import static com.zhousproudphoenix.hollow.common.entity.monster.ethereal.dullahan.DullahanConfig.*;

public class BlastSpiderEntity extends BaseEtherealEntity implements GeoEntity {
    // 初始化动画缓存
    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);

    // 客户端实体状态
    public static final EntityDataAccessor<Byte> CLIENT_STATUS =
            SynchedEntityData.defineId(BlastSpiderEntity.class, EntityDataSerializers.BYTE);

    // 服务器端实体状态
    private byte serverStatus;

    // 下一次使用的攻击方式
    private Byte nextAttackStyle;

    // 动画缓存常量
    private static final RawAnimation NOW_BOOM_ATTACK_ANIM = RawAnimation.begin().thenLoop(BlastSpiderConfig.NOW_BOOM_ATTACK_ANIMATION);
    private static final RawAnimation BOOM_ATTACK_ANIM = RawAnimation.begin().thenLoop(BlastSpiderConfig.BOOM_ATTACK_ANIMATION);
    private static final RawAnimation WANDER_ANIM  = RawAnimation.begin().thenLoop(BlastSpiderConfig.WANDER_ANIMATION);
    private static final RawAnimation STANDBY_ANIM = RawAnimation.begin().thenLoop(BlastSpiderConfig.STANDBY_ANIMATION);

    /**
     * 有参构造
     * @param pEntityType   参数
     * @param pLevel        参数
     */
    public BlastSpiderEntity(EntityType<? extends Monster> pEntityType, Level pLevel) {
        super(pEntityType, pLevel);
        // 默认是待机状态
        serverStatus = STANDBY_STATUS;
        // 下次攻击先设置为null
        nextAttackStyle = null;
    }

    /**
     * 初始化用来服务器和客户端互通的数据
     */
    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        // 默认是待机状态
        entityData.define(CLIENT_STATUS, STANDBY_STATUS);
    }

    /**
     * 实体的ai逻辑
     */
    @Override
    protected void registerGoals() {
        super.registerGoals();
        // 浮在水面上
        goalSelector.addGoal(0, new FloatGoal(this));

        // 锁定玩家为攻击目标
        targetSelector.addGoal(1, new NearestAttackableTargetGoal<>(this, Player.class, true));

        // 锁定其它的生物.
        targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(
                this, LivingEntity.class,
                BlastSpiderConfig.TARGET_SCAN_INTERVAL,
                true,
                true,
                (entity) -> entity instanceof Mob && !(entity instanceof BaseEtherealEntity))
        );

        // 瞬爆攻击
        goalSelector.addGoal(3, new BlastSpiderBoomGoal(this, BlastSpiderConfig.BOOM_ATTACK_RADIUS));

        // 瞬爆攻击
        goalSelector.addGoal(3, new BlastSpiderNowBoomGoal(this, BlastSpiderConfig.NOW_BOOM_ATTACK_RADIUS));

        // 追击
        goalSelector.addGoal(4, new BlastSpiderChaseGoal(this, BlastSpiderConfig.ATTACK_CHASE_MULTIPLIER));

        // 如果被攻击，将攻击者设定我攻击目标
        targetSelector.addGoal(5, new HurtByTargetGoal(this));

        // 随机走动，不攻击时，让它像普通生物一样到处逛逛
        goalSelector.addGoal(6, new WaterAvoidingRandomStrollGoal(this, BlastSpiderConfig.STROLL_SPEED_MODIFIER));

        // 看向玩家，让它时不时转头看向附近的玩家（增加互动感）
        goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, BlastSpiderConfig.LOOK_DISTANCE));
    }

    /**
     * 每一刻执行的方法
     */
    @Override
    public void tick() {
        if (this.level().isClientSide) {
            clientTick();
        }
        else {
            serverTick();
        }
    }

    /**
     * 客户端的tick方法
     */
    private void clientTick() {
        super.tick();
    }

    /**
     * 服务器端的tick方法
     */
    private void serverTick() {
        super.tick();
        if (serverStatus != entityData.get(CLIENT_STATUS)) {
            entityData.set(CLIENT_STATUS, serverStatus);
        }
    }

    /**
     * 动画控制器的注册
     * @param controllerRegistrar   参数
     */
    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllerRegistrar) {
        // 动画控制器
        controllerRegistrar.add(new AnimationController<>(
                this,
                BlastSpiderConfig.ANIMATION_CONTROLLER_NAME,
                5,
                this::predicate));
    }

    /**
     * 动画控制器
     * @param event 当前实体的信息
     * @return      是否继续动画
     */
    private PlayState predicate(AnimationState<BlastSpiderEntity> event) {
        byte start = entityData.get(CLIENT_STATUS);
        AnimationController<?> controller = event.getController();
        if (start == BlastSpiderConfig.NOW_BOOM_STATUS) {
            controller.setAnimation(NOW_BOOM_ATTACK_ANIM);
        }
        else if (start == BlastSpiderConfig.BOOM_STATUS) {
            controller.setAnimation(BOOM_ATTACK_ANIM);
        }
        else if (event.isMoving()) {
            controller.setAnimation(WANDER_ANIM);
        }
        else {
            controller.setAnimation(STANDBY_ANIM);
        }
        return PlayState.CONTINUE;
    }

    /**
     * 返回当前播放的动画缓存
     * @return  动画缓存
     */
    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return cache;
    }

    /**
     * 必须有这个静态方法创建属性
     * @return 实体属性
     */
    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes()
                // 设置初始血量上线
                .add(Attributes.MAX_HEALTH, BlastSpiderConfig.MAX_HEALTH)
                // 设置初始移动速度
                .add(Attributes.MOVEMENT_SPEED, BlastSpiderConfig.MOVEMENT_SPEED)
                // 设置初始伤害
                .add(Attributes.ATTACK_DAMAGE, BlastSpiderConfig.ATTACK_DAMAGE)
                // 设置初始追踪范围
                .add(Attributes.FOLLOW_RANGE, BlastSpiderConfig.FOLLOW_RANGE)
                // 设置击退抗性
                .add(Attributes.KNOCKBACK_RESISTANCE, BlastSpiderConfig.KNOCKBACK_RESISTANCE);
    }

    public byte getServerStatus() {
        return serverStatus;
    }

    public void setServerStatus(byte serverStatus) {
        this.serverStatus = serverStatus;
    }

    public Byte getNextAttackStyle() {
        return nextAttackStyle;
    }

    public void setNextAttackStyle(Byte nextAttackStyle) {
        this.nextAttackStyle = nextAttackStyle;
    }
}
