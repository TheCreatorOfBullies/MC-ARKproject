package com.arkcraft;

import com.arkcraft.network.ModNetwork;
import com.arkcraft.registry.ModBlocks;
import com.arkcraft.registry.ModCreativeTabs;
import com.arkcraft.registry.ModEntities;
import com.arkcraft.registry.ModItems;
import com.arkcraft.registry.ModMenus;
import com.arkcraft.survivor.SurvivorCapability;
import com.mojang.logging.LogUtils;
import net.minecraft.world.entity.Entity;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import org.slf4j.Logger;

@Mod(ArkCraftMod.MODID)
public class ArkCraftMod {
    public static final String MODID = "arkcraft";
    public static final Logger LOGGER = LogUtils.getLogger();

    public ArkCraftMod() {
        IEventBus modEventBus = FMLJavaModLoadingContext.get().getModEventBus();

        ModBlocks.BLOCKS.register(modEventBus);
        ModItems.ITEMS.register(modEventBus);
        ModEntities.ENTITIES.register(modEventBus);
        ModMenus.MENUS.register(modEventBus);
        ModCreativeTabs.TABS.register(modEventBus);

        modEventBus.addListener(this::commonSetup);
        modEventBus.addListener(ModEntities::registerAttributes);
        modEventBus.addListener(ModEntities::registerSpawnPlacements);
        modEventBus.addListener(SurvivorCapability::register);

        MinecraftForge.EVENT_BUS.addGenericListener(Entity.class, SurvivorCapability::attach);
    }

    private void commonSetup(final FMLCommonSetupEvent event) {
        event.enqueueWork(ModNetwork::register);
        LOGGER.info("ARKCraft: Survival Evolved x Minecraft 1.20.1 initialized!");
    }
}
