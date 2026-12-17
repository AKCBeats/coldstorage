package com.coldstorage.blockentity;

import com.coldstorage.block.AbstractConduitBlock;
import com.coldstorage.registry.ModRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.capability.IFluidHandler;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import java.util.EnumMap;
import java.util.Map;

/**
 * Passagem de fluido: aceita fluido por uma face e o entrega ao bloco da face OPOSTA.
 * So permite ENTRADA (nao da para tirar fluido por aqui).
 */
public class FluidConduitBlockEntity extends BlockEntity {
    private static int depth = 0;

    private final Map<Direction, LazyOptional<IFluidHandler>> caps = new EnumMap<>(Direction.class);

    public FluidConduitBlockEntity(BlockPos pos, BlockState state) {
        super(ModRegistry.FLUID_CONDUIT_BE.get(), pos, state);
    }

    /** So as duas faces do eixo da passagem ("frente" e "tras") conectam; as outras sao parede comum. */
    private boolean isAxisSide(Direction side) {
        BlockState state = getBlockState();
        return !state.hasProperty(AbstractConduitBlock.AXIS) || side.getAxis() == state.getValue(AbstractConduitBlock.AXIS);
    }

    @Override
    public <T> LazyOptional<T> getCapability(Capability<T> cap, @Nullable Direction side) {
        if (cap == ForgeCapabilities.FLUID_HANDLER && side != null && isAxisSide(side)) {
            return caps.computeIfAbsent(side, d -> LazyOptional.<IFluidHandler>of(() -> new Proxy(d))).cast();
        }
        return super.getCapability(cap, side);
    }

    @Override
    public void invalidateCaps() {
        super.invalidateCaps();
        caps.values().forEach(LazyOptional::invalidate);
        caps.clear();
    }

    private final class Proxy implements IFluidHandler {
        private final Direction side;

        Proxy(Direction side) {
            this.side = side;
        }

        @Nullable
        private IFluidHandler target() {
            Level lvl = getLevel();
            if (lvl == null) return null;
            BlockEntity be = lvl.getBlockEntity(getBlockPos().relative(side.getOpposite()));
            if (be == null) return null;
            return be.getCapability(ForgeCapabilities.FLUID_HANDLER, side).orElse(null);
        }

        @Override
        public int getTanks() {
            IFluidHandler t = target();
            return t == null ? 0 : t.getTanks();
        }

        @Nonnull
        @Override
        public FluidStack getFluidInTank(int tank) {
            IFluidHandler t = target();
            return t == null ? FluidStack.EMPTY : t.getFluidInTank(tank);
        }

        @Override
        public int getTankCapacity(int tank) {
            IFluidHandler t = target();
            return t == null ? 0 : t.getTankCapacity(tank);
        }

        @Override
        public boolean isFluidValid(int tank, @Nonnull FluidStack stack) {
            IFluidHandler t = target();
            return t != null && t.isFluidValid(tank, stack);
        }

        @Override
        public int fill(FluidStack resource, FluidAction action) {
            if (depth > 8) return 0;
            IFluidHandler t = target();
            if (t == null) return 0;
            depth++;
            try {
                return t.fill(resource, action);
            } finally {
                depth--;
            }
        }

        @Nonnull
        @Override
        public FluidStack drain(FluidStack resource, FluidAction action) {
            return FluidStack.EMPTY;
        }

        @Nonnull
        @Override
        public FluidStack drain(int maxDrain, FluidAction action) {
            return FluidStack.EMPTY;
        }
    }
}
