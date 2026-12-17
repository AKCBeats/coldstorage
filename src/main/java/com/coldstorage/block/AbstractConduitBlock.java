package com.coldstorage.block;

import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.EnumProperty;

/**
 * Base das passagens de energia/fluido: parede selada com um EIXO (como um tronco).
 * So as duas faces do eixo ("frente" e "tras") trocam energia/fluido; as outras 4 faces sao paredes comuns.
 * Ao colocar, o eixo e o da face clicada: clicando numa parede, a passagem atravessa a parede.
 */
public abstract class AbstractConduitBlock extends ModEntityBlock implements RoomSealing {
    public static final EnumProperty<Direction.Axis> AXIS = BlockStateProperties.AXIS;

    protected AbstractConduitBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(AXIS, Direction.Axis.Y));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(AXIS);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(AXIS, context.getClickedFace().getAxis());
    }

    @Override
    public boolean sealsRoom(BlockState state) {
        return true;
    }
}
