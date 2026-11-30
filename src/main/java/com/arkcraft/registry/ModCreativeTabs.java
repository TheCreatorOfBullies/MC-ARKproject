package com.arkcraft.registry;

import com.arkcraft.ArkCraftMod;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

public class ModCreativeTabs {
    public static final DeferredRegister<CreativeModeTab> TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, ArkCraftMod.MODID);

    public static final RegistryObject<CreativeModeTab> ARKCRAFT_TAB = TABS.register("arkcraft_tab",
            () -> CreativeModeTab.builder()
                    .withTabsBefore(CreativeModeTabs.COMBAT)
                    .title(Component.translatable("itemGroup.arkcraft"))
                    .icon(() -> ModItems.SPECIMEN_IMPLANT.get().getDefaultInstance())
                    .displayItems((params, output) -> {
                        for (RegistryObject<Item> entry : ModItems.ITEMS.getEntries()) {
                            output.accept(entry.get());
                        }
                    })
                    .build());
}
