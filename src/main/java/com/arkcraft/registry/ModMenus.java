package com.arkcraft.registry;

import com.arkcraft.ArkCraftMod;
import com.arkcraft.menu.DinoInventoryMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraftforge.common.extensions.IForgeMenuType;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModMenus {
    public static final DeferredRegister<MenuType<?>> MENUS =
            DeferredRegister.create(ForgeRegistries.MENU_TYPES, ArkCraftMod.MODID);

    public static final RegistryObject<MenuType<DinoInventoryMenu>> DINO_INVENTORY = MENUS.register("dino_inventory",
            () -> IForgeMenuType.create(DinoInventoryMenu::fromNetwork));
}
