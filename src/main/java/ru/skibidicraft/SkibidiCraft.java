
package ru.skibidicraft;

import net.fabricmc.api.ModInitializer;
import net.minecraft.item.Item;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.util.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class SkibidiCraft implements ModInitializer {

    public static final String MOD_ID = "skibidicraft";

    public static final Logger LOGGER =
            LoggerFactory.getLogger(MOD_ID);

    public static final Item LASER_SWORD = register(
            "laser_sword",
            LaserSwordItem::new
    );

    private static Item register(
            String name,
            java.util.function.Function<Item.Settings, Item> factory
    ) {
        Identifier id = Identifier.of(MOD_ID, name);

        RegistryKey<Item> key =
                RegistryKey.of(RegistryKeys.ITEM, id);

        Item.Settings settings =
                new Item.Settings().registryKey(key);

        return Registry.register(
                Registries.ITEM,
                key,
                factory.apply(settings)
        );
    }

    @Override
    public void onInitialize() {
        LOGGER.info("SkibidiCraft loaded!");
    }
}

