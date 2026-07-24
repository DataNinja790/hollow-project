package com.example.examplemod.common.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(PlacedFeature.class)
public class DebugFeatureMixin {
//    @Inject(method = "place", at = @At("HEAD"))
//    private void onPlace(WorldGenLevel pLevel,
//                         ChunkGenerator pGenerator,
//                         RandomSource pRandom,
//                         BlockPos pPos,
//                         CallbackInfoReturnable<Boolean> cir) {
//        // 打印当前尝试生成的特征 ID
//        PlacedFeature self = (PlacedFeature) (Object) this;
//        System.out.println("[Debug] 尝试生成特征: " + self.toString() + " 在坐标: " + pPos.toShortString());
//    }
//
//    @Inject(method = "place", at = @At("RETURN"))
//    private void onPlaceReturn(WorldGenLevel pLevel,
//                               ChunkGenerator pGenerator,
//                               RandomSource pRandom,
//                               BlockPos pPos,
//                               CallbackInfoReturnable<Boolean> cir) {
//        // 打印生成结果，如果为 false，说明由于 Placement 配置或 Target 限制导致未生成
//        if (!cir.getReturnValue()) {
//            System.out.println("[Debug] 特征生成失败 (被过滤或规则不匹配)");
//        }
//    }
}
