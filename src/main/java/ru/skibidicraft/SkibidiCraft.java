
package ru.skibidicraft;

import net.fabricmc.api.ModInitializer;
import net.minecraft.item.Item;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class SkibidiCraft implements ModInitializer {

    public static final String MOD_ID = "skibidicraft";

    public static final Logger LOGGER =
            LoggerFactory.getLogger(MOD_ID);

    public static final Item LASER_SWORD = register(
            "laser_sword",
            new LaserSwordItem(
                    net.minecraft.item.ToolMaterial.DIAMOND
                            .applySwordSettings(
                                    new Item.Settings().maxCount(1),
                                    3.0F,
                                    -2.4F
                            )
            )
    );

    private static Item register(String name, Item item) {
        return Registry.register(
                Registries.ITEM,
                Identifier.of(MOD_ID, name),
                item
        );
    }

    @Override
    public void onInitialize() {
        LOGGER.info("SkibidiCraft loaded!");
    }
}
