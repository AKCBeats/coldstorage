package com.coldstorage.block;

import com.coldstorage.blockentity.FluidConduitBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/** Parede selada que deixa fluidos atravessarem (so entrada): repassa para o bloco do lado oposto. */
public class FluidConduitBlock extends ModEntityBlock implements RoomSealing {
    public FluidConduitBlock(Properties properties) {
        super(properties);
    }

    @Override
    public boolean sealsRoom(BlockState state) {
        return true;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new FluidConduitBlockEntity(pos, state);
    }
}
