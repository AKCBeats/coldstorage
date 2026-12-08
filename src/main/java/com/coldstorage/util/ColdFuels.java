package com.coldstorage.util;

import com.coldstorage.ColdStorage;
import com.coldstorage.config.ColdConfig;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public final class ColdFuels {
    /** Itens aceitos no slot de gelo. Datapack pode adicionar mais itens a esta tag. */
    public static final TagKey<Item> COOLANTS =
            TagKey.create(Registries.ITEM, new ResourceLocation(ColdStorage.MOD_ID, "coolants"));

    private ColdFuels() {}

    public static boolean isCoolant(ItemStack stack) {
        return !stack.isEmpty() && stack.is(COOLANTS);
    }

    /** Ticks de frio que 1 item gera. So deve ser chamado no servidor (le a config). */
    public static int ticksFor(ItemStack stack) {
        if (!isCoolant(stack)) return 0;
        if (stack.is(Items.BLUE_ICE)) return ColdConfig.BLUE_ICE_TICKS.get();
        if (stack.is(Items.PACKED_ICE)) return ColdConfig.PACKED_ICE_TICKS.get();
        return ColdConfig.ICE_TICKS.get();
    }
}
