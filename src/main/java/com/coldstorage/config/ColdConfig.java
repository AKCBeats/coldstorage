package com.coldstorage.config;

import net.minecraftforge.common.ForgeConfigSpec;

/**
 * Configuracao COMMON (arquivo config/coldstorage-common.toml).
 * Todos os tempos sao em TICKS (20 ticks = 1 segundo; 144000 ticks = 2 horas reais).
 */
public final class ColdConfig {
    public static final ForgeConfigSpec SPEC;

    public static final ForgeConfigSpec.IntValue ICE_TICKS;
    public static final ForgeConfigSpec.IntValue PACKED_ICE_TICKS;
    public static final ForgeConfigSpec.IntValue BLUE_ICE_TICKS;

    public static final ForgeConfigSpec.IntValue FRIDGE_FE_PER_TICK;
    public static final ForgeConfigSpec.IntValue FRIDGE_CAPACITY;
    public static final ForgeConfigSpec.IntValue FRIDGE_MAX_RECEIVE;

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

        SPEC = b.build();
    }

    private ColdConfig() {}
}
