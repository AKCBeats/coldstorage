package com.coldstorage.blockentity;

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
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.energy.IEnergyStorage;
import net.minecraftforge.items.ItemStackHandler;

import javax.annotation.Nullable;

/**
 * Geladeira: 27 slots. Enquanto consegue consumir FE a cada tick, fica gelada.
 * Compativel com qualquer mod que entregue Forge Energy (cabos, geradores, etc.).
 */
public class FridgeBlockEntity extends AbstractColdBlockEntity {
    public static final int SLOTS = 27;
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
                setChanged();
            }
        };
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, FridgeBlockEntity be) {
        boolean powered = be.energy.consume(ColdConfig.FRIDGE_FE_PER_TICK.get());
        be.applyCold(level, pos, state, powered);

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
