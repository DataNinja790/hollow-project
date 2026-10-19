package com.zhousproudphoenix.hollow.common.item;

import com.zhousproudphoenix.hollow.common.savedata.HollowManagerSaveData;
import com.zhousproudphoenix.hollow.common.entity.projectile.hollowseeker.HollowSeekerEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;

public class HollowSeekerItem extends Item {
    public HollowSeekerItem(Properties pProperties) {
        super(pProperties);
    }

    // 当玩家右键点击时触发
    @Override
    public @NotNull InteractionResultHolder<ItemStack> use(@NotNull Level level,
                                                           Player player,
                                                           @NotNull InteractionHand hand) {
        ItemStack itemstack = player.getItemInHand(hand); // 获取玩家当前这只手里的物品
        // 播放原版抛出末影眼的声音
        level.playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.ENDER_EYE_LAUNCH,
                SoundSource.NEUTRAL, 0.5F, 0.4F / (level.getRandom().nextFloat() * 0.4F + 0.8F));
        // 只在服务器端生成实体，防止客户端出现幽灵实体
        if (!level.isClientSide) {
            HollowSeekerEntity seeker = new HollowSeekerEntity(level, player.getX(), player.getY(0.5D), player.getZ());
            // 获取0号空洞的坐标
            BlockPos centerPos = HollowManagerSaveData
                    .get((ServerLevel) level)
                    .getHollowManagerData()
                    .getHollowAttributeDataList()
                    .get(0).getCenterPos();
            // 设置目标是0号空洞
            seeker.signalTo(centerPos);
            // 将实体加入世界
            level.addFreshEntity(seeker);
        }
        // 增加数据统计（使用物品）
        player.awardStat(Stats.ITEM_USED.get(this));
        // 如果不是创造模式，扣除一个物品数量
        if (!player.getAbilities().instabuild) {
            itemstack.shrink(1);
        }
        // 核心返回：告诉游戏“成功消耗了物品”，并把修改后的 itemstack 还给游戏
        return InteractionResultHolder.sidedSuccess(itemstack, level.isClientSide());
    }
}
