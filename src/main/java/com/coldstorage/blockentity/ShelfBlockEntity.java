package com.coldstorage.blockentity;

import com.coldstorage.registry.ModRegistry;
import com.coldstorage.room.RoomInfo;
import com.coldstorage.room.RoomScanner;
import com.coldstorage.config.ColdConfig;
import com.coldstorage.util.FoodRules;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.Containers;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.ItemStackHandler;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;

/**
 * Estante: 4 vaos (2 x 2), so aceita comida. O efeito no apodrecimento funciona assim:
 * a estante calcula o "fator" da sala (1.0 = normal, 0.5 = 2x mais lento, 0.33 = 3x mais lento) e,
 * quando o Spoiled a consulta (getCapability sem lado), ela se ESCONDE em parte das varreduras,
 * na proporcao 1 - fator. Escondida = o Spoiled pula a estante naquela varredura.
 */
public class ShelfBlockEntity extends BlockEntity {
    public static final int SLOTS = 4; // 2 prateleiras x 2 vaos

    private final ItemStackHandler items = new ItemStackHandler(SLOTS) {
        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            return FoodRules.isShelfFood(stack);
        }

        @Override
        protected void onContentsChanged(int slot) {
            contentsChanged();
        }
    };
    private LazyOptional<IItemHandler> itemCap = LazyOptional.of(() -> items);

    /** Itens que nao cabem depois de uma migracao de layout; dropados no proximo tick. */
    private final List<ItemStack> overflow = new ArrayList<>();

    private double factor = 1.0D;
    private long nextScanTick = 0L;

    // O Spoiled chama getCapability DUAS vezes por varredura (isPresent e depois orElse).
    // A decisao de se esconder e tomada uma vez por tick e reaproveitada, senao o fator viraria fator^2.
    private long decisionTick = -1L;
    private boolean hiddenThisTick = false;

    public ShelfBlockEntity(BlockPos pos, BlockState state) {
        super(ModRegistry.SHELF_BE.get(), pos, state);
    }

    public ItemStackHandler getItems() {
        return items;
    }

    private void contentsChanged() {
        if (level != null) {
            setChanged();
            if (!level.isClientSide) {
                level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
            }
        }
    }

    public void dropContents(Level level, BlockPos pos) {
        for (int i = 0; i < items.getSlots(); i++) {
            ItemStack stack = items.getStackInSlot(i);
            if (!stack.isEmpty()) {
                Containers.dropItemStack(level, pos.getX(), pos.getY(), pos.getZ(), stack);
                items.setStackInSlot(i, ItemStack.EMPTY);
            }
        }
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, ShelfBlockEntity be) {
        if (!be.overflow.isEmpty()) {
            for (ItemStack stack : be.overflow) {
                Containers.dropItemStack(level, pos.getX(), pos.getY() + 1.0D, pos.getZ(), stack);
            }
            be.overflow.clear();
            be.setChanged();
        }

        long now = level.getGameTime();
        if (now >= be.nextScanTick) {
            RoomInfo info = RoomScanner.scan(level, pos);
            be.factor = RoomScanner.factorFor(info);
            // pequeno sorteio no intervalo para as estantes nao varrerem todas no mesmo tick
            be.nextScanTick = now + ColdConfig.ROOM_SCAN_INTERVAL.get() + level.random.nextInt(20);
        }
    }

    /** Mensagem de estado (clique nas laterais/costas da estante). Faz uma varredura nova. */
    public Component infoMessage() {
        if (level == null) return Component.empty();
        RoomInfo info = RoomScanner.scan(level, worldPosition);
        if (!info.valid()) {
            return Component.translatable("message.coldstorage.shelf.info_invalid", info.message());
        }
        long percent = Math.round(RoomScanner.factorFor(info) * 100.0D);
        return Component.translatable("message.coldstorage.shelf.info", percent);
    }

    private boolean hiddenFromSpoiled() {
        if (level == null || level.isClientSide || factor >= 1.0D) {
            return false;
        }
        long now = level.getGameTime();
        if (now != decisionTick) {
            decisionTick = now;
            hiddenThisTick = level.random.nextDouble() >= factor;
        }
        return hiddenThisTick;
    }

    @Override
    public <T> LazyOptional<T> getCapability(Capability<T> cap, @Nullable Direction side) {
        if (cap == ForgeCapabilities.ITEM_HANDLER) {
            if (side == null && hiddenFromSpoiled()) {
                return LazyOptional.empty();
            }
            return itemCap.cast();
        }
        return super.getCapability(cap, side);
    }

    @Override
    public void invalidateCaps() {
        super.invalidateCaps();
        itemCap.invalidate();
    }

    @Override
    public void reviveCaps() {
        super.reviveCaps();
        itemCap = LazyOptional.of(() -> items);
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        tag.put("Items", items.serializeNBT());
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        items.deserializeNBT(tag.getCompound("Items"));
        migrateLegacyLayout();
    }

    /** Estantes salvas com o layout antigo (6 vaos: 3 colunas x 2 linhas) sao convertidas sem perder itens. */
    private void migrateLegacyLayout() {
        int size = items.getSlots();
        if (size == SLOTS) return;

        List<ItemStack> old = new ArrayList<>(size);
        for (int i = 0; i < size; i++) {
            old.add(items.getStackInSlot(i));
        }
        items.setSize(SLOTS);

        // layout antigo (indice = linha*3 + coluna) -> novo (linha*2 + coluna); -1 = nao cabe mais
        int[] legacyMap = {0, 1, -1, 2, 3, -1};
        for (int i = 0; i < old.size(); i++) {
            ItemStack stack = old.get(i);
            if (stack.isEmpty()) continue;
            int target = (size == legacyMap.length) ? legacyMap[i] : (i < SLOTS ? i : -1);
            if (target >= 0) {
                items.setStackInSlot(target, stack);
            } else {
                overflow.add(stack);
            }
        }
    }

    // ---- sincronizacao com o cliente (o renderizador precisa ver os itens) ----
    @Override
    public CompoundTag getUpdateTag() {
        return saveWithoutMetadata();
    }

    @Nullable
    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
}
