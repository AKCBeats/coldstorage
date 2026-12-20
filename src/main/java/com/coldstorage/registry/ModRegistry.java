package com.coldstorage.registry;

import com.coldstorage.ColdStorage;
import com.coldstorage.block.CoatedDoorBlock;
import com.coldstorage.block.CoolerBoxBlock;
import com.coldstorage.block.EnergyClimatizerBlock;
import com.coldstorage.block.EnergyConduitBlock;
import com.coldstorage.block.FluidConduitBlock;
import com.coldstorage.block.FridgeBlock;
import com.coldstorage.block.SealedBlock;
import com.coldstorage.block.SealedDoorBlock;
import com.coldstorage.block.ShelfBlock;
import com.coldstorage.block.ThermometerBlock;
import com.coldstorage.block.WaterClimatizerBlock;
import com.coldstorage.blockentity.CoolerBoxBlockEntity;
import com.coldstorage.blockentity.EnergyClimatizerBlockEntity;
import com.coldstorage.blockentity.EnergyConduitBlockEntity;
import com.coldstorage.blockentity.FluidConduitBlockEntity;
import com.coldstorage.blockentity.FridgeBlockEntity;
import com.coldstorage.blockentity.FridgePartBlockEntity;
import com.coldstorage.blockentity.ShelfBlockEntity;
import com.coldstorage.blockentity.ThermometerBlockEntity;
import com.coldstorage.blockentity.WaterClimatizerBlockEntity;
import com.coldstorage.menu.CoolerBoxMenu;
import com.coldstorage.menu.EnergyClimatizerMenu;
import com.coldstorage.menu.FridgeMenu;
import com.coldstorage.menu.WaterClimatizerMenu;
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
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.WallBlock;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

public final class ModRegistry {
    private static final String ID = ColdStorage.MOD_ID;

    public static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(ForgeRegistries.BLOCKS, ID);
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, ID);
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
            DeferredRegister.create(ForgeRegistries.BLOCK_ENTITY_TYPES, ID);
    public static final DeferredRegister<MenuType<?>> MENUS = DeferredRegister.create(ForgeRegistries.MENU_TYPES, ID);
    public static final DeferredRegister<CreativeModeTab> TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, ID);

    /** Registra o bloco e um BlockItem com o mesmo nome. */
    private static RegistryObject<Block> blockWithItem(String name, Supplier<Block> supplier) {
        RegistryObject<Block> block = BLOCKS.register(name, supplier);
        ITEMS.register(name, () -> new BlockItem(block.get(), new Item.Properties()));
        return block;
    }

    private static BlockBehaviour.Properties sealedProps() {
        return BlockBehaviour.Properties.of().mapColor(MapColor.TERRACOTTA_ORANGE)
                .strength(2.0F, 6.0F).sound(SoundType.STONE).requiresCorrectToolForDrops();
    }

    // =====================================================================
    //  Cooler box e geladeira
    // =====================================================================
    public static final RegistryObject<Block> COOLER_BOX = BLOCKS.register("cooler_box",
            () -> new CoolerBoxBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_LIGHT_BLUE).strength(2.0F).sound(SoundType.METAL)));

    public static final RegistryObject<Block> FRIDGE = BLOCKS.register("fridge",
            () -> new FridgeBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.METAL).strength(3.0F).sound(SoundType.METAL)));

    public static final RegistryObject<Item> COOLER_BOX_ITEM = ITEMS.register("cooler_box",
            () -> new BlockItem(COOLER_BOX.get(), new Item.Properties()));

    public static final RegistryObject<Item> FRIDGE_ITEM = ITEMS.register("fridge",
            () -> new DoubleHighBlockItem(FRIDGE.get(), new Item.Properties()));

    // =====================================================================
    //  Adega: materiais de construcao
    // =====================================================================
    /**
     * Intermediarios CRUS: podem ser colocados no mundo, mas NAO selam a sala.
     * Os itens vao ao forno para virar o bloco / a porta selados.
     */
    public static final RegistryObject<Block> COATED_COBBLESTONE = blockWithItem("coated_cobblestone",
            () -> new Block(BlockBehaviour.Properties.of().mapColor(MapColor.CLAY)
                    .strength(1.5F, 3.0F).sound(SoundType.STONE)));

    public static final RegistryObject<Block> COATED_DOOR = BLOCKS.register("coated_door",
            () -> new CoatedDoorBlock(BlockBehaviour.Properties.of().mapColor(MapColor.CLAY)
                    .strength(2.0F).sound(SoundType.GRAVEL).noOcclusion().pushReaction(PushReaction.DESTROY)));
    public static final RegistryObject<Item> COATED_DOOR_ITEM = ITEMS.register("coated_door",
            () -> new DoubleHighBlockItem(COATED_DOOR.get(), new Item.Properties()));

    public static final RegistryObject<Block> SEALED_BLOCK = blockWithItem("sealed_block",
            () -> new SealedBlock(sealedProps()));

    // variantes decorativas: NAO selam a sala
    public static final RegistryObject<Block> SEALED_STAIRS = blockWithItem("sealed_stairs",
            () -> new StairBlock(() -> SEALED_BLOCK.get().defaultBlockState(), sealedProps()));
    public static final RegistryObject<Block> SEALED_SLAB = blockWithItem("sealed_slab",
            () -> new SlabBlock(sealedProps()));
    public static final RegistryObject<Block> SEALED_WALL = blockWithItem("sealed_wall",
            () -> new WallBlock(sealedProps()));

    public static final RegistryObject<Block> SEALED_DOOR = BLOCKS.register("sealed_door",
            () -> new SealedDoorBlock(BlockBehaviour.Properties.of().mapColor(MapColor.TERRACOTTA_ORANGE)
                    .strength(3.0F).sound(SoundType.STONE).noOcclusion().pushReaction(PushReaction.DESTROY)));
    public static final RegistryObject<Item> SEALED_DOOR_ITEM = ITEMS.register("sealed_door",
            () -> new DoubleHighBlockItem(SEALED_DOOR.get(), new Item.Properties()));

    public static final RegistryObject<Block> ENERGY_CONDUIT = blockWithItem("energy_conduit",
            () -> new EnergyConduitBlock(sealedProps()));
    public static final RegistryObject<Block> FLUID_CONDUIT = blockWithItem("fluid_conduit",
            () -> new FluidConduitBlock(sealedProps()));

    // =====================================================================
    //  Adega: estante e climatizadores
    // =====================================================================
    public static final RegistryObject<Block> SHELF = blockWithItem("shelf",
            () -> new ShelfBlock(BlockBehaviour.Properties.of().mapColor(MapColor.WOOD)
                    .strength(1.5F).sound(SoundType.WOOD).noOcclusion()));

    /** Uma estante para cada madeira do vanilla (usa a textura das tabuas correspondentes). */
    public static final String[] WOODS = {"oak", "spruce", "birch", "jungle", "acacia", "dark_oak",
            "mangrove", "cherry", "bamboo", "crimson", "warped"};

    public static final List<RegistryObject<Block>> WOOD_SHELVES = new ArrayList<>();

    static {
        for (String wood : WOODS) {
            WOOD_SHELVES.add(blockWithItem("shelf_" + wood, () -> new ShelfBlock(shelfProps(wood))));
        }
    }

    private static BlockBehaviour.Properties shelfProps(String wood) {
        SoundType sound = switch (wood) {
            case "crimson", "warped" -> SoundType.NETHER_WOOD;
            case "bamboo" -> SoundType.BAMBOO_WOOD;
            case "cherry" -> SoundType.CHERRY_WOOD;
            default -> SoundType.WOOD;
        };
        return BlockBehaviour.Properties.of().mapColor(MapColor.WOOD)
                .strength(1.5F).sound(sound).noOcclusion();
    }

    /** Todas as estantes (a generica + uma por madeira): o mesmo block entity serve para todas. */
    private static Block[] allShelves() {
        List<Block> all = new ArrayList<>();
        all.add(SHELF.get());
        WOOD_SHELVES.forEach(shelf -> all.add(shelf.get()));
        return all.toArray(new Block[0]);
    }

    public static final RegistryObject<Block> ENERGY_CLIMATIZER = blockWithItem("climatizer_energy",
            () -> new EnergyClimatizerBlock(BlockBehaviour.Properties.of().mapColor(MapColor.METAL)
                    .strength(3.0F).sound(SoundType.METAL)));
    public static final RegistryObject<Block> WATER_CLIMATIZER = blockWithItem("climatizer_water",
            () -> new WaterClimatizerBlock(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_LIGHT_BLUE)
                    .strength(3.0F).sound(SoundType.METAL)));

    /** Melhoria de eficiencia: reduz o consumo do climatizador eletrico (ate 3 por climatizador). */
    public static final RegistryObject<Item> EFFICIENCY_UPGRADE = ITEMS.register("efficiency_upgrade",
            () -> new Item(new Item.Properties().stacksTo(16)));

    /** Termometro de parede: azul = sala selada, vermelho = nao selada. */
    public static final RegistryObject<Block> THERMOMETER = blockWithItem("thermometer",
            () -> new ThermometerBlock(BlockBehaviour.Properties.of().mapColor(MapColor.METAL)
                    .strength(0.5F).sound(SoundType.METAL).noCollission().pushReaction(PushReaction.DESTROY)));

    // =====================================================================
    //  Block entities
    // =====================================================================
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

    public static final RegistryObject<BlockEntityType<ShelfBlockEntity>> SHELF_BE =
            BLOCK_ENTITIES.register("shelf",
                    () -> BlockEntityType.Builder.of(ShelfBlockEntity::new, allShelves()).build(null));

    public static final RegistryObject<BlockEntityType<EnergyClimatizerBlockEntity>> ENERGY_CLIMATIZER_BE =
            BLOCK_ENTITIES.register("climatizer_energy",
                    () -> BlockEntityType.Builder.of(EnergyClimatizerBlockEntity::new, ENERGY_CLIMATIZER.get()).build(null));

    public static final RegistryObject<BlockEntityType<WaterClimatizerBlockEntity>> WATER_CLIMATIZER_BE =
            BLOCK_ENTITIES.register("climatizer_water",
                    () -> BlockEntityType.Builder.of(WaterClimatizerBlockEntity::new, WATER_CLIMATIZER.get()).build(null));

    public static final RegistryObject<BlockEntityType<EnergyConduitBlockEntity>> ENERGY_CONDUIT_BE =
            BLOCK_ENTITIES.register("energy_conduit",
                    () -> BlockEntityType.Builder.of(EnergyConduitBlockEntity::new, ENERGY_CONDUIT.get()).build(null));

    public static final RegistryObject<BlockEntityType<FluidConduitBlockEntity>> FLUID_CONDUIT_BE =
            BLOCK_ENTITIES.register("fluid_conduit",
                    () -> BlockEntityType.Builder.of(FluidConduitBlockEntity::new, FLUID_CONDUIT.get()).build(null));

    public static final RegistryObject<BlockEntityType<ThermometerBlockEntity>> THERMOMETER_BE =
            BLOCK_ENTITIES.register("thermometer",
                    () -> BlockEntityType.Builder.of(ThermometerBlockEntity::new, THERMOMETER.get()).build(null));

    // =====================================================================
    //  Menus
    // =====================================================================
    public static final RegistryObject<MenuType<CoolerBoxMenu>> COOLER_BOX_MENU = MENUS.register("cooler_box",
            () -> new MenuType<>(CoolerBoxMenu::new, FeatureFlags.DEFAULT_FLAGS));

    public static final RegistryObject<MenuType<FridgeMenu>> FRIDGE_MENU = MENUS.register("fridge",
            () -> new MenuType<>(FridgeMenu::new, FeatureFlags.DEFAULT_FLAGS));

    public static final RegistryObject<MenuType<EnergyClimatizerMenu>> ENERGY_CLIMATIZER_MENU =
            MENUS.register("climatizer_energy",
                    () -> new MenuType<>(EnergyClimatizerMenu::new, FeatureFlags.DEFAULT_FLAGS));

    public static final RegistryObject<MenuType<WaterClimatizerMenu>> WATER_CLIMATIZER_MENU =
            MENUS.register("climatizer_water",
                    () -> new MenuType<>(WaterClimatizerMenu::new, FeatureFlags.DEFAULT_FLAGS));

    // =====================================================================
    //  Aba criativa (lista todos os itens registrados, na ordem de registro)
    // =====================================================================
    public static final RegistryObject<CreativeModeTab> MAIN_TAB = TABS.register("main",
            () -> CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup." + ID))
                    .icon(() -> new ItemStack(COOLER_BOX_ITEM.get()))
                    .displayItems((params, output) ->
                            ITEMS.getEntries().forEach(item -> output.accept(item.get())))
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
