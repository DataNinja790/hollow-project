package com.example.examplemod.entity.ethereal.dullahan;

import com.example.examplemod.entity.ethereal.BaseEtherealEntity;
import com.example.examplemod.entity.ethereal.tyrfing.TyrfingConfig;
import com.example.examplemod.entity.ethereal.tyrfing.TyrfingEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MoverType;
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

public class DullahanEntity extends BaseEtherealEntity implements GeoEntity {
    // 初始化动画缓存
    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);

    public DullahanEntity(EntityType<? extends Monster> pEntityType, Level pLevel) {
        super(pEntityType, pLevel);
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
                return 9.0D;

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
        super.tick();
    }

    @Override
    public float getWalkTargetValue(@NotNull BlockPos pPos, @NotNull LevelReader pLevel) {
        return super.getWalkTargetValue(pPos, pLevel);
    }

    @Override
    public void move(@NotNull MoverType pType, @NotNull Vec3 pPos) {
        super.move(pType, pPos);
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllerRegistrar) {
        // 控制器
        controllerRegistrar.add(new AnimationController<>(
                this,
                DullahanConfig.BASE_CONTROLLER_NAME,
                5,
                this::basePredicate));
    }

    /**
     * 基础移动状态判断 (走、跑、停)
     * @param event 当前实体的信息
     * @return      是否继续动画
     */
    private PlayState basePredicate(AnimationState<DullahanEntity> event) {
        if (event.isMoving()) {
            // 闲逛状态
            event.getController().setAnimation(RawAnimation.begin().thenLoop(DullahanConfig.WALK_ANIMATION));
        }
        else {
            // 待机状态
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
                .add(Attributes.MAX_HEALTH, DullahanConfig.DEFAULT_MAX_HEALTH)
                // 设置初始移动速度
                .add(Attributes.MOVEMENT_SPEED, DullahanConfig.DEFAULT_MOVEMENT_SPEED)
                // 设置初始伤害
                .add(Attributes.ATTACK_DAMAGE, DullahanConfig.DEFAULT_ATTACK_DAMAGE)
                // 设置初始追踪范围
                .add(Attributes.FOLLOW_RANGE, DullahanConfig.DEFAULT_FOLLOW_RANGE);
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
