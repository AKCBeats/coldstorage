package com.coldstorage.config;

import net.minecraftforge.common.ForgeConfigSpec;

/**
 * Configuracao COMMON (arquivo config/coldstorage-common.toml).
 * Todos os tempos sao em TICKS (20 ticks = 1 segundo; 144000 ticks = 2 horas reais).
 * "Fator" de apodrecimento: 1.0 = velocidade normal do Spoiled; 0.5 = 2x mais lento; 0.333 = 3x mais lento.
 */
public final class ColdConfig {
    public static final ForgeConfigSpec SPEC;

    // ---- Cooler box / geladeira ----
    public static final ForgeConfigSpec.IntValue ICE_TICKS;
    public static final ForgeConfigSpec.IntValue PACKED_ICE_TICKS;
    public static final ForgeConfigSpec.IntValue BLUE_ICE_TICKS;

    public static final ForgeConfigSpec.IntValue FRIDGE_FE_PER_TICK;
    public static final ForgeConfigSpec.IntValue FRIDGE_CAPACITY;
    public static final ForgeConfigSpec.IntValue FRIDGE_MAX_RECEIVE;

    // ---- Adega (sala selada) ----
    public static final ForgeConfigSpec.IntValue ROOM_MAX_VOLUME;
    public static final ForgeConfigSpec.IntValue ROOM_MAX_SPAN;
    public static final ForgeConfigSpec.IntValue ROOM_SCAN_INTERVAL;
    public static final ForgeConfigSpec.DoubleValue ROOM_ONLY_FACTOR;

    public static final ForgeConfigSpec.DoubleValue WATER_CLIMATIZER_FACTOR;
    public static final ForgeConfigSpec.IntValue WATER_CLIMATIZER_CAPACITY;
    public static final ForgeConfigSpec.IntValue WATER_CLIMATIZER_MB_PER_SECOND;

    public static final ForgeConfigSpec.DoubleValue ENERGY_CLIMATIZER_FACTOR;
    public static final ForgeConfigSpec.IntValue ENERGY_CLIMATIZER_FE_PER_TICK;
    public static final ForgeConfigSpec.IntValue ENERGY_CLIMATIZER_CAPACITY;
    public static final ForgeConfigSpec.IntValue ENERGY_CLIMATIZER_MAX_RECEIVE;
    public static final ForgeConfigSpec.IntValue ENERGY_UPGRADE_REDUCTION_PERCENT;
    public static final ForgeConfigSpec.IntValue THERMOMETER_SCAN_INTERVAL;
    public static final ForgeConfigSpec.IntValue DOOR_AUTO_CLOSE_TICKS;

    static {
        ForgeConfigSpec.Builder b = new ForgeConfigSpec.Builder();

        b.comment("Cooler box").push("cooler_box");
        ICE_TICKS = b.comment("Quanto frio 1 gelo comum (e qualquer item da tag coldstorage:coolants sem valor proprio) gera, em ticks.",
                        "Padrao: 144000 = 2 horas reais.")
                .defineInRange("iceTicks", 144_000, 20, Integer.MAX_VALUE);
        PACKED_ICE_TICKS = b.comment("Frio gerado por 1 gelo compactado, em ticks. Padrao: 432000 = 6 horas reais.")
                .defineInRange("packedIceTicks", 432_000, 20, Integer.MAX_VALUE);
        BLUE_ICE_TICKS = b.comment("Frio gerado por 1 gelo azul, em ticks. Padrao: 864000 = 12 horas reais.")
                .defineInRange("blueIceTicks", 864_000, 20, Integer.MAX_VALUE);
        b.pop();

        b.comment("Fridge (Forge Energy)").push("fridge");
        FRIDGE_FE_PER_TICK = b.comment("FE consumido por tick enquanto a geladeira esta resfriando.")
                .defineInRange("fePerTick", 10, 1, 1_000_000);
        FRIDGE_CAPACITY = b.comment("Buffer interno de energia (FE).")
                .defineInRange("capacity", 20_000, 1, Integer.MAX_VALUE);
        FRIDGE_MAX_RECEIVE = b.comment("Maximo de FE aceito por tick (por operacao de insercao).")
                .defineInRange("maxReceive", 500, 1, Integer.MAX_VALUE);
        b.pop();

        b.comment("Adega: sala selada com estantes e climatizadores").push("cellar");
        ROOM_MAX_VOLUME = b.comment("Maximo de blocos de ar/interior que a sala pode ter (limita o custo do calculo e vazamentos).")
                .defineInRange("maxVolume", 2000, 8, 100_000);
        ROOM_MAX_SPAN = b.comment("Maior extensao da sala em qualquer eixo, em blocos.")
                .defineInRange("maxSpan", 24, 3, 128);
        ROOM_SCAN_INTERVAL = b.comment("De quantos em quantos ticks cada estante reavalia a sala. 100 = 5 segundos.")
                .defineInRange("scanIntervalTicks", 100, 20, 12_000);
        ROOM_ONLY_FACTOR = b.comment("Fator de apodrecimento numa sala selada SEM climatizador ligado.",
                        "1.0 = normal (a sala sozinha nao ajuda). 0.8 = 20% mais lento, etc.")
                .defineInRange("roomOnlyFactor", 1.0D, 0.0D, 1.0D);

        WATER_CLIMATIZER_FACTOR = b.comment("Fator com um climatizador a AGUA ligado na sala. 0.5 = 2x mais lento.")
                .defineInRange("waterClimatizerFactor", 0.5D, 0.0D, 1.0D);
        WATER_CLIMATIZER_CAPACITY = b.comment("Tanque do climatizador a agua, em mB.")
                .defineInRange("waterClimatizerCapacity", 8_000, 1_000, 1_000_000);
        WATER_CLIMATIZER_MB_PER_SECOND = b.comment("Consumo de agua do climatizador, em mB por segundo (aproximado).")
                .defineInRange("waterClimatizerMbPerSecond", 5, 1, 20);

        ENERGY_CLIMATIZER_FACTOR = b.comment("Fator com um climatizador ELETRICO ligado na sala. 0.3333 = 3x mais lento.")
                .defineInRange("energyClimatizerFactor", 0.3333D, 0.0D, 1.0D);
        ENERGY_CLIMATIZER_FE_PER_TICK = b.comment("FE consumido por tick pelo climatizador eletrico.")
                .defineInRange("energyClimatizerFePerTick", 20, 1, 1_000_000);
        ENERGY_CLIMATIZER_CAPACITY = b.comment("Buffer de energia do climatizador eletrico (FE).")
                .defineInRange("energyClimatizerCapacity", 10_000, 1, Integer.MAX_VALUE);
        ENERGY_CLIMATIZER_MAX_RECEIVE = b.comment("Maximo de FE aceito por insercao no climatizador eletrico.")
                .defineInRange("energyClimatizerMaxReceive", 500, 1, Integer.MAX_VALUE);
        ENERGY_UPGRADE_REDUCTION_PERCENT = b.comment("Quanto CADA melhoria de eficiencia instalada (ate 3) reduz o consumo do climatizador eletrico, em %.",
                        "O consumo nunca cai abaixo de 1 FE/tick.")
                .defineInRange("energyUpgradeReductionPercent", 20, 1, 30);
        THERMOMETER_SCAN_INTERVAL = b.comment("De quantos em quantos ticks o termometro reavalia a sala (e troca a cor). 40 = 2 segundos.")
                .defineInRange("thermometerScanIntervalTicks", 40, 10, 1_200);
        DOOR_AUTO_CLOSE_TICKS = b.comment("Depois de quantos ticks a Porta Selada fecha sozinha. 20 = 1 segundo.")
                .defineInRange("sealedDoorAutoCloseTicks", 20, 5, 1_200);
        b.pop();

        SPEC = b.build();
    }

    private ColdConfig() {}
}
