package com.example.examplemod.entity.tyrfing;

import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.core.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.core.animation.AnimatableManager;
import software.bernie.geckolib.core.animation.AnimationController;
import software.bernie.geckolib.core.animation.AnimationState;
import software.bernie.geckolib.core.animation.RawAnimation;
import software.bernie.geckolib.core.object.PlayState;
import software.bernie.geckolib.util.GeckoLibUtil;

import static com.example.examplemod.entity.tyrfing.TyrfingConfig.ATTACK_1_ANIMATION_LENGTH;
import static com.example.examplemod.entity.tyrfing.TyrfingConfig.RUN_ANIMATION_LENGTH;
import static net.minecraft.server.MinecraftServer.MS_PER_TICK;

/**
 * 提尔锋怪物实体类
 * 有怪物行为和属性
 */
public class TyrfingEntity extends Monster implements GeoEntity {
    // 初始化动画缓存
    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);

    // 奔跑计数器，-1表示没有处于奔跑，大于等于0处于奔跑（一次奔跑持续1秒左右）
    private static final EntityDataAccessor<Long> RUN_COUNT = SynchedEntityData.defineId(TyrfingEntity.class, EntityDataSerializers.LONG);

    // 攻击动画计数器，-1表示没有处于攻击动画播放中，大于等于0处于攻击动画播放中（一次攻击动画持续2.75秒左右）
    private static final EntityDataAccessor<Long> ATTACK_COUNT = SynchedEntityData.defineId(TyrfingEntity.class, EntityDataSerializers.LONG);

    /**
     * 构造方法，直接调用父类构造方法
     * @param type 实体类型
     * @param level 世界，有当前世界的所有信息
     */
    public TyrfingEntity(EntityType<TyrfingEntity> type, Level level) {
        super(type, level);
    }

    /**
     * 初始化用来服务器和客户端互通的数据
     */
    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        // 控制怪物是否跑步，-1时不是奔跑，大于-1时奔跑
        this.entityData.define(RUN_COUNT, -1L);
        // 控制怪物播放攻击动画，-1不播放，播放到55
        this.entityData.define(ATTACK_COUNT, -1L);
    }

    /**
     * 怪物的行动逻辑
     */
    @Override
    protected void registerGoals() {
        super.registerGoals();
        // 核心攻击逻辑，让生物寻找并攻击距离最近的玩家
        this.targetSelector.addGoal(1, new NearestAttackableTargetGoal<>(
                this,
                Player.class,
                false)
        );

        // 攻击其它的生物
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(
                this, LivingEntity.class,
                TyrfingAttributes.TARGET_SCAN_INTERVAL,
                false,
                false,
                (entity) -> entity instanceof Mob && !(entity instanceof TyrfingEntity))
        );

        // 近战攻击，当靠近目标时，执行近战攻击（挥动手臂并造成伤害）
        this.goalSelector.addGoal(2, new MeleeAttackGoal(
                this,
                TyrfingAttributes.ATTACK_CHASE_MULTIPLIER,
                false));

        // 随机走动，不攻击时，让它像普通生物一样到处逛逛
        this.goalSelector.addGoal(3, new WaterAvoidingRandomStrollGoal(
                this,
                TyrfingAttributes.STROLL_SPEED_MODIFIER)
        );

        // 看向玩家，让它时不时转头看向附近的玩家（增加互动感）
        this.goalSelector.addGoal(4, new LookAtPlayerGoal(
                this,
                Player.class,
                TyrfingAttributes.LOOK_DISTANCE)
        );

        // 被攻击后反击，如果它被其他生物打了，会转头去攻击那个生物
        this.targetSelector.addGoal(2, new HurtByTargetGoal(this));
    }

    /**
     * 重写挥手时的处理，不要立马出伤害
     * @param target 实体对象
     * @return 是否进入攻击状态
     */
    @Override
    public boolean doHurtTarget(@NotNull Entity target) {
        // 返回 true 表示攻击意图成功，但这里我们不写伤害逻辑
        // 这样原版的 MeleeAttackGoal 就会认为攻击“发动”了，从而触发 swinging
        this.level().broadcastEntityEvent(this, (byte)4); // 触发客户端的挥手动画
        return true;
    }

    /**
     * 每一个tick时间执行一次的方法
     */
    @Override
    public void tick() {
        // 调用父类方法，保证 AI 和物理引擎正常工作
        super.tick();

        // 逻辑只在服务端运行，防止客户端同步抖动
        if (!this.level().isClientSide) {
            Long runCount = this.entityData.get(RUN_COUNT);
            // 触发奔跑
            if (runCount.equals(-1L) && this.getTarget() != null) {
                this.entityData.set(RUN_COUNT, 0L);
            }
            // 奔跑结束（持续1秒）
            else if (runCount.equals(RUN_ANIMATION_LENGTH / MS_PER_TICK)) {
                this.entityData.set(RUN_COUNT, -1L);
            }
            // 奔跑中，计数加1
            else if (!runCount.equals(-1L)) {
                this.entityData.set(RUN_COUNT, ++runCount);
            }

            Long attackCount =  this.entityData.get(ATTACK_COUNT);
            // 触发攻击
            if (this.swinging && attackCount.equals(-1L)) {
                this.entityData.set(ATTACK_COUNT, 0L);
            }
            // 攻击结束（持续大约2.5秒）
            else if (attackCount.equals(ATTACK_1_ANIMATION_LENGTH / MS_PER_TICK)) {
                this.entityData.set(ATTACK_COUNT, -1L);
                // 让模型动一点，主要是让ai快一点触发寻路
                if (this.getTarget() != null) {
                    this.getNavigation().moveTo(this.getTarget(), 1.5D);
                }
            }
            // 攻击中，计数加1，并停止怪物移动
            else if (!attackCount.equals(-1L)) {
                this.entityData.set(ATTACK_COUNT, ++attackCount);
                // 设置怪物没有移动
                this.setDeltaMovement(0, this.getDeltaMovement().y, 0);
                // 通知渲染器，修改了移动参数
                this.hasImpulse = true;
                // 停止ai的自动寻路
                this.getNavigation().stop();
            }
            // 攻击出伤害（大约在0.9秒的时候）
            if (attackCount.equals(19L)) {
                LivingEntity target = this.getTarget(); // 获取当前锁定的目标
                if (target != null && this.distanceToSqr(target) <= 9.0D) { // 检查距离是否够得着
                    // 获取属性中的攻击力
                    float damage = (float)this.getAttributeValue(Attributes.ATTACK_DAMAGE);
                    // 执行伤害判定
                    target.hurt(this.damageSources().mobAttack(this), damage);
                    // 击退效果
                    target.knockback(0.5D, this.getX() - target.getX(), this.getZ() - target.getZ());
                }
            }
        }
    }

    /**
     * 动画控制器
     * @param controllers 构造器
     */
    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        // 移动控制器（走、跑、停）
        controllers.add(new AnimationController<>(
                this,
                TyrfingConfig.BASE_CONTROLLER_NAME,
                5,
                this::basePredicate));

        // 攻击控制器（只管攻击）
        controllers.add(new AnimationController<>(
                this,
                TyrfingConfig.ATTACK_CONTROLLER_NAME,
                2,
                this::attackPredicate)
        );
    }

    /**
     * 基础移动状态判断 (走、跑、停)
     * @param event 当前实体的信息
     * @return 是否继续动画
     */
    private PlayState basePredicate(AnimationState<TyrfingEntity> event) {
        // 如果正在挥手（处于攻击动画中），基础控制器直接返回，不设置任何动画，把骨骼控制权让给 attack_controller
        if (!this.entityData.get(ATTACK_COUNT).equals(-1L)) {
            return PlayState.STOP;
        }
        // 如果正在移动
        if (event.isMoving()) {
            Long runCount = this.entityData.get(RUN_COUNT);
            // 如果处于奔跑状态
            if (!runCount.equals(-1L)) {
                event.getController().setAnimation(RawAnimation.begin().thenLoop(TyrfingConfig.RUN_ANIMATION));
                return PlayState.CONTINUE;
            }
            event.getController().setAnimation(RawAnimation.begin().thenLoop(TyrfingConfig.WALK_ANIMATION));
            return PlayState.CONTINUE;
        }
        // 待机
        event.getController().setAnimation(RawAnimation.begin().thenLoop(TyrfingConfig.STANDBY_ANIMATION));
        return PlayState.CONTINUE;
    }

    /**
     * 攻击控制器（只管攻击）
     * @param event 当前实体的信息
     * @return 是否继续动画
     */
    private PlayState attackPredicate(AnimationState<TyrfingEntity> event) {
        if (!this.entityData.get(ATTACK_COUNT).equals(-1L)) {
            // 使用 setAndContinue，GeckoLib 会处理动画的平滑过渡
            event.getController().setAnimation(RawAnimation.begin().thenPlay(TyrfingConfig.ATTACK_1_ANIMATION));
            return PlayState.CONTINUE;
        }
        // 没攻击时重置，防止卡帧
        event.getController().forceAnimationReset();
        return PlayState.STOP;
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
