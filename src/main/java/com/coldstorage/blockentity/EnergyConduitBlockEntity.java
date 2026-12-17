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
import net.minecraftforge.energy.IEnergyStorage;

import javax.annotation.Nullable;
import java.util.EnumMap;
import java.util.Map;

/**
 * Passagem de energia: nao guarda nada. A energia que entra por uma face e entregue imediatamente
 * ao bloco da face OPOSTA (cabos de outros mods ligam nela como em qualquer bloco com Forge Energy).
 */
public class EnergyConduitBlockEntity extends BlockEntity {
    private static int depth = 0; // trava contra lacos de repasse (conduto -> conduto -> ...)

    private final Map<Direction, LazyOptional<IEnergyStorage>> caps = new EnumMap<>(Direction.class);

    public EnergyConduitBlockEntity(BlockPos pos, BlockState state) {
        super(ModRegistry.ENERGY_CONDUIT_BE.get(), pos, state);
    }

    /** So as duas faces do eixo da passagem ("frente" e "tras") conectam; as outras sao parede comum. */
    private boolean isAxisSide(Direction side) {
        BlockState state = getBlockState();
        return !state.hasProperty(AbstractConduitBlock.AXIS) || side.getAxis() == state.getValue(AbstractConduitBlock.AXIS);
    }

    @Override
    public <T> LazyOptional<T> getCapability(Capability<T> cap, @Nullable Direction side) {
        if (cap == ForgeCapabilities.ENERGY && side != null && isAxisSide(side)) {
            return caps.computeIfAbsent(side, d -> LazyOptional.<IEnergyStorage>of(() -> new Proxy(d))).cast();
        }
        return super.getCapability(cap, side);
    }

    @Override
    public void invalidateCaps() {
        super.invalidateCaps();
        caps.values().forEach(LazyOptional::invalidate);
        caps.clear();
    }

    /** Armazenamento "transparente": toda chamada vai direto para o bloco do outro lado. */
    private final class Proxy implements IEnergyStorage {
        private final Direction side; // face por onde a energia ENTRA

        Proxy(Direction side) {
            this.side = side;
        }

        @Nullable
        private IEnergyStorage target() {
            Level lvl = getLevel();
            if (lvl == null) return null;
            BlockEntity be = lvl.getBlockEntity(getBlockPos().relative(side.getOpposite()));
            if (be == null) return null;
            // a face do vizinho que encosta em nos e "side"
            return be.getCapability(ForgeCapabilities.ENERGY, side).orElse(null);
        }

        @Override
        public int receiveEnergy(int maxReceive, boolean simulate) {
            if (depth > 8) return 0;
            IEnergyStorage t = target();
            if (t == null) return 0;
            depth++;
            try {
                return t.receiveEnergy(maxReceive, simulate);
            } finally {
                depth--;
            }
        }

        @Override
        public int extractEnergy(int maxExtract, boolean simulate) {
            return 0;
        }

        @Override
        public int getEnergyStored() {
            IEnergyStorage t = target();
            return t == null ? 0 : t.getEnergyStored();
        }

        @Override
        public int getMaxEnergyStored() {
            IEnergyStorage t = target();
            return t == null ? 0 : t.getMaxEnergyStored();
        }

        @Override
        public boolean canExtract() {
            return false;
        }

        @Override
        public boolean canReceive() {
            IEnergyStorage t = target();
            return t != null && t.canReceive();
        }
    }
}
