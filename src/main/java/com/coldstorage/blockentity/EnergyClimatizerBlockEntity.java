package com.coldstorage.blockentity;

import com.coldstorage.config.ColdConfig;
import com.coldstorage.registry.ModRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.energy.IEnergyStorage;

import javax.annotation.Nullable;

/** Climatizador eletrico: gasta FE a cada tick. Deixa a comida 3x mais lenta (padrao) nas estantes da sala. */
public class EnergyClimatizerBlockEntity extends AbstractClimatizerBlockEntity {
    private final FridgeEnergy energy;
    private LazyOptional<IEnergyStorage> energyCap;

    public EnergyClimatizerBlockEntity(BlockPos pos, BlockState state) {
        super(ModRegistry.ENERGY_CLIMATIZER_BE.get(), pos, state);
        this.energy = new FridgeEnergy(ColdConfig.ENERGY_CLIMATIZER_CAPACITY.get(),
                ColdConfig.ENERGY_CLIMATIZER_MAX_RECEIVE.get());
        this.energyCap = LazyOptional.of(() -> energy);
    }

    @Override
    public double getFactor() {
        return ColdConfig.ENERGY_CLIMATIZER_FACTOR.get();
    }

    @Override
    protected boolean tickLogic() {
        return energy.consume(ColdConfig.ENERGY_CLIMATIZER_FE_PER_TICK.get());
    }

    @Override
    public Component statusMessage() {
        return Component.translatable("message.coldstorage.climatizer.energy",
                energy.getEnergyStored(), energy.getMaxEnergyStored(), runningText());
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
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        energy.setEnergy(tag.getInt("Energy"));
    }
}
