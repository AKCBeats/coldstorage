package com.coldstorage.client;

import com.coldstorage.ColdStorage;
import com.coldstorage.registry.ModRegistry;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;

@Mod.EventBusSubscriber(modid = ColdStorage.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class ClientSetup {
    private ClientSetup() {}

    @SubscribeEvent
    public static void onRegisterRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(ModRegistry.SHELF_BE.get(), ShelfRenderer::new);
    }

    @SubscribeEvent
    public static void onClientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> {
            MenuScreens.register(ModRegistry.COOLER_BOX_MENU.get(), CoolerBoxScreen::new);
            MenuScreens.register(ModRegistry.FRIDGE_MENU.get(), FridgeScreen::new);
            MenuScreens.register(ModRegistry.ENERGY_CLIMATIZER_MENU.get(), EnergyClimatizerScreen::new);
            MenuScreens.register(ModRegistry.WATER_CLIMATIZER_MENU.get(), WaterClimatizerScreen::new);
        });
    }
}
