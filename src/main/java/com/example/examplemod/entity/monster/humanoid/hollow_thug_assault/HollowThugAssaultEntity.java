package com.example.examplemod.entity.monster.humanoid.hollow_thug_assault;

import com.example.examplemod.entity.monster.ethereal.BaseEtherealEntity;
import com.example.examplemod.entity.monster.humanoid.hollow_thug_assault.goal.ThugAssaultBasicAttackGoal;
import com.example.examplemod.entity.monster.humanoid.hollow_thug_assault.goal.ThugAssaultChaseGoal;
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

import static com.example.examplemod.entity.monster.humanoid.hollow_thug_assault.HollowThugAssaultConfig.STANDBY_STATUS;

public class HollowThugAssaultEntity extends Monster implements GeoEntity {
    // 初始化动画缓存
    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);

    // 客户端实体状态
    public static final EntityDataAccessor<Byte> CLIENT_STATUS =
            SynchedEntityData.defineId(HollowThugAssaultEntity.class, EntityDataSerializers.BYTE);

    // 服务端实体状态
    private byte serverStatus;

    // 动画缓存常量
    private static final RawAnimation BASIC_ATTACK_ANIM = RawAnimation.begin().thenLoop(HollowThugAssaultConfig.BASIC_ATTACK_ANIMATION);
    private static final RawAnimation CHASE_ANIM = RawAnimation.begin().thenLoop(HollowThugAssaultConfig.CHASE_ANIMATION);
    private static final RawAnimation WALK_ANIM = RawAnimation.begin().thenLoop(HollowThugAssaultConfig.WALK_ANIMATION);
    private static final RawAnimation STANDBY_ANIM = RawAnimation.begin().thenLoop(HollowThugAssaultConfig.STANDBY_ANIMATION);

    /**
     * 有参构造
     * @param pEntityType 参数
     * @param pLevel      参数
     */
    public HollowThugAssaultEntity(EntityType<? extends Monster> pEntityType, Level pLevel) {
        super(pEntityType, pLevel);
        serverStatus = STANDBY_STATUS;
    }

    /**
     * 初始化用来服务器和客户端互通的数据
     */
    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        entityData.define(CLIENT_STATUS, STANDBY_STATUS);
    }

    /**
     * 怪物的行动逻辑
     */
    @Override
    protected void registerGoals() {
        super.registerGoals();
        // 浮在水面上
        goalSelector.addGoal(0, new FloatGoal(this));

        // 锁定玩家为攻击目标
        targetSelector.addGoal(1, new NearestAttackableTargetGoal<>(this, Player.class, true));

        // 锁定其它的生物
        targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(
                this, LivingEntity.class,
                HollowThugAssaultConfig.TARGET_SCAN_INTERVAL,
                true,
                true,
                (entity) -> entity instanceof Mob
                        && !(entity instanceof HollowThugAssaultEntity))
        );

        // 普通攻击
        goalSelector.addGoal(3, new ThugAssaultBasicAttackGoal(this, HollowThugAssaultConfig.ATTACK_RADIUS));

        // 追击
        goalSelector.addGoal(4, new ThugAssaultChaseGoal(this, HollowThugAssaultConfig.ATTACK_CHASE_MULTIPLIER));

        // 如果被攻击，将攻击者设定我攻击目标
        targetSelector.addGoal(5, new HurtByTargetGoal(this));

        // 随机走动，不攻击时，让它像普通生物一样到处逛逛
        goalSelector.addGoal(6, new WaterAvoidingRandomStrollGoal(this, HollowThugAssaultConfig.STROLL_SPEED_MODIFIER));

        // 看向玩家，让它时不时转头看向附近的玩家（增加互动感）
        goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, HollowThugAssaultConfig.LOOK_DISTANCE));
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
    public void clientTick() {
        super.tick();
    }

    /**
     * 服务器端的tick方法
     */
    public void serverTick() {
        super.tick();
        if (serverStatus != entityData.get(CLIENT_STATUS)) {
            entityData.set(CLIENT_STATUS, serverStatus);
        }
    }

    /**
     * 动画控制器的注册
     * @param controllerRegistrar 注册器
     */
    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllerRegistrar) {
        // 基础控制器
        controllerRegistrar.add(new AnimationController<>(
                this,
                HollowThugAssaultConfig.ANIMATION_CONTROLLER_NAME,
                5,
                this::predicate));
    }

    /**
     * 基础移动状态判断 (走、跑、停)
     * @param event 当前实体的信息
     * @return      是否继续动画
     */
    private PlayState predicate(AnimationState<HollowThugAssaultEntity> event) {
        byte start = entityData.get(CLIENT_STATUS);
        AnimationController<?> controller = event.getController();
        if (start == HollowThugAssaultConfig.BASIC_ATTACK_STATUS) {
            controller.setAnimation(BASIC_ATTACK_ANIM);
        } else if (start == HollowThugAssaultConfig.CHASE_STATUS) {
            controller.setAnimation(CHASE_ANIM);
        } else if (event.isMoving()) {
            controller.setAnimation(WALK_ANIM);
        } else {
            controller.setAnimation(STANDBY_ANIM);
        }
        return PlayState.CONTINUE;
    }

    /**
     * 当前动画的缓存返回
     * @return 动画缓存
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
                .add(Attributes.MAX_HEALTH, HollowThugAssaultConfig.MAX_HEALTH)
                // 设置初始移动速度
                .add(Attributes.MOVEMENT_SPEED, HollowThugAssaultConfig.MOVEMENT_SPEED)
                // 设置初始伤害
                .add(Attributes.ATTACK_DAMAGE, HollowThugAssaultConfig.ATTACK_DAMAGE)
                // 设置初始追踪范围
                .add(Attributes.FOLLOW_RANGE, HollowThugAssaultConfig.FOLLOW_RANGE)
                // 设置击退抗性
                .add(Attributes.KNOCKBACK_RESISTANCE, HollowThugAssaultConfig.KNOCKBACK_RESISTANCE);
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
        hitTarget((float) getAttributeValue(Attributes.ATTACK_DAMAGE), repel, scope);
    }

    public byte getServerStatus() {
        return serverStatus;
    }

    public void setServerStatus(byte serverStatus) {
        this.serverStatus = serverStatus;
    }
}
