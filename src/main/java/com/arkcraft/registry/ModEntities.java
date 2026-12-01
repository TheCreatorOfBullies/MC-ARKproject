package com.arkcraft.registry;

import com.arkcraft.ArkCraftMod;
import com.arkcraft.entity.dino.DodoEntity;
import com.arkcraft.entity.dino.PteranodonEntity;
import com.arkcraft.entity.dino.RaptorEntity;
import com.arkcraft.entity.dino.TRexEntity;
import com.arkcraft.entity.dino.TriceratopsEntity;
import com.arkcraft.entity.projectile.ThrownBolaEntity;
import com.arkcraft.entity.projectile.ThrownSpearEntity;
import com.arkcraft.entity.projectile.TranqArrowEntity;
import com.arkcraft.entity.projectile.TranqDartEntity;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.SpawnPlacements;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.event.entity.SpawnPlacementRegisterEvent;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModEntities {
    public static final DeferredRegister<EntityType<?>> ENTITIES =
            DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, ArkCraftMod.MODID);

    public static final RegistryObject<EntityType<DodoEntity>> DODO = ENTITIES.register("dodo",
            () -> EntityType.Builder.<DodoEntity>of(DodoEntity::new, MobCategory.CREATURE)
                    .sized(0.65F, 0.85F)
                    .clientTrackingRange(10)
                    .build(new ResourceLocation(ArkCraftMod.MODID, "dodo").toString()));

    public static final RegistryObject<EntityType<RaptorEntity>> RAPTOR = ENTITIES.register("raptor",
            () -> EntityType.Builder.<RaptorEntity>of(RaptorEntity::new, MobCategory.CREATURE)
                    .sized(1.15F, 1.55F)
                    .clientTrackingRange(10)
                    .build(new ResourceLocation(ArkCraftMod.MODID, "raptor").toString()));

    public static final RegistryObject<EntityType<TriceratopsEntity>> TRICERATOPS = ENTITIES.register("triceratops",
            () -> EntityType.Builder.<TriceratopsEntity>of(TriceratopsEntity::new, MobCategory.CREATURE)
                    .sized(2.15F, 2.05F)
                    .clientTrackingRange(10)
                    .build(new ResourceLocation(ArkCraftMod.MODID, "triceratops").toString()));

    public static final RegistryObject<EntityType<PteranodonEntity>> PTERANODON = ENTITIES.register("pteranodon",
            () -> EntityType.Builder.<PteranodonEntity>of(PteranodonEntity::new, MobCategory.CREATURE)
                    .sized(1.35F, 1.30F)
                    .clientTrackingRange(12)
                    .build(new ResourceLocation(ArkCraftMod.MODID, "pteranodon").toString()));

    public static final RegistryObject<EntityType<TRexEntity>> TREX = ENTITIES.register("trex",
            () -> EntityType.Builder.<TRexEntity>of(TRexEntity::new, MobCategory.CREATURE)
                    .sized(2.85F, 3.85F)
                    .clientTrackingRange(12)
                    .build(new ResourceLocation(ArkCraftMod.MODID, "trex").toString()));

    // Projectiles
    public static final RegistryObject<EntityType<ThrownSpearEntity>> THROWN_SPEAR = ENTITIES.register("thrown_spear",
            () -> EntityType.Builder.<ThrownSpearEntity>of(ThrownSpearEntity::new, MobCategory.MISC)
                    .sized(0.5F, 0.5F)
                    .clientTrackingRange(8)
                    .updateInterval(10)
                    .build(new ResourceLocation(ArkCraftMod.MODID, "thrown_spear").toString()));

    public static final RegistryObject<EntityType<ThrownBolaEntity>> THROWN_BOLA = ENTITIES.register("thrown_bola",
            () -> EntityType.Builder.<ThrownBolaEntity>of(ThrownBolaEntity::new, MobCategory.MISC)
                    .sized(0.45F, 0.45F)
                    .clientTrackingRange(8)
                    .updateInterval(10)
                    .build(new ResourceLocation(ArkCraftMod.MODID, "thrown_bola").toString()));

    public static final RegistryObject<EntityType<TranqArrowEntity>> TRANQ_ARROW = ENTITIES.register("tranq_arrow",
            () -> EntityType.Builder.<TranqArrowEntity>of(TranqArrowEntity::new, MobCategory.MISC)
                    .sized(0.5F, 0.5F)
                    .clientTrackingRange(8)
                    .updateInterval(20)
                    .build(new ResourceLocation(ArkCraftMod.MODID, "tranq_arrow").toString()));

    public static final RegistryObject<EntityType<TranqDartEntity>> TRANQ_DART = ENTITIES.register("tranq_dart",
            () -> EntityType.Builder.<TranqDartEntity>of(TranqDartEntity::new, MobCategory.MISC)
                    .sized(0.3F, 0.3F)
                    .clientTrackingRange(8)
                    .updateInterval(10)
                    .build(new ResourceLocation(ArkCraftMod.MODID, "tranq_dart").toString()));

    public static void registerAttributes(EntityAttributeCreationEvent event) {
        event.put(DODO.get(), DodoEntity.createAttributes().build());
        event.put(RAPTOR.get(), RaptorEntity.createAttributes().build());
        event.put(TRICERATOPS.get(), TriceratopsEntity.createAttributes().build());
        event.put(PTERANODON.get(), PteranodonEntity.createAttributes().build());
        event.put(TREX.get(), TRexEntity.createAttributes().build());
    }

    public static void registerSpawnPlacements(SpawnPlacementRegisterEvent event) {
        event.register(DODO.get(), SpawnPlacements.Type.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                PathfinderMob::checkMobSpawnRules, SpawnPlacementRegisterEvent.Operation.REPLACE);
        event.register(RAPTOR.get(), SpawnPlacements.Type.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                PathfinderMob::checkMobSpawnRules, SpawnPlacementRegisterEvent.Operation.REPLACE);
        event.register(TRICERATOPS.get(), SpawnPlacements.Type.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                PathfinderMob::checkMobSpawnRules, SpawnPlacementRegisterEvent.Operation.REPLACE);
        event.register(PTERANODON.get(), SpawnPlacements.Type.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                PathfinderMob::checkMobSpawnRules, SpawnPlacementRegisterEvent.Operation.REPLACE);
        event.register(TREX.get(), SpawnPlacements.Type.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                PathfinderMob::checkMobSpawnRules, SpawnPlacementRegisterEvent.Operation.REPLACE);
    }
}
