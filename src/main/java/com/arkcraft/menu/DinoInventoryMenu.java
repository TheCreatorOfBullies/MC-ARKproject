package com.arkcraft.menu;

import com.arkcraft.entity.ArkDinoBase;
import com.arkcraft.item.DinoSaddleItem;
import com.arkcraft.registry.ModMenus;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

public class DinoInventoryMenu extends AbstractContainerMenu {
    private final Container dinoContainer;
    @Nullable
    private final ArkDinoBase dino;
    private final ContainerData data;

    public static DinoInventoryMenu fromNetwork(int containerId, Inventory playerInventory, FriendlyByteBuf buf) {
        int entityId = buf.readInt();
        Entity entity = playerInventory.player.level().getEntity(entityId);
        ArkDinoBase target = entity instanceof ArkDinoBase d ? d : null;
        return new DinoInventoryMenu(containerId, playerInventory, target,
                new SimpleContainer(ArkDinoBase.INV_SIZE), new SimpleContainerData(2));
    }

    public DinoInventoryMenu(int containerId, Inventory playerInventory, ArkDinoBase dino) {
        this(containerId, playerInventory, dino, dino.getDinoInventory(), new ContainerData() {
            @Override
            public int get(int index) {
                return switch (index) {
                    case 0 -> dino.getDinoStatPoints();
                    case 1 -> Math.round(dino.getCurrentCargoWeight());
                    default -> 0;
                };
            }

            @Override
            public void set(int index, int value) {}

            @Override
            public int getCount() {
                return 2;
            }
        });
    }

    private DinoInventoryMenu(int containerId, Inventory playerInventory, @Nullable ArkDinoBase dino,
                              Container container, ContainerData data) {
        super(ModMenus.DINO_INVENTORY.get(), containerId);
        this.dino = dino;
        this.dinoContainer = container;
        this.data = data;

        // Slot 0: Dinosaur Saddle Slot (x=14, y=26)
        this.addSlot(new Slot(this.dinoContainer, 0, 14, 26) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                if (!(stack.getItem() instanceof DinoSaddleItem saddle)) return false;
                return dino == null || saddle.getDinoSpeciesId().equals(dino.getSpeciesId());
            }

            @Override
            public int getMaxStackSize() {
                return 1;
            }
        });

        // Slots 1..12: Dino Cargo & Taming Food (2 rows x 6 cols starting at x=62, y=26)
        int idx = 1;
        for (int row = 0; row < 2; row++) {
            for (int col = 0; col < 6; col++) {
                this.addSlot(new Slot(this.dinoContainer, idx++, 62 + col * 18, 26 + row * 18));
            }
        }

        // Player Inventory (3 rows x 9 cols at x=8, y=118)
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                this.addSlot(new Slot(playerInventory, col + row * 9 + 9, 8 + col * 18, 118 + row * 18));
            }
        }

        // Player Hotbar (1 row x 9 cols at x=8, y=176)
        for (int col = 0; col < 9; col++) {
            this.addSlot(new Slot(playerInventory, col, 8 + col * 18, 176));
        }

        this.addDataSlots(this.data);
    }

    @Nullable
    public ArkDinoBase getDino() {
        return dino;
    }

    public int getSyncedStatPoints() {
        return data.get(0);
    }

    public int getSyncedCargoWeight() {
        return data.get(1);
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        ItemStack result = ItemStack.EMPTY;
        Slot slot = this.slots.get(index);
        if (slot != null && slot.hasItem()) {
            ItemStack raw = slot.getItem();
            result = raw.copy();
            if (index < ArkDinoBase.INV_SIZE) {
                if (!this.moveItemStackTo(raw, ArkDinoBase.INV_SIZE, this.slots.size(), true)) {
                    return ItemStack.EMPTY;
                }
            } else {
                if (this.slots.get(0).mayPlace(raw) && !this.slots.get(0).hasItem()) {
                    if (!this.moveItemStackTo(raw, 0, 1, false)) {
                        return ItemStack.EMPTY;
                    }
                } else if (!this.moveItemStackTo(raw, 1, ArkDinoBase.INV_SIZE, false)) {
                    return ItemStack.EMPTY;
                }
            }
            if (raw.isEmpty()) {
                slot.setByPlayer(ItemStack.EMPTY);
            } else {
                slot.setChanged();
            }
        }
        return result;
    }

    @Override
    public boolean stillValid(Player player) {
        return dino == null || (dino.isAlive() && player.distanceToSqr(dino) <= 81.0D);
    }
}
