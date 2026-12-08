package com.coldstorage;

import com.coldstorage.config.ColdConfig;
import com.coldstorage.registry.ModRegistry;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

@Mod(ColdStorage.MOD_ID)
public class ColdStorage {
    public static final String MOD_ID = "coldstorage";

    public ColdStorage() {
        IEventBus modBus = FMLJavaModLoadingContext.get().getModEventBus();
        ModRegistry.register(modBus);
        ModLoadingContext.get().registerConfig(ModConfig.Type.COMMON, ColdConfig.SPEC);
    }
}
