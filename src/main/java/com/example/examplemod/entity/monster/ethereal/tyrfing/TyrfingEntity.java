package com.example.examplemod.entity.monster.ethereal.tyrfing;

import com.example.examplemod.entity.monster.ethereal.BaseEtherealEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.core.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.core.animation.AnimatableManager;
import software.bernie.geckolib.core.animation.AnimationController;
import software.bernie.geckolib.core.animation.AnimationState;
import software.bernie.geckolib.core.animation.RawAnimation;
import software.bernie.geckolib.core.object.PlayState;
import software.bernie.geckolib.util.GeckoLibUtil;

import static com.example.examplemod.entity.monster.ethereal.dullahan.DullahanConfig.KNOCKBACK_RESISTANCE;
import static com.example.examplemod.entity.monster.ethereal.tyrfing.TyrfingConfig.ATTACK_1_ANIMATION_LENGTH;
import static com.example.examplemod.entity.monster.ethereal.tyrfing.TyrfingConfig.RUN_ANIMATION_LENGTH;
import static net.minecraft.server.MinecraftServer.MS_PER_TICK;

/**
 * 提尔锋怪物实体类
 * 有怪物行为和属性
 */
public class TyrfingEntity extends BaseEtherealEntity implements GeoEntity {
    // 初始化动画缓存
    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);

    // 奔跑计数器，-1表示没有处于奔跑，大于等于0处于奔跑（一次奔跑持续1秒左右）
    private static final EntityDataAccessor<Long> RUN_COUNT =
            SynchedEntityData.defineId(TyrfingEntity.class, EntityDataSerializers.LONG);

    // 攻击动画计数器，-1表示没有处于攻击动画播放中，大于等于0处于攻击动画播放中（一次攻击动画持续2.75秒左右）
    private static final EntityDataAccessor<Long> ATTACK_COUNT =
            SynchedEntityData.defineId(TyrfingEntity.class, EntityDataSerializers.LONG);

    // 动画缓存常量
    private static final RawAnimation ATTACK_1_ANIM = RawAnimation.begin().thenPlay(TyrfingConfig.ATTACK_1_ANIMATION);
    private static final RawAnimation RUN_ANIM      = RawAnimation.begin().thenLoop(TyrfingConfig.RUN_ANIMATION);
    private static final RawAnimation WALK_ANIM     = RawAnimation.begin().thenLoop(TyrfingConfig.WALK_ANIMATION);
    private static final RawAnimation STANDBY_ANIM  = RawAnimation.begin().thenLoop(TyrfingConfig.STANDBY_ANIMATION);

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
        // 如果死亡了直接返回
        if (!this.isAlive()) return;
        super.registerGoals();
        this.goalSelector.addGoal(0, new FloatGoal(this));

        // 核心攻击逻辑，让生物寻找并攻击距离最近的玩家
        this.targetSelector.addGoal(0, new NearestAttackableTargetGoal<>(
                this,
                Player.class,
                true)
        );

        // 攻击其它的生物
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(
                this, LivingEntity.class,
                TyrfingConfig.TARGET_SCAN_INTERVAL,
                true,
                true,
                (entity) -> entity instanceof Mob && !(entity instanceof BaseEtherealEntity))
        );

        // 近战攻击，当靠近目标时，执行近战攻击（挥动手臂并造成伤害）
        this.goalSelector.addGoal(2, new MeleeAttackGoal(
                this,
                TyrfingConfig.ATTACK_CHASE_MULTIPLIER,
                false));

        // 随机走动，不攻击时，让它像普通生物一样到处逛逛
        this.goalSelector.addGoal(3, new WaterAvoidingRandomStrollGoal(
                this,
                TyrfingConfig.STROLL_SPEED_MODIFIER)
        );

        // 看向玩家，让它时不时转头看向附近的玩家（增加互动感）
        this.goalSelector.addGoal(4, new LookAtPlayerGoal(
                this,
                Player.class,
                TyrfingConfig.LOOK_DISTANCE)
        );

        // 被攻击后反击，如果它被其他生物打了，会转头去攻击那个生物
        this.targetSelector.addGoal(2, new HurtByTargetGoal(this));

        // 最高优先级：近战攻击 AI
        this.goalSelector.addGoal(1, new MeleeAttackGoal(this, 1.2D, false) {

            @Override
            protected double getAttackReachSqr(@NotNull LivingEntity enemy) {
                // 🎯 核心控制点：返回攻击距离的“平方值”
                // 你想要 3 格的攻击距离，3 的平方就是 9.0
                return 9.0D;

                // 更加严谨专业的工业级写法（考虑目标体型，防止打大体型Boss时手短）：
                // double attackDistance = 3.0D + enemy.getBbWidth();
                // return attackDistance * attackDistance;
            }
        });

        // 其他 AI（如游荡、看玩家）
        this.goalSelector.addGoal(2, new WaterAvoidingRandomStrollGoal(this, 1.0D));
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
     * 下一步的移动打分，如果不是空洞群系就打低分尽可能不出空洞
     * @param pPos
     * @param pLevel
     * @return
     */
    @Override
    public float getWalkTargetValue(@NotNull BlockPos pPos, LevelReader pLevel) {
        return super.getWalkTargetValue(pPos, pLevel);
    }

    /**
     * 拦截实体出去空洞范围
     * @param pType
     * @param pPos
     */
    @Override
    public void move(@NotNull MoverType pType, @NotNull Vec3 pPos) {
        super.move(pType, pPos);
    }

    /**
     * 每一个tick时间执行一次的方法
     */
    @Override
    public void tick() {
        // 调用父类方法，保证 AI 和物理引擎正常工作
        super.tick();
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
            if (getTarget() != null) {
                getLookControl().setLookAt(getTarget(), 30.0F, 30.0F);
            }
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
                float damage = (float) this.getAttributeValue(Attributes.ATTACK_DAMAGE);
                // 执行伤害判定
                target.hurt(this.damageSources().mobAttack(this), damage);
                // 击退效果
                target.knockback(0.5D, this.getX() - target.getX(), this.getZ() - target.getZ());
            }
        }
    }

    /**
     * 动画控制器
     * @param controllerRegistrar 构造器
     */
    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllerRegistrar) {
        // 控制器
        controllerRegistrar.add(new AnimationController<>(
                this,
                TyrfingConfig.CONTROLLER_NAME,
                5,
                this::predicate));
    }

    /**
     * 状态判断播放动画
     * @param event 当前实体的信息
     * @return      是否继续动画
     */
    private PlayState predicate(AnimationState<TyrfingEntity> event) {
        if (!this.entityData.get(ATTACK_COUNT).equals(-1L)) {
            // 攻击状态
            event.getController().setAnimation(ATTACK_1_ANIM);
        }
        else if (event.isMoving()) {
            // 移动状态
            Long runCount = this.entityData.get(RUN_COUNT);
            if (!runCount.equals(-1L)) {
                // 奔跑状态
                event.getController().setAnimation(RUN_ANIM);
            }
            else {
                // 闲逛状态
                event.getController().setAnimation(WALK_ANIM);
            }
        }
        else {
            // 待机状态
            event.getController().setAnimation(STANDBY_ANIM);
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
                .add(Attributes.MAX_HEALTH, TyrfingConfig.DEFAULT_MAX_HEALTH)
                // 设置初始移动速度
                .add(Attributes.MOVEMENT_SPEED, TyrfingConfig.DEFAULT_MOVEMENT_SPEED)
                // 设置初始伤害
                .add(Attributes.ATTACK_DAMAGE, TyrfingConfig.DEFAULT_ATTACK_DAMAGE)
                // 设置初始追踪范围
                .add(Attributes.FOLLOW_RANGE, TyrfingConfig.DEFAULT_FOLLOW_RANGE)
                // 设置击退抗性
                .add(Attributes.KNOCKBACK_RESISTANCE, TyrfingConfig.KNOCKBACK_RESISTANCE);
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
