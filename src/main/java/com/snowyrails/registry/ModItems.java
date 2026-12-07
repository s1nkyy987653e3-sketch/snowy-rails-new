package com.snowyrails.registry;

import com.snowyrails.SnowyRailsMod;
import com.snowyrails.item.ClothItem;
import com.snowyrails.item.GunItem;
import com.snowyrails.item.MedkitItem;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraftforge.common.ForgeMod;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

import java.util.EnumMap;
import java.util.UUID;

/** Items: weapons, ammo, medkit, canned food and the four clothing pieces. */
public final class ModItems {

    private ModItems() {}

    public static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(ForgeRegistries.ITEMS, SnowyRailsMod.MODID);

    // ---------- clothing materials ----------
    private static ArmorMaterial clothMaterial(String name, int durability, int defense, float toughness) {
        return new ArmorMaterial() {
            @Override
            public int getDurabilityForType(ArmorItem.Type type) {
                return durability;
            }

            @Override
            public int getDefenseForType(ArmorItem.Type type) {
                return defense;
            }

            @Override
            public int getEnchantmentValue() {
                return 0;
            }

            @Override
            public SoundEvent getEquipSound() {
                return SoundEvents.ARMOR_EQUIP_LEATHER;
            }

            @Override
            public Ingredient getRepairIngredient() {
                return Ingredient.of(net.minecraft.world.item.Items.LEATHER);
            }

            @Override
            public float getToughness() {
                return toughness;
            }

            @Override
            public float getKnockbackResistance() {
                return 0.0F;
            }

            @Override
            public String getName() {
                return name;
            }
        };
    }

    private static final ArmorMaterial CLOTH_T1 = clothMaterial("snowyrails_t1", 80, 2, 0.0F);
    private static final ArmorMaterial CLOTH_T2 = clothMaterial("snowyrails_t2", 140, 4, 0.5F);
    private static final ArmorMaterial CLOTH_T3 = clothMaterial("snowyrails_t3", 240, 6, 1.0F);
    private static final ArmorMaterial USHANKA_MAT = clothMaterial("snowyrails_ushanka", 60, 1, 0.0F);

    // ---------- clothing (4 items) ----------
    public static final RegistryObject<Item> COAT_T1 = ITEMS.register("coat_t1",
            () -> new ClothItem(1, ArmorItem.Type.CHESTPLATE, CLOTH_T1, new Item.Properties()));
    public static final RegistryObject<Item> COAT_T2 = ITEMS.register("coat_t2",
            () -> new ClothItem(2, ArmorItem.Type.CHESTPLATE, CLOTH_T2, new Item.Properties()));
    public static final RegistryObject<Item> COAT_T3 = ITEMS.register("coat_t3",
            () -> new ClothItem(3, ArmorItem.Type.CHESTPLATE, CLOTH_T3, new Item.Properties()));
    public static final RegistryObject<Item> USHANKA = ITEMS.register("ushanka",
            () -> new ClothItem(0, ArmorItem.Type.HELMET, USHANKA_MAT, new Item.Properties()));

    // ---------- weapons / supplies ----------
    public static final RegistryObject<Item> PISTOL = ITEMS.register("pistol",
            () -> new GunItem(true, new Item.Properties().stacksTo(1)));
    public static final RegistryObject<Item> RIFLE = ITEMS.register("rifle",
            () -> new GunItem(false, new Item.Properties().stacksTo(1)));
    public static final RegistryObject<Item> AMMO = ITEMS.register("ammo",
            () -> new Item(new Item.Properties().stacksTo(
                    com.snowyrails.config.SnowyRailsConfig.SERVER.ammoStack.get())));
    public static final RegistryObject<Item> MEDKIT = ITEMS.register("medkit",
            () -> new MedkitItem(new Item.Properties().stacksTo(4)));
            public static final RegistryObject<Item> CANNED_FOOD = ITEMS.register("canned_food",
            () -> new Item(new Item.Properties()
                    .food(new FoodProperties.Builder().nutrition(6).saturationMod(0.4F).build())));

    /** The 4 clothing pieces as a set helper for loot tables. */
    public static ItemStack[] fullSet(int tier) {
        return switch (tier) {
            case 2 -> new ItemStack[]{COAT_T2.get(), USHANKA.get()};
            case 3 -> new ItemStack[]{COAT_T3.get(), USHANKA.get()};
            default -> new ItemStack[]{COAT_T1.get(), USHANKA.get()};
        };
    }
}
