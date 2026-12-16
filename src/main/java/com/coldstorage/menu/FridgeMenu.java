package com.coldstorage.menu;

import com.coldstorage.blockentity.FridgeBlockEntity;
import com.coldstorage.registry.ModRegistry;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.ItemStackHandler;

public class FridgeMenu extends AbstractColdMenu {

    /** Construtor do CLIENTE. */
    public FridgeMenu(int id, Inventory playerInv) {
        this(id, playerInv, new ItemStackHandler(FridgeBlockEntity.SLOTS),
                new SimpleContainerData(FridgeBlockEntity.DATA_COUNT), ContainerLevelAccess.NULL);
    }

    /** Construtor do SERVIDOR. */
    public FridgeMenu(int id, Inventory playerInv, IItemHandler handler, ContainerData data,
                      ContainerLevelAccess access) {
        super(ModRegistry.FRIDGE_MENU.get(), id, data, access, FridgeBlockEntity.SLOTS, FridgeBlockEntity.STORAGE_ROWS, 36);
        addStorageGrid(handler, 0);
        addPlayerSlots(playerInv);
    }

    /** FE armazenados (reconstruido de duas metades de 16 bits). */
    public int getEnergy() {
        return (data.get(0) & 0xFFFF) | ((data.get(1) & 0xFFFF) << 16);
    }

    public int getCapacity() {
        return (data.get(2) & 0xFFFF) | ((data.get(3) & 0xFFFF) << 16);
    }

    public boolean isCold() {
        return data.get(4) != 0;
    }

    @Override
    public boolean stillValid(Player player) {
        return stillValidFor(player, ModRegistry.FRIDGE.get());
    }
}
