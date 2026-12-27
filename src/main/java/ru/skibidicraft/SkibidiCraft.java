package ru.skibidicraft;

import net.fabricmc.api.ModInitializer;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.EquippableComponent;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.item.Item;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.item.equipment.EquipmentAsset;
import net.minecraft.item.equipment.EquipmentAssetKeys;
import net.minecraft.util.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class SkibidiCraft implements ModInitializer {
    public static final String MOD_ID = "skibidicraft";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    public static final RegistryKey<EquipmentAsset> LASER_BACKPACK_ASSET =
            RegistryKey.of(EquipmentAssetKeys.REGISTRY_KEY,
                    Identifier.of(MOD_ID, "laser_backpack"));

    public static final Item LASER_SWORD = register(
            "laser_sword",
            new LaserSwordItem(settings("laser_sword"))
    );

    public static final Item LASER_BACKPACK = register(
            "laser_backpack",
            new Item(settings("laser_backpack").component(
                    DataComponentTypes.EQUIPPABLE,
                    EquippableComponent.builder(EquipmentSlot.CHEST)
                            .model(LASER_BACKPACK_ASSET)
                            .build()
            ))
    );

    private static Item.Settings settings(String name) {
        Identifier id = Identifier.of(MOD_ID, name);
        RegistryKey<Item> key = RegistryKey.of(RegistryKeys.ITEM, id);
        return new Item.Settings().registryKey(key);
    }

    private static Item register(String name, Item item) {
        return Registry.register(Registries.ITEM,
                RegistryKey.of(RegistryKeys.ITEM, Identifier.of(MOD_ID, name)),
                item);
    }

    @Override
    public void onInitialize() {
        LOGGER.info("SkibidiCraft loaded: laser sword and laser backpack registered.");
    }
}
