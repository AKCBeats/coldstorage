package com.coldstorage.blockentity;

import com.coldstorage.config.ColdConfig;
import com.coldstorage.menu.CoolerBoxMenu;
import com.coldstorage.registry.ModRegistry;
import com.coldstorage.util.ColdFuels;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.items.ItemStackHandler;

import javax.annotation.Nullable;

/**
 * Cooler box: slot 0 = gelo, slots 1..18 = armazenamento (2 linhas).
 * O gelo "derrete" para um tanque interno de frio (em ticks) que e consumido 1 por tick.
 * Enquanto o tanque tem frio, o bloco esta gelado e o Spoiled nao mexe nos itens.
 */
public class CoolerBoxBlockEntity extends AbstractColdBlockEntity {
    public static final int ICE_SLOT = 0;
    public static final int STORAGE_ROWS = 2;
    public static final int SLOTS = 1 + STORAGE_ROWS * 9; // 1 gelo + 18 armazenamento = 19
    public static final int DATA_COUNT = 3;

    /** Frio restante, em ticks. */
    private int coolant;
    /** Frio total do ultimo gelo derretido (so serve para desenhar a barra). */
    private int coolantMax;

    public final ContainerData data = new ContainerData() {
        @Override
        public int get(int index) {
            return switch (index) {
                // ContainerData e enviado como short: mandamos SEGUNDOS (max 65535 = ~18h) e permille.
                case 0 -> Math.min(65535, coolant / 20);
                case 1 -> coolantMax > 0 ? (int) (coolant * 1000L / coolantMax) : 0;
                case 2 -> cold ? 1 : 0;
                default -> 0;
            };
        }

        @Override
        public void set(int index, int value) {
            // somente leitura (servidor -> cliente)
        }

        @Override
        public int getCount() {
            return DATA_COUNT;
        }
    };

    public CoolerBoxBlockEntity(BlockPos pos, BlockState state) {
        super(ModRegistry.COOLER_BOX_BE.get(), pos, state);
    }

    @Override
    protected ItemStackHandler createHandler() {
        return new ItemStackHandler(SLOTS) {
            @Override
            public boolean isItemValid(int slot, ItemStack stack) {
                return slot != ICE_SLOT || ColdFuels.isCoolant(stack);
            }

            @Override
            protected void onContentsChanged(int slot) {
                markDirty();
            }
        };
    }

    @Override
    protected int slotCount() {
        return SLOTS;
    }

    @Override
    protected double hideChance() {
        return ColdConfig.hideChance(ColdConfig.COOLER_BOX_EFFICIENCY_PERCENT.get());
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, CoolerBoxBlockEntity be) {
        be.dropOverflow(level, pos);

        // 1) Se o tanque esgotou, derrete 1 gelo do slot (antes de decidir se esta frio,
        //    para nao haver um tick "quente" entre um gelo e o proximo).
        if (be.coolant <= 0) {
            ItemStack ice = be.items.getStackInSlot(ICE_SLOT);
            int value = ColdFuels.ticksFor(ice);
            if (value > 0) {
                be.items.extractItem(ICE_SLOT, 1, false); // dispara onContentsChanged
                be.coolant = value;
                be.coolantMax = value;
                be.setChanged();
            }
        }

        // 2) Frio ativo? Consome 1 tick de frio.
        boolean nowCold = be.coolant > 0;
        if (nowCold) {
            be.coolant--;
            if (level.getGameTime() % 100 == 0) {
                be.setChanged(); // salva de vez em quando, sem marcar o chunk sujo todo tick
            }
        }
        be.applyCold(level, pos, state, nowCold);
    }

    @Override
    public Component getDisplayName() {
        return Component.translatable("block.coldstorage.cooler_box");
    }

    @Nullable
    @Override
    public AbstractContainerMenu createMenu(int id, Inventory inventory, Player player) {
        return new CoolerBoxMenu(id, inventory, items, data, ContainerLevelAccess.create(level, worldPosition));
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        tag.putInt("Coolant", coolant);
        tag.putInt("CoolantMax", coolantMax);
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        coolant = tag.getInt("Coolant");
        coolantMax = tag.getInt("CoolantMax");
    }
}
