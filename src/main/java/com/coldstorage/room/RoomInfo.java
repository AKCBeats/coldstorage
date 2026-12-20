package com.coldstorage.room;

import net.minecraft.network.chat.Component;

/**
 * Resultado de uma varredura de sala.
 * @param valid              sala selada e dentro dos limites
 * @param volume             quantos blocos de interior foram visitados
 * @param bestFactor         melhor fator de apodrecimento entre os climatizadores LIGADOS (1.0 se nenhum)
 * @param bestRemainingTicks quanto tempo (ticks) o melhor climatizador ainda aguenta; -1 se nao ha nenhum ligado
 * @param bestName           nome do melhor climatizador (vazio se nao ha)
 * @param message            texto explicando o resultado (usado nas mensagens ao jogador)
 */
public record RoomInfo(boolean valid, int volume, double bestFactor, long bestRemainingTicks,
                       Component bestName, Component message) {

    /** Sala selada E com pelo menos um climatizador ligado (so assim ela esta "gelada"). */
    public boolean cooled() {
        return valid && bestRemainingTicks >= 0L;
    }

    public static RoomInfo invalid(Component message) {
        return new RoomInfo(false, 0, 1.0D, -1L, Component.empty(), message);
    }
}
