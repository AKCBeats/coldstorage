package com.coldstorage.block;

import com.coldstorage.blockentity.EnergyConduitBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/** Parede selada que deixa a energia (FE) atravessar: repassa para o bloco do lado oposto. */
public class EnergyConduitBlock extends ModEntityBlock implements RoomSealing {
    public EnergyConduitBlock(Properties properties) {
        super(properties);
    }

    @Override
    public boolean sealsRoom(BlockState state) {
        return true;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new EnergyConduitBlockEntity(pos, state);
    }
}
