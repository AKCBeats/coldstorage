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
        MutableComponent text = Component.translatable("message.coldstorage.thermometer.sealed", percent);
        if (info.bestRemainingTicks() >= 0L) {
            text.append(Component.translatable("message.coldstorage.thermometer.cooling",
                    TimeText.format(info.bestRemainingTicks()), info.bestName()));
        } else {
            text.append(Component.translatable("message.coldstorage.thermometer.no_climatizer"));
        }
        return text;
    }
}
