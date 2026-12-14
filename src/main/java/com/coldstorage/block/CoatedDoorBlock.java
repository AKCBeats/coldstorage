package com.coldstorage.block;

import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.state.properties.BlockSetType;

/** Porta revestida de argila crua: pode ser colocada, mas NAO sela a sala (precisa ser cozida antes). */
public class CoatedDoorBlock extends DoorBlock {
    public CoatedDoorBlock(Properties properties) {
        super(properties, BlockSetType.OAK);
    }
}
