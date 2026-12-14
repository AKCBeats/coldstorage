package com.coldstorage.util;

import com.coldstorage.ColdStorage;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

public final class FoodRules {
    /** Itens extras aceitos nas estantes alem dos comestiveis (datapack pode ampliar). */
    public static final TagKey<Item> SHELF_FOOD_EXTRAS =
            TagKey.create(Registries.ITEM, new ResourceLocation(ColdStorage.MOD_ID, "shelf_food"));

    private FoodRules() {}

    /** "Qualquer comida": itens comestiveis + os da tag coldstorage:shelf_food. */
    public static boolean isShelfFood(ItemStack stack) {
        return !stack.isEmpty() && (stack.isEdible() || stack.is(SHELF_FOOD_EXTRAS));
    }
}
