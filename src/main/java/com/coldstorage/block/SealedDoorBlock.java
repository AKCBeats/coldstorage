package com.coldstorage.block;

import com.coldstorage.config.ColdConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockSetType;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;

/**
 * Porta selada: so sela a sala enquanto estiver FECHADA, e por isso fecha sozinha
 * pouco tempo depois de aberta (padrao: 1 segundo) para nao deixar a temperatura vazar.
 */
public class SealedDoorBlock extends DoorBlock implements RoomSealing {
    public SealedDoorBlock(Properties properties) {
        super(properties, BlockSetType.STONE);
    }

    @Override
    public boolean sealsRoom(BlockState state) {
        return !state.getValue(OPEN);
    }

    /** Toda vez que a porta passa de fechada para aberta (mao, redstone...), agenda o fechamento. */
    @Override
    public void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean isMoving) {
        super.onPlace(state, level, pos, oldState, isMoving);
        if (!level.isClientSide
                && state.getValue(HALF) == DoubleBlockHalf.LOWER
                && state.getValue(OPEN)
                && !(oldState.is(this) && oldState.getValue(OPEN))) {
            level.scheduleTick(pos, this, ColdConfig.DOOR_AUTO_CLOSE_TICKS.get());
        }
    }

    @Override
    public void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (state.getValue(OPEN)) {
            setOpen(null, level, state, pos, false); // fecha (a outra metade acompanha pelo updateShape)
        }
    }
}
