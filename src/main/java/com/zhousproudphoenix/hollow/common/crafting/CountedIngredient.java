package com.zhousproudphoenix.hollow.common.crafting;

import com.google.gson.JsonObject;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;

/** 一个 Ingredient + 所需数量（Forge 1.20.1） */
public class CountedIngredient {

    private final Ingredient ingredient;
    private final int count;

    public CountedIngredient(Ingredient ingredient, int count) {
        this.ingredient = ingredient;
        this.count = count;
    }

    public Ingredient getIngredient() { return ingredient; }
    public int getCount() { return count; }

    public boolean test(ItemStack stack) {
        return !stack.isEmpty()
                && stack.getCount() >= count
                && ingredient.test(stack);
    }

    public boolean isEmpty() {
        return ingredient.isEmpty() || count <= 0;
    }

    // =========================================================
    // JSON：从配方文件读
    // =========================================================
    public static CountedIngredient fromJson(JsonObject json) {
        Ingredient ing = Ingredient.fromJson(json.get("ingredient"));
        int count = GsonHelper.getAsInt(json, "count", 1);
        return new CountedIngredient(ing, count);
    }

    // =========================================================
    // 网络：客户端/服务端同步
    // =========================================================
    public void toNetwork(FriendlyByteBuf buf) {
        ingredient.toNetwork(buf);
        buf.writeVarInt(count);
    }

    public static CountedIngredient fromNetwork(FriendlyByteBuf buf) {
        Ingredient ing = Ingredient.fromNetwork(buf);
        int count = buf.readVarInt();
        return new CountedIngredient(ing, count);
    }
}