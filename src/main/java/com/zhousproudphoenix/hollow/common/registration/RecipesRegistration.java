package com.zhousproudphoenix.hollow.common.registration;

import com.zhousproudphoenix.hollow.Hollow;
import com.zhousproudphoenix.hollow.common.crafting.HollowCraftingRecipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class RecipesRegistration {

    public static final DeferredRegister<RecipeType<?>> RECIPE_TYPES =
            DeferredRegister.create(ForgeRegistries.RECIPE_TYPES, Hollow.MOD_ID);

    public static final DeferredRegister<RecipeSerializer<?>> RECIPE_SERIALIZERS =
            DeferredRegister.create(ForgeRegistries.RECIPE_SERIALIZERS, Hollow.MOD_ID);

    public static final RegistryObject<RecipeType<HollowCraftingRecipe>> HOLLOW_CRAFTING =
            RECIPE_TYPES.register("hollow_crafting", () -> new RecipeType<>() {
                @Override
                public String toString() {
                    return Hollow.MOD_ID + ":hollow_crafting";
                }
            });

    public static final RegistryObject<RecipeSerializer<HollowCraftingRecipe>>
            HOLLOW_CRAFTING_SERIALIZER =
            RECIPE_SERIALIZERS.register("hollow_crafting", HollowCraftingRecipe.Serializer::new);
}