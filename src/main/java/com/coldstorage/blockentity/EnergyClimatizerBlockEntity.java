package com.coldstorage.blockentity;

import com.coldstorage.config.ColdConfig;
import com.coldstorage.menu.EnergyClimatizerMenu;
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
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.energy.IEnergyStorage;
import net.minecraftforge.items.ItemStackHandler;

import javax.annotation.Nullable;

/**
 * Climatizador eletrico: gasta FE a cada tick (padrao: 3x mais lento nas estantes da sala).
 * Tem 3 slots de "melhoria de eficiencia", cada uma reduz o consumo (config).
 */
public class EnergyClimatizerBlockEntity extends AbstractClimatizerBlockEntity {
    public static final int UPGRADE_SLOTS = 3;
    public static final int DATA_COUNT = 7;

    private FridgeEnergy energy; // nao-final de proposito: lido pelo ContainerData anonimo
    private LazyOptional<IEnergyStorage> energyCap;

    private final ItemStackHandler upgrades = new ItemStackHandler(UPGRADE_SLOTS) {
        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            return stack.is(ModRegistry.EFFICIENCY_UPGRADE.get());
        }

        @Override
        public int getSlotLimit(int slot) {
            return 1;
        }

        @Override
        protected void onContentsChanged(int slot) {
            markDirty();
        }
    };

    public final ContainerData data = new ContainerData() {
        @Override
        public int get(int index) {
            // ContainerData viaja como short: energia/capacidade em duas metades de 16 bits
            return switch (index) {
                case 0 -> energy.getEnergyStored() & 0xFFFF;
                case 1 -> energy.getEnergyStored() >>> 16;
                case 2 -> energy.getMaxEnergyStored() & 0xFFFF;
                case 3 -> energy.getMaxEnergyStored() >>> 16;
                case 4 -> running ? 1 : 0;
                case 5 -> (int) Math.min(65535L, remainingTicks() / 20L);
                case 6 -> Math.min(32767, effectiveFePerTick());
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

    public EnergyClimatizerBlockEntity(BlockPos pos, BlockState state) {
        super(ModRegistry.ENERGY_CLIMATIZER_BE.get(), pos, state);
        this.energy = new FridgeEnergy(ColdConfig.ENERGY_CLIMATIZER_CAPACITY.get(),
                ColdConfig.ENERGY_CLIMATIZER_MAX_RECEIVE.get());
        this.energyCap = LazyOptional.of(() -> energy);
    }

    /** Consumo por tick ja considerando as melhorias instaladas (minimo 1 FE/tick). */
    public int effectiveFePerTick() {
        int count = 0;
        for (int i = 0; i < upgrades.getSlots(); i++) {
            if (!upgrades.getStackInSlot(i).isEmpty()) count++;
        }
        double reduction = Math.min(0.9D, count * ColdConfig.ENERGY_UPGRADE_REDUCTION_PERCENT.get() / 100.0D);
        return Math.max(1, (int) Math.round(ColdConfig.ENERGY_CLIMATIZER_FE_PER_TICK.get() * (1.0D - reduction)));
    }

    @Override
    public double getFactor() {
        return ColdConfig.ENERGY_CLIMATIZER_FACTOR.get();
    }

    @Override
    public long remainingTicks() {
        return energy.getEnergyStored() / effectiveFePerTick();
    }

    @Override
    protected boolean tickLogic() {
        return energy.consume(effectiveFePerTick());
    }

    @Override
    public void dropContents(Level level, BlockPos pos) {
        dropAll(level, pos, upgrades);
    }

    @Override
    public Component getDisplayName() {
        return Component.translatable("block.coldstorage.climatizer_energy");
    }

    @Nullable
    @Override
    public AbstractContainerMenu createMenu(int id, Inventory inventory, Player player) {
        return new EnergyClimatizerMenu(id, inventory, upgrades, data, ContainerLevelAccess.create(level, worldPosition));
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
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        tag.putInt("Energy", energy.getEnergyStored());
        tag.put("Upgrades", upgrades.serializeNBT());
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        energy.setEnergy(tag.getInt("Energy"));
        upgrades.deserializeNBT(tag.getCompound("Upgrades"));
    }
}
