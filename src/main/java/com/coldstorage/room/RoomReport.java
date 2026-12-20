package com.coldstorage.room;

import com.coldstorage.util.TimeText;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;

/** Monta a mensagem de estado da sala (termometro e clique nas laterais da estante). */
public final class RoomReport {
    private RoomReport() {}

    public static Component describe(RoomInfo info) {
        if (!info.valid()) {
            return Component.translatable("message.coldstorage.thermometer.unsealed", info.message());
        }
        long percent = Math.round(RoomScanner.factorFor(info) * 100.0D);
        if (!info.cooled()) {
            // selada, mas sem climatizador funcionando: nao esta gelada (termometro vermelho)
            return Component.translatable("message.coldstorage.thermometer.warm", percent);
        }
        MutableComponent text = Component.translatable("message.coldstorage.thermometer.sealed", percent);
        text.append(Component.translatable("message.coldstorage.thermometer.cooling",
                TimeText.format(info.bestRemainingTicks()), info.bestName()));
        return text;
    }
}
