package com.coldstorage.blockentity;

import com.coldstorage.registry.ModRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.LazyOptional;

import javax.annotation.Nullable;

/**
 * Metade de cima da geladeira. Nao guarda nada: repassa as capabilities (energia e itens por lado)
 * para o FridgeBlockEntity de baixo, para cabos e funis funcionarem em qualquer uma das duas metades.
 */
public class FridgePartBlockEntity extends BlockEntity {
    public FridgePartBlockEntity(BlockPos pos, BlockState state) {
        super(ModRegistry.FRIDGE_PART_BE.get(), pos, state);
    }

    @Override
    public <T> LazyOptional<T> getCapability(Capability<T> cap, @Nullable Direction side) {
        if (level != null) {
            // IMPORTANTE: consulta SEM lado fica vazia aqui. E assim que o Spoiled varre os blocos;
            // se repassassemos, o mesmo inventario seria processado duas vezes (apodreceria 2x mais rapido).
            if (cap == ForgeCapabilities.ITEM_HANDLER && side == null) {
                return LazyOptional.empty();
            }
            BlockEntity lower = level.getBlockEntity(worldPosition.below());
            if (lower instanceof FridgeBlockEntity fridge) {
                return fridge.getCapability(cap, side);
            }
        }
        return super.getCapability(cap, side);
    }
}
