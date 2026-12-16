package com.coldstorage.menu;

import com.coldstorage.blockentity.WaterClimatizerBlockEntity;
import com.coldstorage.registry.ModRegistry;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.ItemStackHandler;
import net.minecraftforge.items.SlotItemHandler;

/** GUI do climatizador a agua: nivel do tanque, tempo restante e slots de balde (entrada e saida). */
public class WaterClimatizerMenu extends AbstractColdMenu {
    public static final int TOP_HEIGHT = 72;
    public static final int INPUT_X = 8;
    public static final int OUTPUT_X = 44;
    public static final int SLOTS_Y = 72;

    /** Construtor do CLIENTE. */
    public WaterClimatizerMenu(int id, Inventory playerInv) {
        this(id, playerInv, new ItemStackHandler(2),
                new SimpleContainerData(WaterClimatizerBlockEntity.DATA_COUNT), ContainerLevelAccess.NULL);
    }

    /** Construtor do SERVIDOR. */
    public WaterClimatizerMenu(int id, Inventory playerInv, IItemHandler buckets, ContainerData data,
                               ContainerLevelAccess access) {
        super(ModRegistry.WATER_CLIMATIZER_MENU.get(), id, data, access, 2, 0, TOP_HEIGHT);
        addSlot(new InputSlot(buckets, WaterClimatizerBlockEntity.INPUT_SLOT, INPUT_X, SLOTS_Y));
        addSlot(new OutputSlot(buckets, WaterClimatizerBlockEntity.OUTPUT_SLOT, OUTPUT_X, SLOTS_Y));
        addPlayerSlots(playerInv);
    }

    /** Entrada: balde de agua (ou qualquer item que contenha agua). */
    private static class InputSlot extends SlotItemHandler {
        InputSlot(IItemHandler handler, int index, int x, int y) {
            super(handler, index, x, y);
        }

        @Override
        public boolean mayPlace(ItemStack stack) {
            return WaterClimatizerBlockEntity.isWaterContainer(stack);
        }
    }

    /** Saida: so retirada. */
    private static class OutputSlot extends SlotItemHandler {
        OutputSlot(IItemHandler handler, int index, int x, int y) {
            super(handler, index, x, y);
        }

        @Override
        public boolean mayPlace(ItemStack stack) {
            return false;
        }
    }

    public int getWater() {
        return (data.get(0) & 0xFFFF) | ((data.get(1) & 0xFFFF) << 16);
    }

    public int getCapacity() {
        return (data.get(2) & 0xFFFF) | ((data.get(3) & 0xFFFF) << 16);
    }

    public boolean isRunning() {
        return data.get(4) != 0;
    }

    public int getRemainingSeconds() {
        return data.get(5) & 0xFFFF;
    }

    public int getMbPerSecond() {
        return data.get(6);
    }

    @Override
    public boolean stillValid(Player player) {
        return stillValidFor(player, ModRegistry.WATER_CLIMATIZER.get());
    }
}
