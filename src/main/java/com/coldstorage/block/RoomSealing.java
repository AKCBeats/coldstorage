package com.coldstorage.block;

import net.minecraft.world.level.block.state.BlockState;

/** Marca blocos que contam como PAREDE selada de uma adega (bloco selado, porta fechada, passagens). */
public interface RoomSealing {
    boolean sealsRoom(BlockState state);
}
