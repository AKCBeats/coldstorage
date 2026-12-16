package com.coldstorage.menu;

import com.coldstorage.blockentity.EnergyClimatizerBlockEntity;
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

/** GUI do climatizador eletrico: barra de energia, tempo restante e 3 slots de melhoria de eficiencia. */
public class EnergyClimatizerMenu extends AbstractColdMenu {
    public static final int TOP_HEIGHT = 72;
    public static final int UPGRADE_X = 8;
    public static final int UPGRADE_Y = 72;

    /** Construtor do CLIENTE. */
    public EnergyClimatizerMenu(int id, Inventory playerInv) {
        this(id, playerInv, new ItemStackHandler(EnergyClimatizerBlockEntity.UPGRADE_SLOTS),
                new SimpleContainerData(EnergyClimatizerBlockEntity.DATA_COUNT), ContainerLevelAccess.NULL);
    }

    /** Construtor do SERVIDOR. */
    public EnergyClimatizerMenu(int id, Inventory playerInv, IItemHandler upgrades, ContainerData data,
                                ContainerLevelAccess access) {
        super(ModRegistry.ENERGY_CLIMATIZER_MENU.get(), id, data, access,
                EnergyClimatizerBlockEntity.UPGRADE_SLOTS, 0, TOP_HEIGHT);
        for (int i = 0; i < EnergyClimatizerBlockEntity.UPGRADE_SLOTS; i++) {
            addSlot(new UpgradeSlot(upgrades, i, UPGRADE_X + i * 18, UPGRADE_Y));
        }
        addPlayerSlots(playerInv);
    }

    /** Aceita so a melhoria de eficiencia (1 por slot). */
    private static class UpgradeSlot extends SlotItemHandler {
        UpgradeSlot(IItemHandler handler, int index, int x, int y) {
            super(handler, index, x, y);
        }

        @Override
        public boolean mayPlace(ItemStack stack) {
            return stack.is(ModRegistry.EFFICIENCY_UPGRADE.get());
        }

        @Override
        public int getMaxStackSize() {
            return 1;
        }
    }

    public int getEnergy() {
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

    public int getFePerTick() {
        return data.get(6);
    }

    @Override
    public boolean stillValid(Player player) {
        return stillValidFor(player, ModRegistry.ENERGY_CLIMATIZER.get());
    }
}
