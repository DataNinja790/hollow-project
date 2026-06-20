package com.example.examplemod.entity.monster.ethereal.dullahan;

import com.example.examplemod.entity.monster.ethereal.BaseEtherealEntity;
import com.example.examplemod.entity.monster.ethereal.dullahan.goal.*;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.*;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.core.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.core.animation.AnimatableManager;
import software.bernie.geckolib.core.animation.AnimationController;
import software.bernie.geckolib.core.animation.AnimationState;
import software.bernie.geckolib.core.animation.RawAnimation;
import software.bernie.geckolib.core.object.PlayState;
import software.bernie.geckolib.util.GeckoLibUtil;

import java.util.List;

import static com.example.examplemod.entity.monster.ethereal.dullahan.DullahanConfig.*;

public class DullahanEntity extends BaseEtherealEntity implements GeoEntity {
    // 初始化动画缓存
    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);

    // 客户端实体状态
    public static final EntityDataAccessor<Byte> CLIENT_STATUS =
            SynchedEntityData.defineId(DullahanEntity.class, EntityDataSerializers.BYTE);

    // 服务器端实体状态
    private byte serverStatus;

    // 客户端实体状态当前是否在处于冲刺
    public static final EntityDataAccessor<Boolean> CLIENT_IS_DASH =
            SynchedEntityData.defineId(DullahanEntity.class, EntityDataSerializers.BOOLEAN);

    // 服务器端实体状态当前是否在处于冲刺
    private boolean serverIsDash;

    // 攻击列表
    private final List<Byte> attackList;

    // 下一次使用的攻击方式
    private Byte nextAttackStyle;

    /**
     * 构造方法
     * @param pEntityType
     * @param pLevel
     */
    public DullahanEntity(EntityType<? extends Monster> pEntityType, Level pLevel) {
        super(pEntityType, pLevel);
        // 默认是待机状态
        serverStatus = STANDBY_STATUS;
        // 设置攻击方式列表 BASIC_ATTACK_STATUS, SHIELD_BASH_ATTACK_STATUS, SHIELD_SWEEP_ATTACK_STATUS
        attackList = List.of(BASIC_ATTACK_STATUS, SHIELD_BASH_ATTACK_STATUS, SHIELD_SWEEP_ATTACK_STATUS, CHARGING_THRUST_ATTACK_STATUS);
        // 默认不触发攻击，在追击时随机
        nextAttackStyle = null;
        // 默认不处于冲刺
        serverIsDash = false;
    }

    /**
     * 初始化用来服务器和客户端互通的数据
     */
    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        // 默认是待机状态
        entityData.define(CLIENT_STATUS, STANDBY_STATUS);
        // 默认是不处于冲刺
        entityData.define(CLIENT_IS_DASH, false);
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
        targetSelector.addGoal(1, new NearestAttackableTargetGoal<>(this, Player.class, false));

        // 锁定其它的生物
        targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(
                this, LivingEntity.class,
                TARGET_SCAN_INTERVAL,
                false,
                false,
                (entity) -> entity instanceof Mob && !(entity instanceof BaseEtherealEntity))
        );

        // 举剑冲刺攻击
        goalSelector.addGoal(3, new DullahanChargingThrustAttackGoal(this));

        // 举盾砸击攻击
        goalSelector.addGoal(3, new DullahanShieldSweepAttackGoal(this));

        // 举盾冲刺攻击
        goalSelector.addGoal(3, new DullahanShieldBashAttackGoal(this));

        // 普通攻击
        goalSelector.addGoal(3, new DullahanBasicAttackGoal(this));

        // 追击
        goalSelector.addGoal(4, new DullahanChaseGoal(this, ATTACK_CHASE_MULTIPLIER));

        // 如果被攻击，将攻击者设定我攻击目标
        targetSelector.addGoal(5, new HurtByTargetGoal(this));

        // 随机走动，不攻击时，让它像普通生物一样到处逛逛
        goalSelector.addGoal(6, new WaterAvoidingRandomStrollGoal(this, STROLL_SPEED_MODIFIER));

        // 看向玩家，让它时不时转头看向附近的玩家（增加互动感）
        goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, LOOK_DISTANCE));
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
        if (serverIsDash != entityData.get(CLIENT_IS_DASH)) {
            entityData.set(CLIENT_IS_DASH, serverIsDash);
        }
        System.out.print("状态是：" + getStatusName(serverStatus) + "  目标是：" + getTarget());
        if (serverStatus == CHASE_STATUS) {
            System.out.print("  攻击方式是：" + nextAttackStyle);
        }
        System.out.print("  是否暂停动画：" + serverIsDash);
        System.out.println();
    }

    /**
     * 动画控制器
     * @param controllerRegistrar 参数
     */
    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllerRegistrar) {
        // 动画控制器
        controllerRegistrar.add(new AnimationController<>(
                this,
                DullahanConfig.ANIMATION_CONTROLLER_NAME,
                5,
                this::predicate));
    }

    /**
     * 动画控制器
     * @param event 当前实体的信息
     * @return      是否继续动画
     */
    private PlayState predicate(AnimationState<DullahanEntity> event) {
        byte start = entityData.get(CLIENT_STATUS);
        boolean isDash = entityData.get(CLIENT_IS_DASH);
        AnimationController<?> controller = event.getController();
        if (isDash) {
            controller.setAnimationSpeed(0.0D);
        }
        else {
            controller.setAnimationSpeed(1.0D);
        }
        if (start == CHARGING_THRUST_ATTACK_STATUS) {
            event.getController().setAnimation(RawAnimation.begin().thenLoop(DullahanConfig.CHARGING_THRUST_ATTACK_ANIMATION));
        }
        else if (start == SHIELD_SWEEP_ATTACK_STATUS) {
            event.getController().setAnimation(RawAnimation.begin().thenLoop(DullahanConfig.SHIELD_SWEEP_ATTACK_ANIMATION));
        }
        else if (start == SHIELD_BASH_ATTACK_STATUS) {
            event.getController().setAnimation(RawAnimation.begin().thenLoop(DullahanConfig.SHIELD_BASH_ATTACK_ANIMATION));
        }
        else if (start == BASIC_ATTACK_STATUS) {
            event.getController().setAnimation(RawAnimation.begin().thenLoop(DullahanConfig.BASIC_ATTACK_ANIMATION));
        }
        else if (start == CHASE_STATUS) {
            event.getController().setAnimation(RawAnimation.begin().thenLoop(DullahanConfig.CHASE_ANIMATION));
        }
        else if (event.isMoving()) {
            event.getController().setAnimation(RawAnimation.begin().thenLoop(DullahanConfig.WANDER_ANIMATION));
        }
        else {
            event.getController().setAnimation(RawAnimation.begin().thenLoop(DullahanConfig.STANDBY_ANIMATION));
        }
        return PlayState.CONTINUE;
    }

    /**
     * 必须有这个静态方法创建属性
     * @return 实体属性
     */
    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes()
                // 设置初始血量上线
                .add(Attributes.MAX_HEALTH, DullahanConfig.MAX_HEALTH)
                // 设置初始移动速度
                .add(Attributes.MOVEMENT_SPEED, MOVEMENT_SPEED)
                // 设置初始伤害
                .add(Attributes.ATTACK_DAMAGE, DullahanConfig.ATTACK_DAMAGE)
                // 设置初始追踪范围
                .add(Attributes.FOLLOW_RANGE, DullahanConfig.FOLLOW_RANGE)
                // 设置击退抗性
                .add(Attributes.KNOCKBACK_RESISTANCE, KNOCKBACK_RESISTANCE);
    }

    /**
     * 动画缓存返回
     * @return 动画缓存
     */
    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return cache;
    }

    /**
     * 判断当前实体是否有水平速度
     * @return 移动返回true，否则返回false
     */
    public boolean isPhysicallyMoving() {
        Vec3 delta = this.getDeltaMovement();
        double threshold = 1e-5;
        return Math.abs(delta.x) > threshold || Math.abs(delta.z) > threshold;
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
        System.out.println("伤害：" + getAttributeValue(Attributes.ATTACK_DAMAGE));
        hitTarget((float) getAttributeValue(Attributes.ATTACK_DAMAGE), repel, scope);
    }

    /**
     * 调试方法
     * @param status   状态
     * @return         状态的名称
     */
    private String getStatusName(byte status) {
        return switch (status) {
            case STANDBY_STATUS -> "待机";
            case CHASE_STATUS -> "追击";
            case BASIC_ATTACK_STATUS -> "普通攻击";
            case SHIELD_BASH_ATTACK_STATUS -> "举盾冲刺攻击";
            case SHIELD_SWEEP_ATTACK_STATUS -> "举盾砸击攻击状态";
            default -> "UNKNOWN(" + status + ")";
        };
    }

    public byte getServerStatus() {
        return serverStatus;
    }

    public void setServerStatus(byte serverStatus) {
        // 获取当前线程的完整堆栈
        StackTraceElement[] stackTrace = Thread.currentThread().getStackTrace();

        // stackTrace[0] 是 getStackTrace 方法本身
        // stackTrace[1] 是 checkCaller 方法本身
        // stackTrace[2] 就是调用 checkCaller 的那个方法
        if (stackTrace.length > 2) {
            StackTraceElement caller = stackTrace[2];
            System.out.println(">>> 被调用！调用者类: " + caller.getClassName());
            System.out.println(">>> 被调用！调用者方法: " + caller.getMethodName());
            System.out.println(">>> 被调用！所在行号: " + caller.getLineNumber());
            System.out.println("状态修改了，从 " + getStatusName(this.serverStatus) + " 变化成 " + getStatusName(serverStatus));
            System.out.println("所在tick：" + tickCount);
            System.out.println();
        }
        this.serverStatus = serverStatus;
    }

    public List<Byte> getAttackList() {
        return attackList;
    }

    public Byte getNextAttackStyle() {
        return nextAttackStyle;
    }

    public void setNextAttackStyle(Byte nextAttackStyle) {
        this.nextAttackStyle = nextAttackStyle;
    }

    public boolean isServerIsDash() {
        return serverIsDash;
    }

    public void setServerIsDash(boolean serverIsDash) {
        this.serverIsDash = serverIsDash;
    }
}
