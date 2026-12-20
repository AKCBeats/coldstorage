package com.coldstorage.blockentity;

import com.coldstorage.block.ThermometerBlock;
import com.coldstorage.config.ColdConfig;
import com.coldstorage.registry.ModRegistry;
import com.coldstorage.room.RoomScanner;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/** Reavalia a sala de tempos em tempos e troca a cor do termometro (azul = gelada, vermelho = nao selada ou sem climatizador ligado). */
public class ThermometerBlockEntity extends BlockEntity {
    private long nextScanTick = 0L;

    public ThermometerBlockEntity(BlockPos pos, BlockState state) {
        super(ModRegistry.THERMOMETER_BE.get(), pos, state);
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, ThermometerBlockEntity be) {
        long now = level.getGameTime();
        if (now < be.nextScanTick) return;
        be.nextScanTick = now + ColdConfig.THERMOMETER_SCAN_INTERVAL.get() + level.random.nextInt(10);

        // azul = sala selada COM climatizador ligado; vermelho = sem selar OU sem climatizador funcionando
        boolean sealed = RoomScanner.scan(level, pos).cooled();
        if (state.getValue(ThermometerBlock.SEALED) != sealed) {
            level.setBlock(pos, state.setValue(ThermometerBlock.SEALED, sealed), Block.UPDATE_CLIENTS);
        }
    }
}
