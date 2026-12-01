package com.arkcraft.survivor;

import com.arkcraft.ArkCraftMod;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.CapabilityManager;
import net.minecraftforge.common.capabilities.CapabilityToken;
import net.minecraftforge.common.capabilities.ICapabilitySerializable;
import net.minecraftforge.common.capabilities.RegisterCapabilitiesEvent;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.event.AttachCapabilitiesEvent;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Optional;

public class SurvivorCapability {
    public static final Capability<SurvivorData> INSTANCE = CapabilityManager.get(new CapabilityToken<>() {});
    public static final ResourceLocation KEY = new ResourceLocation(ArkCraftMod.MODID, "survivor_data");

    public static Optional<SurvivorData> get(Player player) {
        if (player == null) return Optional.empty();
        return player.getCapability(INSTANCE).resolve();
    }

    public static void register(RegisterCapabilitiesEvent event) {
        event.register(SurvivorData.class);
    }

    public static void attach(AttachCapabilitiesEvent<Entity> event) {
        if (event.getObject() instanceof Player) {
            Provider provider = new Provider();
            event.addCapability(KEY, provider);
            event.addListener(provider::invalidate);
        }
    }

    public static class Provider implements ICapabilitySerializable<CompoundTag> {
        private final SurvivorData backend = new SurvivorData();
        private final LazyOptional<SurvivorData> optional = LazyOptional.of(() -> backend);

        @Override
        public @NotNull <T> LazyOptional<T> getCapability(@NotNull Capability<T> cap, @Nullable Direction side) {
            return INSTANCE.orEmpty(cap, optional);
        }

        @Override
        public CompoundTag serializeNBT() {
            return backend.saveNBT();
        }

        @Override
        public void deserializeNBT(CompoundTag nbt) {
            backend.loadNBT(nbt);
        }

        public void invalidate() {
            optional.invalidate();
        }
    }
}
