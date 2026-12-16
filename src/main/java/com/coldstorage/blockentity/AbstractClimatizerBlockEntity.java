package com.coldstorage.blockentity;

import com.coldstorage.block.AbstractClimatizerBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.Containers;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.items.ItemStackHandler;

/**
 * Base dos climatizadores. "running" = esta resfriando agora. As estantes e o termometro da mesma sala
 * leem isso na varredura (RoomScanner) e aplicam o fator de apodrecimento / mostram o tempo restante.
 */
public abstract class AbstractClimatizerBlockEntity extends BlockEntity implements MenuProvider {
    protected boolean running;

    protected AbstractClimatizerBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    public boolean isRunning() {
        return running;
    }

    /** Fator de apodrecimento que este climatizador entrega (menor = mais lento). */
    public abstract double getFactor();

    /** Por quanto tempo (ticks) ele aguenta com a reserva atual, sem receber mais nada. */
    public abstract long remainingTicks();

    /** Logica por tick (servidor): retorna se esta resfriando neste tick. */
    protected abstract boolean tickLogic();

    /** Solta no mundo o que estiver nos slots (quando o bloco e quebrado). */
    public abstract void dropContents(Level level, BlockPos pos);

    public static void serverTick(Level level, BlockPos pos, BlockState state, AbstractClimatizerBlockEntity be) {
        boolean now = be.tickLogic();
        if (now != be.running) {
            be.running = now;
            be.setChanged();
        }
        if (state.hasProperty(AbstractClimatizerBlock.ACTIVE) && state.getValue(AbstractClimatizerBlock.ACTIVE) != now) {
            level.setBlock(pos, state.setValue(AbstractClimatizerBlock.ACTIVE, now), Block.UPDATE_ALL);
        }
    }

    protected void markDirty() {
        if (level != null) {
            setChanged();
        }
    }

    protected static void dropAll(Level level, BlockPos pos, ItemStackHandler handler) {
        for (int i = 0; i < handler.getSlots(); i++) {
            ItemStack stack = handler.getStackInSlot(i);
            if (!stack.isEmpty()) {
                Containers.dropItemStack(level, pos.getX(), pos.getY(), pos.getZ(), stack);
                handler.setStackInSlot(i, ItemStack.EMPTY);
            }
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        tag.putBoolean("Running", running);
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        running = tag.getBoolean("Running");
    }
}
