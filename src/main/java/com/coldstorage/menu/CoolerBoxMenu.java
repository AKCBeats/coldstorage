package com.coldstorage.menu;

import com.coldstorage.blockentity.CoolerBoxBlockEntity;
import com.coldstorage.registry.ModRegistry;
import com.coldstorage.util.ColdFuels;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.ItemStackHandler;
import net.minecraftforge.items.SlotItemHandler;

public class CoolerBoxMenu extends AbstractColdMenu {
    public static final int ICE_X = 9;
    public static final int ICE_Y = 20;

    /** Construtor do CLIENTE (o servidor sincroniza o conteudo depois). */
    public CoolerBoxMenu(int id, Inventory playerInv) {
        this(id, playerInv, new ItemStackHandler(CoolerBoxBlockEntity.SLOTS),
                new SimpleContainerData(CoolerBoxBlockEntity.DATA_COUNT), ContainerLevelAccess.NULL);
    }

    /** Construtor do SERVIDOR. */
    public CoolerBoxMenu(int id, Inventory playerInv, IItemHandler handler, ContainerData data,
                         ContainerLevelAccess access) {
        super(ModRegistry.COOLER_BOX_MENU.get(), id, data, access, CoolerBoxBlockEntity.SLOTS, CoolerBoxBlockEntity.STORAGE_ROWS, 36);
        addSlot(new IceSlot(handler, CoolerBoxBlockEntity.ICE_SLOT, ICE_X, ICE_Y));
        addStorageGrid(handler, 1);
        addPlayerSlots(playerInv);
    }

    /** Slot 0: so aceita itens da tag coldstorage:coolants (a tag e sincronizada com o cliente). */
    private static class IceSlot extends SlotItemHandler {
        IceSlot(IItemHandler handler, int index, int x, int y) {
            super(handler, index, x, y);
        }

        @Override
        public boolean mayPlace(ItemStack stack) {
            return ColdFuels.isCoolant(stack);
        }
    }

    /** Segundos de frio restantes (enviado como short sem sinal). */
    public int getColdSeconds() {
        return data.get(0) & 0xFFFF;
    }

    /** Preenchimento do tanque, 0..1000. */
    public int getFillPermille() {
        return data.get(1);
    }

    public boolean isCold() {
        return data.get(2) != 0;
    }

    @Override
    public boolean stillValid(Player player) {
        return stillValidFor(player, ModRegistry.COOLER_BOX.get());
    }
}
