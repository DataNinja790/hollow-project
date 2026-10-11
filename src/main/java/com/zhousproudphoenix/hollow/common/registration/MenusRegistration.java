package com.zhousproudphoenix.hollow.common.registration;

import com.zhousproudphoenix.hollow.Hollow;
import com.zhousproudphoenix.hollow.common.menu.HollowCraftingTableMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraftforge.common.extensions.IForgeMenuType;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class MenusRegistration {

    public static final DeferredRegister<MenuType<?>> MENUS =
            DeferredRegister.create(ForgeRegistries.MENU_TYPES, Hollow.MOD_ID);

    public static final RegistryObject<MenuType<HollowCraftingTableMenu>>
            HOLLOW_CRAFTING_TABLE = MENUS.register("hollow_crafting_table",
            () -> IForgeMenuType.create(HollowCraftingTableMenu::new));
}