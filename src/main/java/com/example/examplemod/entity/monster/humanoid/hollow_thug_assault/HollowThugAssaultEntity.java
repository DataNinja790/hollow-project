package com.example.examplemod.entity.monster.humanoid.hollow_thug_assault;

import com.example.examplemod.entity.monster.ethereal.BaseEtherealEntity;
import com.example.examplemod.entity.monster.ethereal.dullahan.DullahanConfig;
import com.example.examplemod.entity.monster.ethereal.tyrfing.TyrfingConfig;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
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

import static com.example.examplemod.entity.monster.ethereal.tyrfing.TyrfingConfig.RUN_ANIMATION_LENGTH;
import static net.minecraft.server.MinecraftServer.MS_PER_TICK;

public class HollowThugAssaultEntity extends Monster implements GeoEntity {
    // 初始化动画缓存
    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);

    // 奔跑计数器，-1表示没有处于奔跑，大于等于0处于奔跑（一次奔跑持续1秒左右）
    private static final EntityDataAccessor<Long> RUN_COUNT = SynchedEntityData.defineId(
            HollowThugAssaultEntity.class,
            EntityDataSerializers.LONG);

    public HollowThugAssaultEntity(EntityType<? extends Monster> pEntityType, Level pLevel) {
        super(pEntityType, pLevel);
    }

    /**
     * 初始化用来服务器和客户端互通的数据
     */
    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        // 控制怪物是否跑步，-1时不是奔跑，大于-1时奔跑
        this.entityData.define(RUN_COUNT, -1L);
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
                TyrfingConfig.TARGET_SCAN_INTERVAL,
                false,
                false,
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
            protected double getAttackReachSqr(LivingEntity enemy) {
                // 🎯 核心控制点：返回攻击距离的“平方值”
                // 你想要 3 格的攻击距离，3 的平方就是 9.0
                return 1.0;

                // 更加严谨专业的工业级写法（考虑目标体型，防止打大体型Boss时手短）：
                // double attackDistance = 3.0D + enemy.getBbWidth();
                // return attackDistance * attackDistance;
            }
        });

        // 其他 AI（如游荡、看玩家）
        this.goalSelector.addGoal(2, new WaterAvoidingRandomStrollGoal(this, 1.0D));
    }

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
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllerRegistrar) {
        // 基础控制器
        controllerRegistrar.add(new AnimationController<>(
                this,
                HollowThugAssaultConfig.BASE_CONTROLLER_NAME,
                5,
                this::basePredicate));
    }

    /**
     * 基础移动状态判断 (走、跑、停)
     * @param event 当前实体的信息
     * @return      是否继续动画
     */
    private PlayState basePredicate(AnimationState<HollowThugAssaultEntity> event) {
        if (event.isMoving()) {
            Long runCount = this.entityData.get(RUN_COUNT);
            if (!runCount.equals(-1L)) {
                // 奔跑状态
                event.getController().setAnimation(RawAnimation.begin().thenLoop(HollowThugAssaultConfig.RUN_ANIMATION));
            }
            else {
                // 闲逛状态
                //event.getController().setAnimation(RawAnimation.begin().thenLoop(HollowThugAssaultConfig.WANDE_ANIMATION));
            }
        }
        else {
            // 待机状态
            event.getController().setAnimation(RawAnimation.begin().thenLoop(HollowThugAssaultConfig.STANDBY_ANIMATION));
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
                .add(Attributes.MAX_HEALTH, HollowThugAssaultConfig.DEFAULT_MAX_HEALTH)
                // 设置初始移动速度
                .add(Attributes.MOVEMENT_SPEED, HollowThugAssaultConfig.DEFAULT_MOVEMENT_SPEED)
                // 设置初始伤害
                .add(Attributes.ATTACK_DAMAGE, HollowThugAssaultConfig.DEFAULT_ATTACK_DAMAGE)
                // 设置初始追踪范围
                .add(Attributes.FOLLOW_RANGE, HollowThugAssaultConfig.DEFAULT_FOLLOW_RANGE);
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return cache;
    }
}
