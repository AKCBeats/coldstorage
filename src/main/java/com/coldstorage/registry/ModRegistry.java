package com.coldstorage.registry;

import com.coldstorage.ColdStorage;
import com.coldstorage.block.CoolerBoxBlock;
import com.coldstorage.block.FridgeBlock;
import com.coldstorage.blockentity.CoolerBoxBlockEntity;
import com.coldstorage.blockentity.FridgeBlockEntity;
import com.coldstorage.blockentity.FridgePartBlockEntity;
import com.coldstorage.menu.CoolerBoxMenu;
import com.coldstorage.menu.FridgeMenu;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.DoubleHighBlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ModRegistry {
    private static final String ID = ColdStorage.MOD_ID;

    public static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(ForgeRegistries.BLOCKS, ID);
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, ID);
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
            DeferredRegister.create(ForgeRegistries.BLOCK_ENTITY_TYPES, ID);
    public static final DeferredRegister<MenuType<?>> MENUS = DeferredRegister.create(ForgeRegistries.MENU_TYPES, ID);
    public static final DeferredRegister<CreativeModeTab> TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, ID);

    // ---- Blocos ----
    public static final RegistryObject<Block> COOLER_BOX = BLOCKS.register("cooler_box",
            () -> new CoolerBoxBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_LIGHT_BLUE).strength(2.0F).sound(SoundType.METAL)));

    public static final RegistryObject<Block> FRIDGE = BLOCKS.register("fridge",
            () -> new FridgeBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.METAL).strength(3.0F).sound(SoundType.METAL)));

    // ---- Itens ----
    public static final RegistryObject<Item> COOLER_BOX_ITEM = ITEMS.register("cooler_box",
            () -> new BlockItem(COOLER_BOX.get(), new Item.Properties()));

    public static final RegistryObject<Item> FRIDGE_ITEM = ITEMS.register("fridge",
            () -> new DoubleHighBlockItem(FRIDGE.get(), new Item.Properties()));

    // ---- Block entities ----
    public static final RegistryObject<BlockEntityType<CoolerBoxBlockEntity>> COOLER_BOX_BE =
            BLOCK_ENTITIES.register("cooler_box",
                    () -> BlockEntityType.Builder.of(CoolerBoxBlockEntity::new, COOLER_BOX.get()).build(null));

    public static final RegistryObject<BlockEntityType<FridgeBlockEntity>> FRIDGE_BE =
            BLOCK_ENTITIES.register("fridge",
                    () -> BlockEntityType.Builder.of(FridgeBlockEntity::new, FRIDGE.get()).build(null));

    /** Metade de cima da geladeira: so repassa capabilities para a metade de baixo. */
    public static final RegistryObject<BlockEntityType<FridgePartBlockEntity>> FRIDGE_PART_BE =
            BLOCK_ENTITIES.register("fridge_part",
                    () -> BlockEntityType.Builder.of(FridgePartBlockEntity::new, FRIDGE.get()).build(null));

    // ---- Menus ----
    public static final RegistryObject<MenuType<CoolerBoxMenu>> COOLER_BOX_MENU = MENUS.register("cooler_box",
            () -> new MenuType<>(CoolerBoxMenu::new, FeatureFlags.DEFAULT_FLAGS));

    public static final RegistryObject<MenuType<FridgeMenu>> FRIDGE_MENU = MENUS.register("fridge",
            () -> new MenuType<>(FridgeMenu::new, FeatureFlags.DEFAULT_FLAGS));

    // ---- Aba criativa ----
    public static final RegistryObject<CreativeModeTab> MAIN_TAB = TABS.register("main",
            () -> CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup." + ID))
                    .icon(() -> new ItemStack(COOLER_BOX_ITEM.get()))
                    .displayItems((params, output) -> {
                        output.accept(COOLER_BOX_ITEM.get());
                        output.accept(FRIDGE_ITEM.get());
                    })
                    .build());

    public static void register(IEventBus bus) {
        BLOCKS.register(bus);
        ITEMS.register(bus);
        BLOCK_ENTITIES.register(bus);
        MENUS.register(bus);
        TABS.register(bus);
    }

    private ModRegistry() {}
}
