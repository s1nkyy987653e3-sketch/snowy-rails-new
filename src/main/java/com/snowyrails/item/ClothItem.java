package com.snowyrails.item;

import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.ItemStack;

/**
 * Clothing piece of a warm set. tier 0 = ushanka (a hat that completes any set).
 * A full set (coat + ushanka) gives its tier; a partial set counts as the previous tier.
 */
public class ClothItem extends ArmorItem {

    private final int tier;

    public ClothItem(int tier, ArmorItem.Type type, ArmorMaterial material, Properties properties) {
        super(material, type, properties);
        this.tier = tier;
    }

    public int getTier() {
        return tier;
    }

    public static int tierOf(ItemStack stack) {
        return stack.getItem() instanceof ClothItem cloth ? cloth.getTier() : -1;
    }
}
