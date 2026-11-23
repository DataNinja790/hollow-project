package com.zhousproudphoenix.hollow.common.entity.monster.humanoid.wantedenforcer;

import com.zhousproudphoenix.hollow.common.entity.monster.base.BaseMonsterEntity;
import com.zhousproudphoenix.hollow.common.entity.monster.ethereal.base.BaseEtherealEntity;
import com.zhousproudphoenix.hollow.common.entity.monster.ethereal.dullahan.DullahanConfig;
import com.zhousproudphoenix.hollow.common.entity.monster.ethereal.dullahan.DullahanEntity;
import com.zhousproudphoenix.hollow.common.entity.monster.humanoid.hollowthugassault.HollowThugAssaultConfig;
import com.zhousproudphoenix.hollow.common.entity.monster.humanoid.hollowthugassault.goal.ThugAssaultBasicAttackGoal;
import com.zhousproudphoenix.hollow.common.entity.monster.humanoid.hollowthugassault.goal.ThugAssaultChaseGoal;
import com.zhousproudphoenix.hollow.common.entity.monster.humanoid.wantedenforcer.goal.WantedEnforceDodgeGoal;
import com.zhousproudphoenix.hollow.common.entity.monster.humanoid.wantedenforcer.goal.WantedEnforceJumpSlamAttackGoal;
import com.zhousproudphoenix.hollow.common.entity.monster.humanoid.wantedenforcer.goal.WantedEnforcerChaseGoal;
import com.zhousproudphoenix.hollow.common.entity.monster.humanoid.wantedenforcer.goal.WantedEnforcerStepPunchAttackGoal;
import lombok.Getter;
import lombok.Setter;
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
import static com.zhousproudphoenix.hollow.common.entity.monster.ethereal.dullahan.DullahanConfig.CHASE_STATUS;
import static com.zhousproudphoenix.hollow.common.entity.monster.ethereal.dullahan.DullahanConfig.LOOK_DISTANCE;
import static com.zhousproudphoenix.hollow.common.entity.monster.ethereal.dullahan.DullahanConfig.STROLL_SPEED_MODIFIER;
import static com.zhousproudphoenix.hollow.common.entity.monster.ethereal.dullahan.DullahanConfig.TARGET_SCAN_INTERVAL;
import static com.zhousproudphoenix.hollow.common.entity.monster.humanoid.wantedenforcer.WantedEnforcerConfig.*;
import static com.zhousproudphoenix.hollow.common.entity.monster.humanoid.wantedenforcer.WantedEnforcerConfig.STANDBY_STATUS;

@Getter
@Setter
public class WantedEnforcerEntity extends BaseMonsterEntity {
    // 初始化动画缓存
    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
    // 客户端实体状态
    public static final EntityDataAccessor<Byte> CLIENT_STATUS =
            SynchedEntityData.defineId(WantedEnforcerEntity.class, EntityDataSerializers.BYTE);
    // 服务端实体状态
    private byte serverStatus;
    // 攻击列表
    private final List<Byte> attackList;
    // 下一次使用的攻击方式
    private Byte nextAttackStyle;
    // 位移列表
    private final List<Byte> dodgeList;
    // 下一次位移方式
    private Byte nextDodgeStyle;
    // 动画缓存常量
    private static final RawAnimation CHASE_ANIM = RawAnimation.begin().thenLoop(WantedEnforcerConfig.CHASE_ANIMATION);
    private static final RawAnimation STANDBY_ANIM = RawAnimation.begin().thenLoop(WantedEnforcerConfig.STANDBY_ANIMATION);
    private static final RawAnimation WALK_ANIM = RawAnimation.begin().thenLoop(WantedEnforcerConfig.WALK_ANIMATION);
    private static final RawAnimation STEP_PUNCH_ATTACK_ANIM = RawAnimation.begin().thenLoop(WantedEnforcerConfig.STEP_PUNCH_ATTACK_ANIMATION);
    private static final RawAnimation JUMP_SLAM_ATTACK_ANIM = RawAnimation.begin().thenLoop(WantedEnforcerConfig.JUMP_SLAM_ATTACK_ANIMATION);
    private static final RawAnimation LEFT_DODGE_ANIM = RawAnimation.begin().thenLoop(WantedEnforcerConfig.LEFT_DODGE_ANIMATION);
    private static final RawAnimation RIGHT_DODGE_ANIM = RawAnimation.begin().thenLoop(WantedEnforcerConfig.RIGHT_DODGE_ANIMATION);

    public WantedEnforcerEntity(EntityType<? extends Monster> pEntityType, Level pLevel) {
        super(pEntityType, pLevel);
        // 默认是待机状态
        serverStatus = STANDBY_STATUS;
        // 设置攻击方式列表STEP_PUNCH_ATTACK_STATUS, JUMP_SLAM_ATTACK_STATUS
        attackList = List.of(STEP_PUNCH_ATTACK_STATUS, JUMP_SLAM_ATTACK_STATUS);
        // 默认不触发攻击，在追击时随机
        nextAttackStyle = null;
        // 设置位移列表
        dodgeList = List.of(LEFT_DODGE_STATUS, RIGHT_DODGE_STATUS);
        // 默认不位移
        nextDodgeStyle = null;
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        // 默认是待机状态
        entityData.define(CLIENT_STATUS, STANDBY_STATUS);
    }

    @Override
    public void registerGoals() {
        // 浮在水面上
        goalSelector.addGoal(0, new FloatGoal(this));
        // 锁定玩家为攻击目标
        targetSelector.addGoal(1, new NearestAttackableTargetGoal<>(this, Player.class, true));
        // 锁定其它的生物
        targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(
                this, LivingEntity.class,
                TARGET_SCAN_INTERVAL,
                true,
                true,
                (entity) -> entity instanceof Mob && !(entity instanceof WantedEnforcerEntity))
        );
        // 踏步出拳攻击
        goalSelector.addGoal(3, new WantedEnforcerStepPunchAttackGoal(this, 5F));
        // 跳砸攻击
        goalSelector.addGoal(3, new WantedEnforceJumpSlamAttackGoal(this));
        // 左位移
        goalSelector.addGoal(3, new WantedEnforceDodgeGoal(this, LEFT_DODGE_STATUS));
        // 右位移
        goalSelector.addGoal(3, new WantedEnforceDodgeGoal(this, RIGHT_DODGE_STATUS));
        // 追击
        goalSelector.addGoal(4, new WantedEnforcerChaseGoal(this, WantedEnforcerConfig.ATTACK_CHASE_MULTIPLIER));
        // 如果被攻击，将攻击者设定我攻击目标
        targetSelector.addGoal(5, new HurtByTargetGoal(this));
        // 随机走动，不攻击时，让它像普通生物一样到处逛逛
        goalSelector.addGoal(6, new WaterAvoidingRandomStrollGoal(this, STROLL_SPEED_MODIFIER));
        // 看向玩家，让它时不时转头看向附近的玩家（增加互动感）
        goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, LOOK_DISTANCE));
    }

    @Override
    public void tick() {
        super.tick();
        if (!level().isClientSide) {
            if (serverStatus != entityData.get(CLIENT_STATUS)) {
                entityData.set(CLIENT_STATUS, serverStatus);
            }
        }
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllerRegistrar) {
        controllerRegistrar.add(new AnimationController<>(
                this,
                ANIMATION_CONTROLLER_NAME,
                5,
                this::predicate));
    }

    private PlayState predicate(AnimationState<WantedEnforcerEntity> event) {
        byte start = entityData.get(CLIENT_STATUS);
        AnimationController<?> controller = event.getController();
        if (start == WantedEnforcerConfig.CHASE_STATUS) {
            controller.setAnimation(CHASE_ANIM);
        }
        else if (start == WantedEnforcerConfig.LEFT_DODGE_STATUS) {
            controller.setAnimation(LEFT_DODGE_ANIM);
        }
        else if (start == WantedEnforcerConfig.RIGHT_DODGE_STATUS) {
            controller.setAnimation(RIGHT_DODGE_ANIM);
        }
        else if (start == WantedEnforcerConfig.STEP_PUNCH_ATTACK_STATUS) {
            controller.setAnimation(STEP_PUNCH_ATTACK_ANIM);
        }
        else if (start == WantedEnforcerConfig.JUMP_SLAM_ATTACK_STATUS) {
            controller.setAnimation(JUMP_SLAM_ATTACK_ANIM);
        }
        else if (event.isMoving()) {
            controller.setAnimation(WALK_ANIM);
        }
        else {
            controller.setAnimation(STANDBY_ANIM);
        }
        return PlayState.CONTINUE;
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return cache;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes()
                // 设置初始血量上线
                .add(Attributes.MAX_HEALTH, WantedEnforcerConfig.MAX_HEALTH)
                // 设置初始移动速度
                .add(Attributes.MOVEMENT_SPEED, WantedEnforcerConfig.MOVEMENT_SPEED)
                // 设置初始伤害
                .add(Attributes.ATTACK_DAMAGE, WantedEnforcerConfig.STEP_PUNCH_ATTACK_DAMAGE)
                // 设置初始追踪范围
                .add(Attributes.FOLLOW_RANGE, WantedEnforcerConfig.FOLLOW_RANGE)
                // 设置击退抗性
                .add(Attributes.KNOCKBACK_RESISTANCE, WantedEnforcerConfig.KNOCKBACK_RESISTANCE)
                // 设置护甲值
                .add(Attributes.ARMOR, WantedEnforcerConfig.ARMOR)
                // 设置盔甲韧性
                .add(Attributes.ARMOR_TOUGHNESS, WantedEnforcerConfig.ARMOR_TOUGHNESS);
    }

    @Override
    public float getAttackDamage() {
        if (serverStatus == STEP_PUNCH_ATTACK_STATUS) {
            return (float) STEP_PUNCH_ATTACK_DAMAGE;
        }
        return (float) JUMP_SLAM_ATTACK_DAMAGE;
    }

    public boolean isPhysicallyMoving() {
        Vec3 delta = this.getDeltaMovement();
        double threshold = 1e-5;
        return Math.abs(delta.x) > threshold || Math.abs(delta.z) > threshold;
    }
}
