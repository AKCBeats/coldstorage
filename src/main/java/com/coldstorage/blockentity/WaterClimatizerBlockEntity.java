package com.coldstorage.blockentity;

import com.coldstorage.config.ColdConfig;
import com.coldstorage.menu.WaterClimatizerMenu;
import com.coldstorage.registry.ModRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluids;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.fluids.FluidActionResult;
import net.minecraftforge.fluids.FluidUtil;
import net.minecraftforge.fluids.capability.IFluidHandler;
import net.minecraftforge.fluids.capability.templates.FluidTank;
import net.minecraftforge.items.ItemStackHandler;

import javax.annotation.Nullable;

/**
 * Climatizador a agua (padrao: 2x mais lento nas estantes da sala).
 * Slot 0 = entrada (balde de agua ou qualquer item que contenha agua), slot 1 = saida (recipiente vazio).
 * A agua tambem entra por balde clicado no bloco ou por cano (capability de fluido).
 */
public class WaterClimatizerBlockEntity extends AbstractClimatizerBlockEntity {
    public static final int DATA_COUNT = 7;
    public static final int INPUT_SLOT = 0;
    public static final int OUTPUT_SLOT = 1;

    private FluidTank tank; // nao-final de proposito: lido pelo ContainerData anonimo
    private LazyOptional<IFluidHandler> tankCap;
    private int drainCounter;
    private int bucketTimer;

    private final ItemStackHandler buckets = new ItemStackHandler(2) {
        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            return slot == INPUT_SLOT && isWaterContainer(stack);
        }

        @Override
        protected void onContentsChanged(int slot) {
            markDirty();
        }
    };

    public final ContainerData data = new ContainerData() {
        @Override
        public int get(int index) {
            return switch (index) {
                case 0 -> tank.getFluidAmount() & 0xFFFF;
                case 1 -> tank.getFluidAmount() >>> 16;
                case 2 -> tank.getCapacity() & 0xFFFF;
                case 3 -> tank.getCapacity() >>> 16;
                case 4 -> running ? 1 : 0;
                case 5 -> (int) Math.min(65535L, remainingTicks() / 20L);
                case 6 -> 20 / ticksPerMb();
                default -> 0;
            };
        }

        @Override
        public void set(int index, int value) {
        }

        @Override
        public int getCount() {
            return DATA_COUNT;
        }
    };

    public WaterClimatizerBlockEntity(BlockPos pos, BlockState state) {
        super(ModRegistry.WATER_CLIMATIZER_BE.get(), pos, state);
        this.tank = new FluidTank(ColdConfig.WATER_CLIMATIZER_CAPACITY.get(),
                stack -> stack.getFluid() == Fluids.WATER) {
            @Override
            protected void onContentsChanged() {
                markDirty();
            }
        };
        this.tankCap = LazyOptional.of(() -> tank);
    }

    /** Verdadeiro se o item contem agua (balde de agua, tanques portateis de outros mods...). */
    public static boolean isWaterContainer(ItemStack stack) {
        return FluidUtil.getFluidContained(stack)
                .filter(fluid -> fluid.getFluid() == Fluids.WATER && fluid.getAmount() > 0)
                .isPresent();
    }

    private int ticksPerMb() {
        return Math.max(1, 20 / ColdConfig.WATER_CLIMATIZER_MB_PER_SECOND.get());
    }

    @Override
    public double getFactor() {
        return ColdConfig.WATER_CLIMATIZER_FACTOR.get();
    }

    @Override
    public long remainingTicks() {
        return (long) tank.getFluidAmount() * ticksPerMb();
    }

    /** Esvazia o balde do slot de entrada no tanque (se couber) e coloca o recipiente vazio na saida. */
    private void processBucket() {
        ItemStack input = buckets.getStackInSlot(INPUT_SLOT);
        if (input.isEmpty()) return;

        ItemStack single = input.copy();
        single.setCount(1);

        FluidActionResult simulated = FluidUtil.tryEmptyContainer(single, tank, Integer.MAX_VALUE, null, false);
        if (!simulated.isSuccess()) return; // tanque cheio demais ou item sem agua

        ItemStack emptied = simulated.getResult();
        ItemStack out = buckets.getStackInSlot(OUTPUT_SLOT);
        boolean outputOk = emptied.isEmpty() || out.isEmpty()
                || (ItemStack.isSameItemSameTags(out, emptied)
                && out.getCount() + emptied.getCount() <= out.getMaxStackSize());
        if (!outputOk) return;

        FluidActionResult done = FluidUtil.tryEmptyContainer(single, tank, Integer.MAX_VALUE, null, true);
        if (!done.isSuccess()) return;

        buckets.extractItem(INPUT_SLOT, 1, false);
        ItemStack result = done.getResult();
        if (!result.isEmpty()) {
            ItemStack current = buckets.getStackInSlot(OUTPUT_SLOT);
            if (current.isEmpty()) {
                buckets.setStackInSlot(OUTPUT_SLOT, result.copy());
            } else {
                ItemStack grown = current.copy();
                grown.grow(result.getCount());
                buckets.setStackInSlot(OUTPUT_SLOT, grown);
            }
        }
    }

    @Override
    protected boolean tickLogic() {
        if (++bucketTimer >= 10) {
            bucketTimer = 0;
            processBucket();
        }

        if (tank.getFluidAmount() <= 0) {
            drainCounter = 0;
            return false;
        }
        // gasta 1 mB a cada "ticksPerMb" ticks (aproximadamente mB/s da config)
        if (++drainCounter >= ticksPerMb()) {
            drainCounter = 0;
            tank.drain(1, IFluidHandler.FluidAction.EXECUTE);
        }
        return true;
    }

    @Override
    public void dropContents(Level level, BlockPos pos) {
        dropAll(level, pos, buckets);
    }

    @Override
    public Component getDisplayName() {
        return Component.translatable("block.coldstorage.climatizer_water");
    }

    @Nullable
    @Override
    public AbstractContainerMenu createMenu(int id, Inventory inventory, Player player) {
        return new WaterClimatizerMenu(id, inventory, buckets, data, ContainerLevelAccess.create(level, worldPosition));
    }

    @Override
    public <T> LazyOptional<T> getCapability(Capability<T> cap, @Nullable Direction side) {
        if (cap == ForgeCapabilities.FLUID_HANDLER) {
            return tankCap.cast();
        }
        return super.getCapability(cap, side);
    }

    @Override
    public void invalidateCaps() {
        super.invalidateCaps();
        tankCap.invalidate();
    }

    @Override
    public void reviveCaps() {
        super.reviveCaps();
        tankCap = LazyOptional.of(() -> tank);
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        tank.writeToNBT(tag);
        tag.put("Buckets", buckets.serializeNBT());
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        tank.readFromNBT(tag);
        buckets.deserializeNBT(tag.getCompound("Buckets"));
    }
}
