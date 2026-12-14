package com.coldstorage.blockentity;

import com.coldstorage.block.AbstractClimatizerBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Base dos climatizadores. "running" = esta resfriando agora. As estantes da mesma sala
 * leem isso na varredura (RoomScanner) e aplicam o fator de apodrecimento.
 */
public abstract class AbstractClimatizerBlockEntity extends BlockEntity {
    protected boolean running;

    protected AbstractClimatizerBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    public boolean isRunning() {
        return running;
    }

    /** Fator de apodrecimento que este climatizador entrega (menor = mais lento). */
    public abstract double getFactor();

    /** Texto mostrado na barra de acao ao clicar no bloco. */
    public abstract Component statusMessage();

    /** Logica por tick (servidor): retorna se esta resfriando neste tick. */
    protected abstract boolean tickLogic();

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

    protected Component runningText() {
        return Component.translatable(running ? "message.coldstorage.climatizer.on" : "message.coldstorage.climatizer.off");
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
