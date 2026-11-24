package com.zhousproudphoenix.hollow.common.entity.misc.middleman;

import com.zhousproudphoenix.hollow.common.registration.ItemsRegistration;
import lombok.Getter;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundMerchantOffersPacket;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.MerchantMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.trading.Merchant;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.item.trading.MerchantOffers;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.pathfinder.Path;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.List;

@Getter
public class MiddlemanEntity extends PathfinderMob implements Merchant {
    public static final String NBT_ASSETS_NAME = "assetsName";
    public static final String NBT_HOME_X = "HomeX";
    public static final String NBT_HOME_Y = "HomeY";
    public static final String NBT_HOME_Z = "HomeZ";
    public static final String MIDDLEMAN_ID = "middleman";
    public static final List<String> ASSETS_NAME_LIST = List.of("venus", "shepherd");
    public static final double MAX_HEALTH = 20.0D;
    public static final double MOVEMENT_SPEED = 0.3D;
    public static final double FOLLOW_RANGE = 16.0D;
    // 可出去的最大范围
    public static final int RESTRICT_RADIUS = 20;
    // 交易时头部水平转动的最大速度
    public static final float TRADING_LOOK_YAW_SPEED = 30.0F;
    // 交易时头部垂直转动的最大速度
    public static final float TRADING_LOOK_PITCH_SPEED = 30.0F;
    // 检查商人是否卡死的间隔
    public static final int STUCK_CHECK_INTERVAL = 40;
    // 寻路精度（允许距离目标点偏差几格）
    public static final int PATH_ACCURACY = 1;
    //实体传送到方块正中心所需的坐标偏移量
    public static final double TELEPORT_CENTER_OFFSET = 0.5D;
    private static final EntityDataAccessor<String> ASSETS_NAME =
            SynchedEntityData.defineId(MiddlemanEntity.class, EntityDataSerializers.STRING);

    private Player tradingPlayer;
    private MerchantOffers offers;
    private BlockPos homePos;

    public MiddlemanEntity(EntityType<? extends PathfinderMob> pEntityType, Level pLevel) {
        super(pEntityType, pLevel);
    }

    @Override
    public @Nullable SpawnGroupData finalizeSpawn(
            @NotNull ServerLevelAccessor level,
            @NotNull DifficultyInstance difficulty,
            @NotNull MobSpawnType reason,
            @Nullable SpawnGroupData spawnData,
            @Nullable CompoundTag dataTag
    ) {
        setAssetsName(ASSETS_NAME_LIST.get(level.getRandom().nextInt(ASSETS_NAME_LIST.size())));
        homePos = blockPosition();
        restrictTo(homePos, RESTRICT_RADIUS);
        return super.finalizeSpawn(level, difficulty, reason, spawnData, dataTag);
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        entityData.define(ASSETS_NAME, "venus");
    }

    @Override
    protected void registerGoals() {
        // 防溺水
        this.goalSelector.addGoal(0, new FloatGoal(this));
        // 开门
        this.goalSelector.addGoal(1, new OpenDoorGoal(this, true));
        // 随机散步
        this.goalSelector.addGoal(5, new RandomStrollGoal(this, 0.6D));
        // 看向玩家
        this.goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 8.0F));
        // 随机东张西望
        this.goalSelector.addGoal(7, new RandomLookAroundGoal(this));
    }

    @Override
    public void tick() {
        super.tick();
        if (!level().isClientSide) {
            if (getTradingPlayer() != null) {
                getNavigation().stop();
                getLookControl().setLookAt(getTradingPlayer(), TRADING_LOOK_YAW_SPEED, TRADING_LOOK_PITCH_SPEED);
            }
            if (tickCount % STUCK_CHECK_INTERVAL == 0 && homePos != null) {
                Path path = getNavigation().createPath(homePos, PATH_ACCURACY);
                if (path == null || !path.canReach()) {
                    teleportTo(
                            homePos.getX() + TELEPORT_CENTER_OFFSET,
                            homePos.getY(),
                            homePos.getZ() + TELEPORT_CENTER_OFFSET
                    );
                    getNavigation().stop();
                }
            }
        }
    }

    /**
     * 设置当前正在交易的玩家对象
     * @param player 玩家对象
     */
    @Override
    public void setTradingPlayer(@Nullable Player player) {
        tradingPlayer = player;
    }

    /**
     * 返回正在交易的玩家对象
     * @return 玩家对象
     */
    @Override
    public @Nullable Player getTradingPlayer() {
        return tradingPlayer;
    }

    /**
     * 返回商人的价目表
     * @return 返回商人的价目表
     */
    @Override
    public @NotNull MerchantOffers getOffers() {
        if (offers == null) {
            offers = new MerchantOffers();
            // 1 个绿宝石换 10 个丁尼
            offers.add(new MerchantOffer(
                    new ItemStack(Items.EMERALD, 1),
                    new ItemStack(ItemsRegistration.DENNY.get(), 10),
                    1, 0, 0
            ));
            // 2 个基础药粉换 1 个基础丁尼
            offers.add(new MerchantOffer(
                    new ItemStack(ItemsRegistration.STUN_BATON.get(), 1),
                    new ItemStack(ItemsRegistration.DENNY.get(), 10),
                    1, 0, 0
            ));
            // 2 个基础药粉换 1 个基础丁尼
            offers.add(new MerchantOffer(
                    new ItemStack(ItemsRegistration.BASIC_DRUG_POWDER.get(), 2),
                    new ItemStack(ItemsRegistration.DENNY.get(), 1),
                    1, 0, 0
            ));
            // 1 个弱酸液滴换 6 个丁尼
            offers.add(new MerchantOffer(
                    new ItemStack(ItemsRegistration.WEAK_ACID_SOLUTION.get(), 1),
                    new ItemStack(ItemsRegistration.DENNY.get(), 6),
                    1, 0, 0
            ));
            // 1 个辉岭石晶换 6 个丁尼
            offers.add(new MerchantOffer(
                    new ItemStack(ItemsRegistration.LUMITE_CRYSTAL.get(), 1),
                    new ItemStack(ItemsRegistration.DENNY.get(), 6),
                    1, 0, 0
            ));
            // 1 个祛蚀小宝换 2 个丁尼
            offers.add(new MerchantOffer(
                    new ItemStack(ItemsRegistration.CORRUPTION_REMOVER_JR.get(), 1),
                    new ItemStack(ItemsRegistration.DENNY.get(), 2),
                    1, 0, 0
            ));
            // 15 个丁尼换 1 个电棍
            offers.add(new MerchantOffer(
                    new ItemStack(ItemsRegistration.DENNY.get(), 15),
                    new ItemStack(ItemsRegistration.STUN_BATON.get(), 1),
                    1, 0, 0
            ));
            // 6 个丁尼换 1 个弱酸液滴
            offers.add(new MerchantOffer(
                    new ItemStack(ItemsRegistration.DENNY.get(), 6),
                    new ItemStack(ItemsRegistration.WEAK_ACID_SOLUTION.get(), 1),
                    1, 0, 0
            ));
            // 6 个丁尼换 1 个辉岭石晶
            offers.add(new MerchantOffer(
                    new ItemStack(ItemsRegistration.DENNY.get(), 6),
                    new ItemStack(ItemsRegistration.LUMITE_CRYSTAL.get(), 1),
                    1, 0, 0
            ));
            // 10 个丁尼换 1 个简易萝卜
            offers.add(new MerchantOffer(
                    new ItemStack(ItemsRegistration.DENNY.get(), 10),
                    new ItemStack(ItemsRegistration.HOLLOW_FISSURE_COMPASS.get(), 1),
                    1, 0, 0
            ));
            // 1 个丁尼换 1 个基础药粉
            offers.add(new MerchantOffer(
                    new ItemStack(ItemsRegistration.DENNY.get(), 1),
                    new ItemStack(ItemsRegistration.BASIC_DRUG_POWDER.get(), 1),
                    1, 0, 0
            ));
            // 3 个丁尼换 1 个祛蚀小宝
            offers.add(new MerchantOffer(
                    new ItemStack(ItemsRegistration.DENNY.get(), 3),
                    new ItemStack(ItemsRegistration.CORRUPTION_REMOVER_JR.get(), 1),
                    1, 0, 0
            ));
            // 50 个丁尼换 1 个阻蚀药剂
            offers.add(new MerchantOffer(
                    new ItemStack(ItemsRegistration.DENNY.get(), 10),
                    new ItemStack(ItemsRegistration.CORRUPTION_INHLBLITING_MEDICINE.get(), 1),
                    1, 0, 0
            ));
            // 200 个丁尼换 1 个抗蚀药剂
            offers.add(new MerchantOffer(
                    new ItemStack(ItemsRegistration.DENNY.get(), 20),
                    new ItemStack(ItemsRegistration.CORRUPTION_RESIASTANCE_MEDICINE.get(), 1),
                    1, 0, 0
            ));
            // 350 个丁尼换 1 个祛蚀药剂
            offers.add(new MerchantOffer(
                    new ItemStack(ItemsRegistration.DENNY.get(), 35),
                    new ItemStack(ItemsRegistration.CORRUPTION_PURGE_MEDICINE.get(), 1),
                    1, 0, 0
            ));
            // 500 个丁尼换 1 个净蚀药剂
            offers.add(new MerchantOffer(
                    new ItemStack(ItemsRegistration.DENNY.get(), 50),
                    new ItemStack(ItemsRegistration.CORRUPTION_CLEANSE_MEDICINE.get(), 1),
                    1, 0, 0
            ));
        }
        return offers;
    }

    @Override
    public void overrideOffers(@NotNull MerchantOffers merchantOffers) {

    }

    @Override
    public void notifyTrade(@NotNull MerchantOffer merchantOffer) {

    }

    @Override
    public void notifyTradeUpdated(@NotNull ItemStack itemStack) {

    }

    @Override
    public int getVillagerXp() {
        return 0;
    }

    @Override
    public void overrideXp(int i) {

    }

    @Override
    public boolean showProgressBar() {
        return false;
    }

    @Override
    public @NotNull SoundEvent getNotifyTradeSound() {
        return SoundEvents.VILLAGER_YES;
    }

    @Override
    public boolean isClientSide() {
        return level().isClientSide;
    }

    @Override
    public @NotNull InteractionResult mobInteract(@NotNull Player player, @NotNull InteractionHand hand) {
        if (!level().isClientSide && hand == InteractionHand.MAIN_HAND) {
            setTradingPlayer(player);

            if (player instanceof ServerPlayer serverPlayer) {
                // 1. 打开交易菜单
                serverPlayer.openMenu(new SimpleMenuProvider(
                        (containerId, inventory, p) -> new MerchantMenu(containerId, inventory, this),
                        Component.translatable("entity.hollow.cafe_trader")
                ));
                MerchantOffers merchantOffers = this.getOffers();
                if (!merchantOffers.isEmpty()) {
                    serverPlayer.connection.send(new ClientboundMerchantOffersPacket(
                            serverPlayer.containerMenu.containerId,
                            merchantOffers,
                            this.getVillagerXp(),
                            this.getVillagerXp(),
                            false,
                            this.canRestock()
                    ));
                }
            }
            return InteractionResult.SUCCESS;
        }
        return super.mobInteract(player, hand);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes()
                // 设置初始血量上线
                .add(Attributes.MAX_HEALTH, MAX_HEALTH)
                // 设置初始移动速度
                .add(Attributes.MOVEMENT_SPEED, MOVEMENT_SPEED)
                // 设置初始追踪范围
                .add(Attributes.FOLLOW_RANGE, FOLLOW_RANGE);
    }

    @Override
    public void addAdditionalSaveData(@NotNull CompoundTag nbt) {
        super.addAdditionalSaveData(nbt);
        if (getAssetsName() != null) {
            nbt.putString(NBT_ASSETS_NAME, getAssetsName());
        }
        if (homePos != null) {
            nbt.putInt(NBT_HOME_X, homePos.getX());
            nbt.putInt(NBT_HOME_Y, homePos.getY());
            nbt.putInt(NBT_HOME_Z, homePos.getZ());
        }
    }

    @Override
    public void readAdditionalSaveData(@NotNull CompoundTag nbt) {
        super.readAdditionalSaveData(nbt);
        if (nbt.contains(NBT_ASSETS_NAME)) {
            setAssetsName(nbt.getString(NBT_ASSETS_NAME));
        }
        else {
            setAssetsName(ASSETS_NAME_LIST.get(level().getRandom().nextInt(ASSETS_NAME_LIST.size())));
        }
        if (nbt.contains(NBT_HOME_X)) {
            homePos = new BlockPos(nbt.getInt(NBT_HOME_X), nbt.getInt(NBT_HOME_Y), nbt.getInt(NBT_HOME_Z));
        }
        else {
            homePos = blockPosition();
        }
        restrictTo(homePos, RESTRICT_RADIUS);
    }

    @Override
    public boolean isInvulnerableTo(@NotNull DamageSource source) {
        return true;
    }

    public String getAssetsName() {
        return entityData.get(ASSETS_NAME);
    }

    public void setAssetsName(String name) {
        entityData.set(ASSETS_NAME, name);
    }
}
