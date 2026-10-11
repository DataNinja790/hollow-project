package com.zhousproudphoenix.hollow.common.block;

import com.zhousproudphoenix.hollow.common.recipe.HollowCraftingRecipe;
import com.zhousproudphoenix.hollow.common.recipe.HollowCraftingRecipeInput;
import com.zhousproudphoenix.hollow.common.registration.BlockEntitiesRegistration;
import com.zhousproudphoenix.hollow.common.registration.RecipesRegistration;
import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.Container;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

import java.util.ArrayList;
import java.util.List;

public class HollowCraftingTableBlockEntity extends BlockEntity
        implements Container, MenuProvider {

    public static final int INPUT_SLOTS = 4;
    public static final int RESULT_SLOT = 4;
    public static final int TOTAL_SLOTS = 5;

    private final NonNullList<ItemStack> items = NonNullList.withSize(TOTAL_SLOTS, ItemStack.EMPTY);
    private List<HollowCraftingRecipe> matchedRecipes = List.of();
    private int selectedRecipe = 0;
    private int lastInputHash = 0;

    public HollowCraftingTableBlockEntity(BlockPos pos, BlockState state) {
        super(BlockEntitiesRegistration.HOLLOW_CRAFTING_TABLE.get(), pos, state);
    }

    // ---------------------------------------------------------
    // 服务端 tick
    // ---------------------------------------------------------
    public void serverTick() {
        Level lvl = this.level;
        if (lvl == null || lvl.isClientSide) return;

        int hash = 0;
        for (int i = 0; i < INPUT_SLOTS; i++) {
            ItemStack s = items.get(i);
            // 1.20.1 没有 ItemStack.hashItemAndComponents
            int itemId = BuiltInRegistries.ITEM.getId(s.getItem());
            int tagHash = s.hasTag() ? s.getTag().hashCode() : 0;
            hash = hash * 31 + itemId;
            hash = hash * 31 + s.getCount();
            hash = hash * 31 + tagHash;
        }
        if (hash != lastInputHash) {
            lastInputHash = hash;
            refreshRecipes();
        }
    }

    // ---------------------------------------------------------
    // 重新计算匹配的配方
    // ---------------------------------------------------------
    public void refreshRecipes() {
        if (level == null) return;
        HollowCraftingRecipeInput input = createRecipeInput();

        List<HollowCraftingRecipe> found = new ArrayList<>();

        // 1.20.1：getAllRecipesFor 返回 List<HollowCraftingRecipe>
        for (HollowCraftingRecipe recipe : level.getRecipeManager().getAllRecipesFor(RecipesRegistration.HOLLOW_CRAFTING.get())) {
            if (recipe.matches(input, level)) {
                found.add(recipe);
            }
        }
        found.sort((a, b) -> b.getId().compareTo(a.getId()));
        this.matchedRecipes = found;

        if (selectedRecipe >= matchedRecipes.size()) {
            selectedRecipe = 0;
        }
        updateResultSlot();
        setChanged();
    }

    private void updateResultSlot() {
        ItemStack result = ItemStack.EMPTY;
        if (level != null
                && !matchedRecipes.isEmpty()
                && selectedRecipe >= 0 && selectedRecipe < matchedRecipes.size()) {
            System.out.println("server: " + matchedRecipes);
            result = matchedRecipes.get(selectedRecipe).getResultItem(level.registryAccess()).copy();
        }
        if (!ItemStack.matches(items.get(RESULT_SLOT), result)) {
            items.set(RESULT_SLOT, result);
        }
    }

    public List<HollowCraftingRecipe> getMatchedRecipes() {
        return matchedRecipes;
    }

    public int getSelectedRecipe() {
        return selectedRecipe;
    }

    public void setSelectedRecipe(int index) {
        if (index >= 0 && index < matchedRecipes.size()) {
            this.selectedRecipe = index;
            updateResultSlot();
            setChanged();
        }
    }

    public HollowCraftingRecipe getCurrentRecipe() {
        if (selectedRecipe >= 0 && selectedRecipe < matchedRecipes.size()) {
            return matchedRecipes.get(selectedRecipe);
        }
        return null;
    }

    public HollowCraftingRecipeInput createRecipeInput() {
        return new HollowCraftingRecipeInput(
                new ArrayList<>(items.subList(0, INPUT_SLOTS)));
    }

    public void dropContents() {
        if (level == null) return;
        for (int i = 0; i < INPUT_SLOTS; i++) {
            ItemStack s = items.get(i);
            if (!s.isEmpty()) {
                net.minecraft.world.Containers.dropItemStack(level,
                        worldPosition.getX(), worldPosition.getY(), worldPosition.getZ(), s);
                items.set(i, ItemStack.EMPTY);
            }
        }
        items.set(RESULT_SLOT, ItemStack.EMPTY);
    }

    // ---------------------------------------------------------
    // Container
    // ---------------------------------------------------------
    @Override public int getContainerSize() { return TOTAL_SLOTS; }

    @Override
    public boolean isEmpty() {
        for (ItemStack s : items) if (!s.isEmpty()) return false;
        return true;
    }

    @Override public ItemStack getItem(int slot) { return items.get(slot); }

    @Override
    public ItemStack removeItem(int slot, int amount) {
        ItemStack s = ContainerHelper.removeItem(items, slot, amount);
        if (!s.isEmpty()) setChanged();
        return s;
    }

    @Override
    public ItemStack removeItemNoUpdate(int slot) {
        return ContainerHelper.takeItem(items, slot);
    }

    @Override
    public void setItem(int slot, ItemStack stack) {
        items.set(slot, stack);
        setChanged();
    }

    @Override
    public boolean stillValid(Player player) {
        return Container.stillValidBlockEntity(this, player);
    }

    @Override
    public void clearContent() {
        items.clear();
        setChanged();
    }

    @Override
    public boolean canPlaceItem(int slot, ItemStack stack) {
        return slot >= 0 && slot < INPUT_SLOTS;
    }

    // ---------------------------------------------------------
    // MenuProvider
    // ---------------------------------------------------------
    @Override
    public Component getDisplayName() {
        return Component.translatable("container.hollow.hollow_crafting_table");
    }

    @Override
    public AbstractContainerMenu createMenu(int id, Inventory inv, Player player) {
        return new com.zhousproudphoenix.hollow.common.menu.HollowCraftingTableMenu(id, inv, this);
    }

    // ---------------------------------------------------------
    // NBT：1.20.1 用 load，不是 loadAdditional
    // ---------------------------------------------------------
    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        ContainerHelper.saveAllItems(tag, items);
        tag.putInt("SelectedRecipe", selectedRecipe);
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        items.clear();
        ContainerHelper.loadAllItems(tag, items);
        selectedRecipe = tag.getInt("SelectedRecipe");
        if (level != null) refreshRecipes();
    }
}