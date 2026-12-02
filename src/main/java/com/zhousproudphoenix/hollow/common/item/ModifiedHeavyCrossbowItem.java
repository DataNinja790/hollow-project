package com.zhousproudphoenix.hollow.common.item;

import com.zhousproudphoenix.hollow.client.renderer.ModifiedHeavyCrossbowRenderer;
import com.zhousproudphoenix.hollow.common.registration.ItemsRegistration;
import com.zhousproudphoenix.hollow.common.util.CrossbowShotContext;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.CrossbowItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;
import org.jetbrains.annotations.NotNull;
import software.bernie.geckolib.animatable.GeoItem;
import software.bernie.geckolib.animatable.SingletonGeoAnimatable;
import software.bernie.geckolib.core.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.core.animation.AnimatableManager;
import software.bernie.geckolib.core.animation.AnimationController;
import software.bernie.geckolib.core.animation.AnimationState;
import software.bernie.geckolib.core.animation.RawAnimation;
import software.bernie.geckolib.core.object.PlayState;
import software.bernie.geckolib.util.GeckoLibUtil;

import java.util.function.Consumer;

public class ModifiedHeavyCrossbowItem extends CrossbowItem implements GeoItem {
    private static final String CONTROLLER = "animation_controller";
    // 自定义箭的发射动画
    private static final RawAnimation COCK = RawAnimation.begin().thenPlayAndHold("cock");
    // 其它箭的发射动画
    private static final RawAnimation COCK_ARROW = RawAnimation.begin().thenPlayAndHold("cock_arrow");

    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);

    public ModifiedHeavyCrossbowItem(Properties properties) {
        super(properties);
        SingletonGeoAnimatable.registerSyncedAnimatable(this);
    }

    private static RawAnimation animationFor(ItemStack ammo) {
        if (ammo.is(ItemsRegistration.MODIFIED_HEAVY_BOLT.get())) {
            return COCK;
        }
        return COCK_ARROW;
    }

    @Override
    public void initializeClient(Consumer<IClientItemExtensions> consumer) {
        consumer.accept(new IClientItemExtensions() {
            private ModifiedHeavyCrossbowRenderer renderer;

            @Override
            public BlockEntityWithoutLevelRenderer getCustomRenderer() {
                if (renderer == null) {
                    renderer = new ModifiedHeavyCrossbowRenderer();
                }
                return renderer;
            }
        });
    }

    @Override
    public @NotNull InteractionResultHolder<ItemStack> use(@NotNull Level level, Player player, @NotNull InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        CrossbowShotContext.set(stack);
        try {
            return super.use(level, player, hand);
        }
        finally {
            CrossbowShotContext.clear();
        }
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar registrar) {
        registrar.add(new AnimationController<>(this, CONTROLLER, 5, this::predicate));
    }

    private PlayState predicate(AnimationState<ModifiedHeavyCrossbowItem> event) {
        AnimationController<ModifiedHeavyCrossbowItem> controller = event.getController();
        Player player = Minecraft.getInstance().player;
        ItemStack using = player == null ? ItemStack.EMPTY : player.getUseItem();
        if (player != null && player.isUsingItem() && using.getItem() == this && !isCharged(using)) {
            controller.setAnimation(animationFor(player.getProjectile(using)));
        }
        else if (!(player != null && (isCharged(player.getMainHandItem()) || isCharged(player.getOffhandItem())))) {
            return PlayState.STOP;
        }
        return PlayState.CONTINUE;
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return cache;
    }
}