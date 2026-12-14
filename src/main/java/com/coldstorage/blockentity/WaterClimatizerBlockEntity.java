package com.coldstorage.blockentity;

import com.coldstorage.config.ColdConfig;
import com.coldstorage.registry.ModRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluids;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.fluids.capability.IFluidHandler;
import net.minecraftforge.fluids.capability.templates.FluidTank;

import javax.annotation.Nullable;

/** Climatizador a agua: gasta agua do tanque. Deixa a comida 2x mais lenta (padrao) nas estantes da sala. */
public class WaterClimatizerBlockEntity extends AbstractClimatizerBlockEntity {
    private final FluidTank tank;
    private LazyOptional<IFluidHandler> tankCap;
    private int drainCounter;

    public WaterClimatizerBlockEntity(BlockPos pos, BlockState state) {
        super(ModRegistry.WATER_CLIMATIZER_BE.get(), pos, state);
        this.tank = new FluidTank(ColdConfig.WATER_CLIMATIZER_CAPACITY.get(),
                stack -> stack.getFluid() == Fluids.WATER) {
            @Override
            protected void onContentsChanged() {
                markDirty();
            }
        };
        this.tankCap = LazyOptional.of(() -> tank);
    }

    @Override
    public double getFactor() {
        return ColdConfig.WATER_CLIMATIZER_FACTOR.get();
    }

    @Override
    protected boolean tickLogic() {
        if (tank.getFluidAmount() <= 0) {
            drainCounter = 0;
            return false;
        }
        // gasta 1 mB a cada "ticksPerMb" ticks (aproximadamente mB/s da config)
        int ticksPerMb = Math.max(1, 20 / ColdConfig.WATER_CLIMATIZER_MB_PER_SECOND.get());
        if (++drainCounter >= ticksPerMb) {
            drainCounter = 0;
            tank.drain(1, IFluidHandler.FluidAction.EXECUTE);
        }
        return true;
    }

    @Override
    public Component statusMessage() {
        return Component.translatable("message.coldstorage.climatizer.water",
                tank.getFluidAmount(), tank.getCapacity(), runningText());
    }

    @Override
    public <T> LazyOptional<T> getCapability(Capability<T> cap, @Nullable Direction side) {
        if (cap == ForgeCapabilities.FLUID_HANDLER) {
            return tankCap.cast();
        }
        return super.getCapability(cap, side);
    }

    @Override
    public void invalidateCaps() {
        super.invalidateCaps();
        tankCap.invalidate();
    }

    @Override
    public void reviveCaps() {
        super.reviveCaps();
        tankCap = LazyOptional.of(() -> tank);
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        tank.writeToNBT(tag);
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        tank.readFromNBT(tag);
    }
}
