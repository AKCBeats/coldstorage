package com.coldstorage.blockentity;

import net.minecraft.util.Mth;
import net.minecraftforge.energy.EnergyStorage;

/** Forge Energy: aceita energia de fora, mas so o proprio bloco consome (extract externo = 0). */
public class FridgeEnergy extends EnergyStorage {
    public FridgeEnergy(int capacity, int maxReceive) {
        super(capacity, maxReceive, 0);
    }

    /** Consumo interno. Retorna true se havia energia suficiente (tudo ou nada). */
    public boolean consume(int amount) {
        if (energy < amount) return false;
        energy -= amount;
        return true;
    }

    public void setEnergy(int value) {
        this.energy = Mth.clamp(value, 0, capacity);
    }
}
