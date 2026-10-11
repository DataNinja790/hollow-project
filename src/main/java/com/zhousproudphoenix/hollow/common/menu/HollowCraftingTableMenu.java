package com.zhousproudphoenix.hollow.common.menu;

import com.zhousproudphoenix.hollow.common.block.HollowCraftingTableBlockEntity;
import com.zhousproudphoenix.hollow.common.recipe.CountedIngredient;
import com.zhousproudphoenix.hollow.common.recipe.HollowCraftingRecipe;
import com.zhousproudphoenix.hollow.common.recipe.HollowCraftingRecipeInput;
import com.zhousproudphoenix.hollow.common.registration.MenusRegistration;
import com.zhousproudphoenix.hollow.common.registration.MessagesRegistration;
import com.zhousproudphoenix.hollow.common.registration.RecipesRegistration;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

import java.util.ArrayList;
import java.util.List;

public class HollowCraftingTableMenu extends AbstractContainerMenu {

    public static final int INPUT_SLOTS = HollowCraftingTableBlockEntity.INPUT_SLOTS;
    public static final int RESULT_SLOT = HollowCraftingTableBlockEntity.RESULT_SLOT;
    public static final int TOTAL_SLOTS = HollowCraftingTableBlockEntity.TOTAL_SLOTS;
    private static final int PLAYER_INV_START = TOTAL_SLOTS;

    private final HollowCraftingTableBlockEntity blockEntity;
    private final Level level;

    /** 仅客户端维护：配方列表的只读快照 */
    private List<HollowCraftingRecipe> clientRecipes = List.of();

    /** 客户端专用于渲染高亮的索引 */
    private int clientSelected = 0;

    // =========================================================
    // 客户端构造
    // =========================================================
    public HollowCraftingTableMenu(int id, Inventory playerInv, FriendlyByteBuf buf) {
        this(id, playerInv, (HollowCraftingTableBlockEntity)
                playerInv.player.level().getBlockEntity(buf.readBlockPos()));
    }

    // =========================================================
    // 服务端构造
    // =========================================================
    public HollowCraftingTableMenu(int id, Inventory playerInv, HollowCraftingTableBlockEntity be) {
        super(MenusRegistration.HOLLOW_CRAFTING_TABLE.get(), id);
        this.blockEntity = be;
        this.level = playerInv.player.level();

        // 4 个输入槽（2×2）
        for (int i = 0; i < INPUT_SLOTS; i++) {
            int x = 20 + (i % 2) * 22;
            int y = 20 + (i / 2) * 22;
            this.addSlot(new Slot(be, i, x, y));
        }

        // 结果槽（只读）
        this.addSlot(new Slot(be, RESULT_SLOT, 143, 33) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return false;
            }

            @Override
            public void onTake(Player player, ItemStack stack) {
                consumeIngredients();
                super.onTake(player, stack);
            }

            @Override
            public boolean mayPickup(Player player) {
                return !getItem().isEmpty();
            }
        });

        // 玩家背包 3×9
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                this.addSlot(new Slot(playerInv, col + row * 9 + 9, 8 + col * 18, 84 + row * 18));
            }
        }
        // 快捷栏 1×9
        for (int col = 0; col < 9; col++) {
            this.addSlot(new Slot(playerInv, col, 8 + col * 18, 142));
        }

        // 首次刷新（仅服务端）
        if (!level.isClientSide) {
            be.refreshRecipes();
        }
    }

    // =========================================================
    // 槽位变化
    // =========================================================
    @Override
    public void slotsChanged(Container container) {
        super.slotsChanged(container);
        if (container == blockEntity && level.isClientSide) {
            this.clientRecipes = computeClientRecipes();
        }
    }

    // =========================================================
    // 客户端配方匹配（1.20.1 的 getRecipesFor 直接返回 List<T>）
    // =========================================================
    private List<HollowCraftingRecipe> computeClientRecipes() {
        HollowCraftingRecipeInput input = new HollowCraftingRecipeInput(
                List.of(
                        blockEntity.getItem(0), blockEntity.getItem(1),
                        blockEntity.getItem(2), blockEntity.getItem(3)
                ));
        List<HollowCraftingRecipe> recipes = new ArrayList<>(level.getRecipeManager()
                .getRecipesFor(RecipesRegistration.HOLLOW_CRAFTING.get(), input, level));
        recipes.sort((a, b) -> b.getId().compareTo(a.getId()));
        return recipes;
    }

    // =========================================================
    // 供 Screen 使用
    // =========================================================
    public List<HollowCraftingRecipe> getRecipes() {
        System.out.println("client: " + clientRecipes);
        return level.isClientSide ? clientRecipes : blockEntity.getMatchedRecipes();
    }

    public int getSelectedIndex() {
        return blockEntity.getSelectedRecipe();
    }

    public int getClientSelected() {
        return level.isClientSide ? clientSelected : blockEntity.getSelectedRecipe();
    }

    /** 客户端点击列表后调用：先本地乐观更新，再发包 */
    public void selectRecipe(int index) {
        List<HollowCraftingRecipe> list = getRecipes();
        if (index < 0 || index >= list.size()) return;

        if (level.isClientSide) {
            clientSelected = index;
            MessagesRegistration.sendSelectRecipe(blockEntity.getBlockPos(), index);
        } else {
            blockEntity.setSelectedRecipe(index);
        }
    }

    // =========================================================
    // 扣减输入
    // =========================================================
    private void consumeIngredients() {
        HollowCraftingRecipe recipe = blockEntity.getCurrentRecipe();
        if (recipe == null) return;

        for (int i = 0; i < INPUT_SLOTS; i++) {
            CountedIngredient req = recipe.inputAt(i);
            if (req == null) continue;
            ItemStack stack = blockEntity.getItem(i);
            int remaining = stack.getCount() - req.getCount();
            blockEntity.setItem(i, remaining <= 0
                    ? ItemStack.EMPTY
                    : stack.copyWithCount(remaining));
        }
        if (!level.isClientSide) blockEntity.refreshRecipes();
    }

    // =========================================================
    // 快捷移动
    // =========================================================
    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        Slot slot = this.slots.get(index);
        if (slot == null || !slot.hasItem()) return ItemStack.EMPTY;

        ItemStack stackInSlot = slot.getItem();
        ItemStack result = stackInSlot.copy();

        if (index == RESULT_SLOT) {
            if (!this.moveItemStackTo(stackInSlot, PLAYER_INV_START, this.slots.size(), true)) {
                return ItemStack.EMPTY;
            }
            consumeIngredients();
        } else if (index < TOTAL_SLOTS) {
            if (!this.moveItemStackTo(stackInSlot, PLAYER_INV_START, this.slots.size(), true)) {
                return ItemStack.EMPTY;
            }
        } else {
            if (!this.moveItemStackTo(stackInSlot, 0, INPUT_SLOTS, false)) {
                return ItemStack.EMPTY;
            }
        }

        if (stackInSlot.isEmpty()) {
            slot.setByPlayer(ItemStack.EMPTY);
        } else {
            slot.setChanged();
        }
        return result;
    }

    @Override
    public boolean stillValid(Player player) {
        return blockEntity.stillValid(player);
    }

    /** Screen 每 tick 调用，刷新本地配方列表 */
    public void clientTick() {
        if (level.isClientSide) {
            List<HollowCraftingRecipe> fresh = computeClientRecipes();
            if (fresh.size() != clientRecipes.size()) {
                clientRecipes = fresh;
                if (clientSelected >= clientRecipes.size()) {
                    clientSelected = 0;
                }
            }
        }
    }
}