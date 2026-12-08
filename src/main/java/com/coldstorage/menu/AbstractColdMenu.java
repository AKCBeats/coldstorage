package com.coldstorage.menu;

import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.SlotItemHandler;

import javax.annotation.Nullable;

/**
 * Layout comum (largura 176): faixa de 36 px no topo (gelo/barra/energia), "rows" linhas de
 * armazenamento, depois o inventario do jogador. A altura da janela depende de "rows".
 * Os slots do bloco vem primeiro (indices 0..containerSlots-1).
 */
public abstract class AbstractColdMenu extends AbstractContainerMenu {
    public static final int STORAGE_X = 8;
    public static final int STORAGE_Y = 54;

    protected final ContainerLevelAccess access;
    protected final ContainerData data;
    protected final int containerSlots;
    protected final int rows;

    protected AbstractColdMenu(@Nullable MenuType<?> type, int id, ContainerData data,
                               ContainerLevelAccess access, int containerSlots, int rows) {
        super(type, id);
        this.access = access;
        this.data = data;
        this.containerSlots = containerSlots;
        this.rows = rows;
        addDataSlots(data);
    }

    public static int playerInvY(int rows) {
        return STORAGE_Y + rows * 18 + 13;
    }

    public static int imageHeightFor(int rows) {
        return playerInvY(rows) + 58 + 25; // +58 = hotbar, +25 = margem inferior
    }

    public int getPlayerInvY() {
        return playerInvY(rows);
    }

    public int getImageHeight() {
        return imageHeightFor(rows);
    }

    /** Chamado pela subclasse depois de adicionar os slots especiais (ex.: gelo). */
    protected void addStorageGrid(IItemHandler handler, int firstIndex) {
        for (int row = 0; row < rows; row++) {
            for (int col = 0; col < 9; col++) {
                addSlot(new SlotItemHandler(handler, firstIndex + col + row * 9,
                        STORAGE_X + col * 18, STORAGE_Y + row * 18));
            }
        }
    }

    protected void addPlayerSlots(Inventory playerInv) {
        int invY = playerInvY(rows);
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                addSlot(new Slot(playerInv, col + row * 9 + 9, 8 + col * 18, invY + row * 18));
            }
        }
        for (int col = 0; col < 9; col++) {
            addSlot(new Slot(playerInv, col, 8 + col * 18, invY + 58));
        }
    }

    protected boolean stillValidFor(Player player, Block block) {
        return stillValid(access, player, block);
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        ItemStack result = ItemStack.EMPTY;
        Slot slot = slots.get(index);
        if (slot != null && slot.hasItem()) {
            ItemStack stack = slot.getItem();
            result = stack.copy();

            if (index < containerSlots) {
                // bloco -> jogador
                if (!moveItemStackTo(stack, containerSlots, slots.size(), true)) {
                    return ItemStack.EMPTY;
                }
            } else {
                // jogador -> bloco (o slot de gelo recusa o que nao for gelo; mayPlace cuida disso)
                if (!moveItemStackTo(stack, 0, containerSlots, false)) {
                    return ItemStack.EMPTY;
                }
            }

            if (stack.isEmpty()) {
                slot.setByPlayer(ItemStack.EMPTY);
            } else {
                slot.setChanged();
            }
            if (stack.getCount() == result.getCount()) {
                return ItemStack.EMPTY;
            }
            slot.onTake(player, stack);
        }
        return result;
    }
}
