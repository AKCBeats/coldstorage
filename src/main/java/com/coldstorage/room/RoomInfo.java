package com.coldstorage.room;

import net.minecraft.network.chat.Component;

/**
 * Resultado de uma varredura de sala.
 * @param valid         sala selada e dentro dos limites
 * @param volume        quantos blocos de interior foram visitados
 * @param bestFactor    melhor fator de apodrecimento entre os climatizadores LIGADOS (1.0 se nenhum)
 * @param message       texto explicando o resultado (usado nas mensagens ao jogador)
 */
public record RoomInfo(boolean valid, int volume, double bestFactor, Component message) {

    public static RoomInfo invalid(Component message) {
        return new RoomInfo(false, 0, 1.0D, message);
    }
}
