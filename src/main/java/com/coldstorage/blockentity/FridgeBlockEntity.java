package com.coldstorage.blockentity;

import com.coldstorage.block.AbstractColdBlock;
import com.coldstorage.config.ColdConfig;
import com.coldstorage.menu.FridgeMenu;
import com.coldstorage.registry.ModRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.energy.IEnergyStorage;
import net.minecraftforge.items.ItemStackHandler;

import javax.annotation.Nullable;

/**
 * Geladeira: 45 slots (5 linhas) e 2 blocos de altura. Inventario e energia ficam so na metade de baixo
 * (a de cima e um FridgePartBlockEntity que repassa as capabilities).
 * Enquanto consegue consumir FE a cada tick, fica gelada.
 * Compativel com qualquer mod que entregue Forge Energy (cabos, geradores, etc.).
 */
public class FridgeBlockEntity extends AbstractColdBlockEntity {
    public static final int STORAGE_ROWS = 5;
    public static final int SLOTS = STORAGE_ROWS * 9; // 45
    public static final int DATA_COUNT = 5;

    private FridgeEnergy energy; // nao-final de proposito: lido pelo ContainerData anonimo acima do construtor
    private LazyOptional<IEnergyStorage> energyCap;
    private int lastSavedEnergy = -1;

    public final ContainerData data = new ContainerData() {
        @Override
        public int get(int index) {
            // short no pacote: energia e capacidade divididas em 16 bits baixos/altos.
            return switch (index) {
                case 0 -> energy.getEnergyStored() & 0xFFFF;
                case 1 -> energy.getEnergyStored() >>> 16;
                case 2 -> energy.getMaxEnergyStored() & 0xFFFF;
                case 3 -> energy.getMaxEnergyStored() >>> 16;
                case 4 -> cold ? 1 : 0;
                default -> 0;
            };
        }

        @Override
        public void set(int index, int value) {
        }

        @Override
        public int getCount() {
            return DATA_COUNT;
        }
    };

    public FridgeBlockEntity(BlockPos pos, BlockState state) {
        super(ModRegistry.FRIDGE_BE.get(), pos, state);
        this.energy = new FridgeEnergy(ColdConfig.FRIDGE_CAPACITY.get(), ColdConfig.FRIDGE_MAX_RECEIVE.get());
        this.energyCap = LazyOptional.of(() -> energy);
    }

    @Override
    protected ItemStackHandler createHandler() {
        return new ItemStackHandler(SLOTS) {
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
        return ColdConfig.hideChance(ColdConfig.FRIDGE_EFFICIENCY_PERCENT.get());
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, FridgeBlockEntity be) {
        be.dropOverflow(level, pos);

        boolean powered = be.energy.consume(ColdConfig.FRIDGE_FE_PER_TICK.get());
        be.applyCold(level, pos, state, powered);

        // A metade de cima tambem precisa trocar a textura da frente (acesa/apagada).
        BlockPos upperPos = pos.above();
        BlockState upper = level.getBlockState(upperPos);
        if (upper.is(state.getBlock()) && upper.hasProperty(AbstractColdBlock.ACTIVE)
                && upper.getValue(AbstractColdBlock.ACTIVE) != powered) {
            level.setBlock(upperPos, upper.setValue(AbstractColdBlock.ACTIVE, powered), Block.UPDATE_CLIENTS);
        }

        // Salva a energia no maximo 1x por segundo, e so se mudou.
        if (level.getGameTime() % 20 == 0 && be.energy.getEnergyStored() != be.lastSavedEnergy) {
            be.lastSavedEnergy = be.energy.getEnergyStored();
            be.setChanged();
        }
    }

    @Override
    public <T> LazyOptional<T> getCapability(Capability<T> cap, @Nullable Direction side) {
        if (cap == ForgeCapabilities.ENERGY) {
            return energyCap.cast();
        }
        return super.getCapability(cap, side);
    }

    @Override
    public void invalidateCaps() {
        super.invalidateCaps();
        energyCap.invalidate();
    }

    @Override
    public void reviveCaps() {
        super.reviveCaps();
        energyCap = LazyOptional.of(() -> energy);
    }

    @Override
    public Component getDisplayName() {
        return Component.translatable("block.coldstorage.fridge");
    }

    @Nullable
    @Override
    public AbstractContainerMenu createMenu(int id, Inventory inventory, Player player) {
        return new FridgeMenu(id, inventory, items, data, ContainerLevelAccess.create(level, worldPosition));
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        tag.putInt("Energy", energy.getEnergyStored());
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        energy.setEnergy(tag.getInt("Energy"));
    }
}
