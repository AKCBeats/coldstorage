package com.coldstorage.room;

import com.coldstorage.block.AbstractClimatizerBlock;
import com.coldstorage.block.CoatedDoorBlock;
import com.coldstorage.block.RoomSealing;
import com.coldstorage.block.SealedDoorBlock;
import com.coldstorage.block.ShelfBlock;
import com.coldstorage.blockentity.AbstractClimatizerBlockEntity;
import com.coldstorage.config.ColdConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

import java.util.ArrayDeque;
import java.util.HashSet;
import java.util.Set;

/**
 * Varre a sala a partir de um ponto (flood fill) e decide se ela e uma adega valida.
 *
 * Regras:
 *  - PAREDE = blocos que implementam RoomSealing e estao "fechados" (bloco selado, porta selada fechada, passagens).
 *  - INTERIOR = ar, blocos nao-cubicos (tochas, tapetes, escadas, lajes, muros...) e os nossos aparelhos
 *    (estante, climatizadores).
 *  - Qualquer outro bloco CUBICO adjacente ao interior (pedra, terra, madeira...) e um defeito na parede.
 *  - Blocos nao-cubicos que nao selam (como as escadas decorativas) deixam a sala "vazar": a varredura
 *    continua pelo outro lado ate bater num bloco cubico nao selado ou nos limites.
 *  - Limites: volume maximo e extensao maxima (config).
 */
public final class RoomScanner {
    private static final Direction[] DIRECTIONS = Direction.values();

    private RoomScanner() {}

    public static RoomInfo scan(Level level, BlockPos origin) {
        final int maxVolume = ColdConfig.ROOM_MAX_VOLUME.get();
        final int maxSpan = ColdConfig.ROOM_MAX_SPAN.get();

        Set<Long> visited = new HashSet<>();
        ArrayDeque<BlockPos> queue = new ArrayDeque<>();
        visited.add(origin.asLong());
        queue.add(origin);

        int minX = origin.getX(), maxX = minX;
        int minY = origin.getY(), maxY = minY;
        int minZ = origin.getZ(), maxZ = minZ;
        Best best = new Best();

        while (!queue.isEmpty()) {
            BlockPos pos = queue.poll();

            for (Direction dir : DIRECTIONS) {
                BlockPos next = pos.relative(dir);
                if (visited.contains(next.asLong())) continue;

                if (!level.hasChunkAt(next)) {
                    return RoomInfo.invalid(Component.translatable("message.coldstorage.room.unloaded"));
                }

                BlockState state = level.getBlockState(next);

                // 1) Parede selada?
                if (state.getBlock() instanceof RoomSealing sealing) {
                    if (sealing.sealsRoom(state)) {
                        continue; // parede ok
                    }
                    if (state.getBlock() instanceof SealedDoorBlock) {
                        return RoomInfo.invalid(Component.translatable("message.coldstorage.room.door_open"));
                    }
                    continue;
                }

                // 1b) Porta revestida CRUA (nao cozida): nao sela, conta como defeito na parede
                if (state.getBlock() instanceof CoatedDoorBlock) {
                    return RoomInfo.invalid(Component.translatable("message.coldstorage.room.leak",
                            next.getX(), next.getY(), next.getZ()));
                }

                // 2) Interior? (ar, aparelhos nossos, blocos nao-cubicos)
                boolean interior = state.isAir()
                        || state.getBlock() instanceof ShelfBlock
                        || state.getBlock() instanceof AbstractClimatizerBlock
                        || !state.isCollisionShapeFullBlock(level, next);

                if (!interior) {
                    // bloco cubico que nao e parede selada: defeito na parede
                    return RoomInfo.invalid(Component.translatable("message.coldstorage.room.leak",
                            next.getX(), next.getY(), next.getZ()));
                }

                // 3) Limites
                minX = Math.min(minX, next.getX()); maxX = Math.max(maxX, next.getX());
                minY = Math.min(minY, next.getY()); maxY = Math.max(maxY, next.getY());
                minZ = Math.min(minZ, next.getZ()); maxZ = Math.max(maxZ, next.getZ());
                if (visited.size() >= maxVolume
                        || (maxX - minX + 1) > maxSpan || (maxY - minY + 1) > maxSpan || (maxZ - minZ + 1) > maxSpan) {
                    return RoomInfo.invalid(Component.translatable("message.coldstorage.room.too_big"));
                }

                visited.add(next.asLong());
                queue.add(next);

                // 4) Climatizador ligado nesta posicao?
                if (state.getBlock() instanceof AbstractClimatizerBlock) {
                    BlockEntity be = level.getBlockEntity(next);
                    if (be instanceof AbstractClimatizerBlockEntity climatizer && climatizer.isRunning()) {
                        best.consider(climatizer);
                    }
                }
            }
        }

        // O proprio ponto de origem pode ser um climatizador (ex.: varredura a partir dele).
        BlockState originState = level.getBlockState(origin);
        if (originState.getBlock() instanceof AbstractClimatizerBlock) {
            BlockEntity be = level.getBlockEntity(origin);
            if (be instanceof AbstractClimatizerBlockEntity climatizer && climatizer.isRunning()) {
                best.consider(climatizer);
            }
        }

        return new RoomInfo(true, visited.size(), best.factor, best.remainingTicks, best.name,
                Component.translatable("message.coldstorage.room.ok"));
    }

    /** Guarda o climatizador ligado que entrega o menor fator (empate: o que dura mais). */
    private static final class Best {
        double factor = 1.0D;
        long remainingTicks = -1L;
        Component name = Component.empty();

        void consider(AbstractClimatizerBlockEntity climatizer) {
            double f = climatizer.getFactor();
            long remaining = climatizer.remainingTicks();
            if (f < factor || (f == factor && remaining > remainingTicks)) {
                factor = f;
                remainingTicks = remaining;
                name = climatizer.getBlockState().getBlock().getName();
            }
        }
    }

    /** Fator final de apodrecimento para uma sala valida: o melhor entre "so sala" e o melhor climatizador ligado. */
    public static double factorFor(RoomInfo info) {
        if (!info.valid()) return 1.0D;
        return Math.min(ColdConfig.factorFromEfficiency(ColdConfig.ROOM_ONLY_EFFICIENCY_PERCENT.get()), info.bestFactor());
    }
}
