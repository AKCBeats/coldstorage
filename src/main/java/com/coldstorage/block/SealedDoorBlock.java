package com.coldstorage.block;

import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockSetType;

/** Porta selada: so sela a sala enquanto estiver FECHADA. */
public class SealedDoorBlock extends DoorBlock implements RoomSealing {
    public SealedDoorBlock(Properties properties) {
        super(properties, BlockSetType.STONE);
    }

    @Override
    public boolean sealsRoom(BlockState state) {
        return !state.getValue(OPEN);
    }
}
