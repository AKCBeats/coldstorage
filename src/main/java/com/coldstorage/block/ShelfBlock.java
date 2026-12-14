package com.coldstorage.block;

import com.coldstorage.blockentity.ShelfBlockEntity;
import com.coldstorage.room.RoomInfo;
import com.coldstorage.room.RoomScanner;
import com.coldstorage.util.FoodRules;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraftforge.items.ItemStackHandler;

import javax.annotation.Nullable;

/**
 * Estante da adega: 2 prateleiras x 2 vaos = 4 slots, itens visiveis, profundidade de meio bloco.
 * So pode ser colocada dentro de uma sala selada valida.
 * Clique na FRENTE = mexe no vao mirado; clique em outra face = mostra o estado da sala.
 */
public class ShelfBlock extends ModEntityBlock {
    public static final DirectionProperty FACING = HorizontalDirectionalBlock.FACING;

    // Meio bloco de profundidade, encostada no "fundo" (lado oposto a frente).
    private static final VoxelShape SHAPE_NORTH = Block.box(0, 0, 8, 16, 16, 16);
    private static final VoxelShape SHAPE_SOUTH = Block.box(0, 0, 0, 16, 16, 8);
    private static final VoxelShape SHAPE_EAST = Block.box(0, 0, 0, 8, 16, 16);
    private static final VoxelShape SHAPE_WEST = Block.box(8, 0, 0, 16, 16, 16);

    public ShelfBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING);
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return switch (state.getValue(FACING)) {
            case NORTH -> SHAPE_NORTH;
            case SOUTH -> SHAPE_SOUTH;
            case EAST -> SHAPE_EAST;
            default -> SHAPE_WEST;
        };
    }

    @Nullable
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        Level level = context.getLevel();
        RoomInfo info = RoomScanner.scan(level, context.getClickedPos());
        if (!info.valid()) {
            Player player = context.getPlayer();
            if (player != null && !level.isClientSide) {
                player.displayClientMessage(
                        Component.translatable("message.coldstorage.shelf.invalid_place", info.message()), true);
            }
            return null;
        }
        return defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new ShelfBlockEntity(pos, state);
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return level.isClientSide ? null
                : createTickerHelper(type, com.coldstorage.registry.ModRegistry.SHELF_BE.get(), ShelfBlockEntity::serverTick);
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player,
                                 InteractionHand hand, BlockHitResult hit) {
        if (level.isClientSide) {
            return InteractionResult.SUCCESS;
        }
        BlockEntity be = level.getBlockEntity(pos);
        if (!(be instanceof ShelfBlockEntity shelf)) {
            return InteractionResult.CONSUME;
        }

        Direction front = state.getValue(FACING);
        if (hit.getDirection() != front) {
            player.displayClientMessage(shelf.infoMessage(), true);
            return InteractionResult.CONSUME;
        }

        int slot = slotAt(front, hit.getLocation(), pos);
        ItemStackHandler items = shelf.getItems();
        ItemStack held = player.getItemInHand(hand);

        if (!held.isEmpty()) {
            if (!FoodRules.isShelfFood(held)) {
                player.displayClientMessage(Component.translatable("message.coldstorage.shelf.only_food"), true);
                return InteractionResult.CONSUME;
            }
            ItemStack attempt = held.copy();
            ItemStack remainder = items.insertItem(slot, attempt, false);
            int inserted = attempt.getCount() - remainder.getCount();
            if (inserted > 0) {
                if (!player.getAbilities().instabuild) {
                    held.shrink(inserted);
                }
                level.playSound(null, pos, SoundEvents.ITEM_FRAME_ADD_ITEM, SoundSource.BLOCKS, 0.8F, 1.0F);
            } else {
                player.displayClientMessage(Component.translatable("message.coldstorage.shelf.slot_busy"), true);
            }
            return InteractionResult.CONSUME;
        }

        // mao vazia: pega o item do vao (agachado = so 1)
        ItemStack inSlot = items.getStackInSlot(slot);
        if (!inSlot.isEmpty()) {
            int amount = player.isShiftKeyDown() ? 1 : inSlot.getMaxStackSize();
            ItemStack taken = items.extractItem(slot, amount, false);
            if (!taken.isEmpty()) {
                if (!player.getInventory().add(taken)) {
                    player.drop(taken, false);
                }
                level.playSound(null, pos, SoundEvents.ITEM_FRAME_REMOVE_ITEM, SoundSource.BLOCKS, 0.8F, 1.0F);
            }
        }
        return InteractionResult.CONSUME;
    }

    /**
     * Converte o ponto clicado na frente da estante em um indice de vao (0..3):
     * linha 0 = prateleira de baixo, 1 = de cima; coluna 0..1 da ESQUERDA para a DIREITA de quem olha.
     * (O renderizador usa a mesma convencao.)
     */
    private static int slotAt(Direction front, Vec3 location, BlockPos pos) {
        double rx = location.x - pos.getX();
        double ry = location.y - pos.getY();
        double rz = location.z - pos.getZ();
        double u = switch (front) {
            case NORTH -> 1.0D - rx; // quem olha esta ao norte, olhando para o sul: direita = -X
            case SOUTH -> rx;
            case EAST -> 1.0D - rz;
            default -> rz;           // WEST
        };
        int col = Mth.clamp((int) (u * 2.0D), 0, 1);
        int row = ry >= 0.5D ? 1 : 0;
        return row * 2 + col;
    }

    @Override
    public void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean isMoving) {
        if (!state.is(newState.getBlock())) {
            BlockEntity be = level.getBlockEntity(pos);
            if (be instanceof ShelfBlockEntity shelf) {
                shelf.dropContents(level, pos);
            }
        }
        super.onRemove(state, level, pos, newState, isMoving);
    }
}
