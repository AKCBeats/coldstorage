package com.coldstorage.blockentity;

import com.coldstorage.block.AbstractColdBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.Containers;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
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
 * Base dos blocos com inventario. Guarda o inventario e o estado "gelado" (cold).
 *
 * =========  A PONTE COM O SPOILED  =========
 * O Spoiled 2.2.2 so varre block entities que respondem a
 *     blockEntity.getCapability(ITEM_HANDLER)      // SEM lado (side == null)
 * Enquanto estamos gelados devolvemos LazyOptional.empty() para side == null, entao o
 * Spoiled ignora este bloco e o SpoilTimer dos itens fica congelado.
 * Hoppers/pipes usam um lado (side != null) e continuam funcionando normalmente.
 * Nosso proprio menu usa o handler direto, sem passar pela capability.
 */
public abstract class AbstractColdBlockEntity extends BlockEntity implements MenuProvider {
    protected final ItemStackHandler items;
    private LazyOptional<IItemHandler> itemCap;

    /** true = congelando o apodrecimento agora. Atualizado no tick do servidor. */
    protected boolean cold;

    /** Itens que nao cabem mais quando o inventario encolhe entre versoes; sao dropados no proximo tick. */
    private final List<ItemStack> overflow = new ArrayList<>();

    protected AbstractColdBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
        this.items = createHandler();
        this.itemCap = LazyOptional.of(() -> items);
    }

    /** Subclasses criam o handler (nao use campos da subclasse aqui: ela ainda nao foi construida). */
    protected abstract ItemStackHandler createHandler();

    /** Quantidade de slots esperada (usada para migrar inventarios salvos com outro tamanho). */
    protected abstract int slotCount();

    public ItemStackHandler getItems() {
        return items;
    }

    public boolean isCold() {
        return cold;
    }

    /** setChanged() seguro: durante o load o level ainda pode ser nulo. */
    protected void markDirty() {
        if (level != null) {
            setChanged();
        }
    }

    /** Atualiza o flag e a propriedade ACTIVE do blockstate (textura da frente). */
    protected void applyCold(Level level, BlockPos pos, BlockState state, boolean nowCold) {
        if (nowCold != cold) {
            cold = nowCold;
            setChanged();
        }
        if (state.hasProperty(AbstractColdBlock.ACTIVE) && state.getValue(AbstractColdBlock.ACTIVE) != nowCold) {
            level.setBlock(pos, state.setValue(AbstractColdBlock.ACTIVE, nowCold), Block.UPDATE_ALL);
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
        dropOverflow(level, pos);
    }

    /** Dropa itens que sobraram de uma migracao de tamanho do inventario. */
    protected void dropOverflow(Level level, BlockPos pos) {
        if (overflow.isEmpty()) return;
        for (ItemStack stack : overflow) {
            Containers.dropItemStack(level, pos.getX(), pos.getY() + 1.0D, pos.getZ(), stack);
        }
        overflow.clear();
    }

    @Override
    public <T> LazyOptional<T> getCapability(Capability<T> cap, @Nullable Direction side) {
        if (cap == ForgeCapabilities.ITEM_HANDLER) {
            if (side == null && cold) {
                return LazyOptional.empty(); // <- esconde do Spoiled enquanto gelado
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
        tag.putBoolean("Cold", cold);
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        items.deserializeNBT(tag.getCompound("Items"));
        resizeInventory();
        cold = tag.getBoolean("Cold");
    }

    /** Blocos salvos numa versao com outro numero de slots: ajusta sem perder itens (o excesso e dropado). */
    private void resizeInventory() {
        int expected = slotCount();
        if (items.getSlots() == expected) return;

        List<ItemStack> old = new ArrayList<>(items.getSlots());
        for (int i = 0; i < items.getSlots(); i++) {
            old.add(items.getStackInSlot(i));
        }
        items.setSize(expected);
        for (int i = 0; i < old.size(); i++) {
            ItemStack stack = old.get(i);
            if (stack.isEmpty()) continue;
            if (i < expected) {
                items.setStackInSlot(i, stack);
            } else {
                overflow.add(stack);
            }
        }
    }
}
