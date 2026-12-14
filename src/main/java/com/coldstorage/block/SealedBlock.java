package com.coldstorage.block;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

/** Bloco selado: parede de adega. */
public class SealedBlock extends Block implements RoomSealing {
    public SealedBlock(Properties properties) {
        super(properties);
    }

    @Override
    public boolean sealsRoom(BlockState state) {
        return true;
    }
}
