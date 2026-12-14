package com.coldstorage.block;

import com.coldstorage.blockentity.AbstractClimatizerBlockEntity;
import com.coldstorage.blockentity.WaterClimatizerBlockEntity;
import com.coldstorage.registry.ModRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

import javax.annotation.Nullable;

public class WaterClimatizerBlock extends AbstractClimatizerBlock {
    public WaterClimatizerBlock(Properties properties) {
        super(properties);
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new WaterClimatizerBlockEntity(pos, state);
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return level.isClientSide ? null
                : createTickerHelper(type, ModRegistry.WATER_CLIMATIZER_BE.get(), AbstractClimatizerBlockEntity::serverTick);
    }
}
