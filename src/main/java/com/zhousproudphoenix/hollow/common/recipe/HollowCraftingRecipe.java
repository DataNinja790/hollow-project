package com.zhousproudphoenix.hollow.common.recipe;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.zhousproudphoenix.hollow.common.registration.RecipesRegistration;
import net.minecraft.core.RegistryAccess;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.ShapedRecipe;
import net.minecraft.world.level.Level;

import java.util.ArrayList;
import java.util.List;

public class HollowCraftingRecipe implements Recipe<Container> {

    public static final int GRID_SIZE = 4;

    private final ResourceLocation id;
    private final List<CountedIngredient> inputs;
    private final ItemStack result;

    public HollowCraftingRecipe(ResourceLocation id, List<CountedIngredient> inputs, ItemStack result) {
        this.id = id;
        this.inputs = inputs;
        this.result = result;
    }

    @Override
    public ResourceLocation getId() {
        return id;
    }

    public List<CountedIngredient> getInputs() {
        return inputs;
    }

    public ItemStack getResult() {
        return result;
    }

    /** 第 i 个槽位需要的原料，越界或空返回 null */
    public CountedIngredient inputAt(int i) {
        if (i < 0 || i >= inputs.size()) return null;
        CountedIngredient ci = inputs.get(i);
        return (ci == null || ci.isEmpty()) ? null : ci;
    }

    // =========================================================
    // Recipe 接口
    // =========================================================
    @Override
    public boolean matches(Container input, Level level) {
        for (int i = 0; i < GRID_SIZE; i++) {
            CountedIngredient req = inputAt(i);
            ItemStack stack = input.getItem(i);
            if (req == null) {
                if (!stack.isEmpty()) return false;
            } else {
                if (!req.test(stack)) return false;
            }
        }
        return true;
    }

    @Override
    public ItemStack assemble(Container input, RegistryAccess registryAccess) {
        return result.copy();
    }

    @Override
    public boolean canCraftInDimensions(int width, int height) {
        return true;
    }

    @Override
    public ItemStack getResultItem(RegistryAccess registryAccess) {
        return result;
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return RecipesRegistration.HOLLOW_CRAFTING_SERIALIZER.get();
    }

    @Override
    public RecipeType<?> getType() {
        return RecipesRegistration.HOLLOW_CRAFTING.get();
    }

    // =========================================================
    // Serializer：1.20.1 用 fromJson / fromNetwork / toNetwork
    // =========================================================
    public static class Serializer implements RecipeSerializer<HollowCraftingRecipe> {

        @Override
        public HollowCraftingRecipe fromJson(ResourceLocation id, JsonObject json) {
            JsonArray arr = GsonHelper.getAsJsonArray(json, "inputs");
            List<CountedIngredient> inputs = new ArrayList<>(arr.size());
            for (JsonElement e : arr) {
                inputs.add(CountedIngredient.fromJson(e.getAsJsonObject()));
            }

            // 1.20.1 的物品栈 JSON 格式： {"item":"minecraft:xxx","count":N}
            ItemStack result = ShapedRecipe.itemStackFromJson(
                    GsonHelper.getAsJsonObject(json, "result"));

            return new HollowCraftingRecipe(id, inputs, result);
        }

        @Override
        public HollowCraftingRecipe fromNetwork(ResourceLocation id, FriendlyByteBuf buf) {
            int size = buf.readVarInt();
            List<CountedIngredient> inputs = new ArrayList<>(size);
            for (int i = 0; i < size; i++) {
                inputs.add(CountedIngredient.fromNetwork(buf));
            }
            ItemStack result = buf.readItem();
            return new HollowCraftingRecipe(id, inputs, result);
        }

        @Override
        public void toNetwork(FriendlyByteBuf buf, HollowCraftingRecipe recipe) {
            buf.writeVarInt(recipe.inputs.size());
            for (CountedIngredient ci : recipe.inputs) {
                ci.toNetwork(buf);
            }
            buf.writeItem(recipe.result);
        }
    }

    @Override
    public String toString() {
        return id.toString();
    }
}