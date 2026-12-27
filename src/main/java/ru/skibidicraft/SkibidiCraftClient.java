package ru.skibidicraft;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.util.InputUtil;
import net.minecraft.entity.EquipmentSlot;
import org.lwjgl.glfw.GLFW;

public final class SkibidiCraftClient implements ClientModInitializer {
    private static boolean deployed = false;
    private static boolean previousF = false;

    @Override
    public void onInitializeClient() {
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.player == null || client.getNetworkHandler() == null) {
                deployed = false;
                previousF = false;
                return;
            }

            boolean wearingBackpack = client.player.getEquippedStack(EquipmentSlot.CHEST)
                    .isOf(SkibidiCraft.LASER_BACKPACK);
            boolean fDown = InputUtil.isKeyPressed(client.getWindow().getHandle(), GLFW.GLFW_KEY_F);

            if (wearingBackpack && fDown && !previousF) {
                deployed = !deployed;
                ClientPlayNetworking.send(new LaserActionPayload(0));
                client.player.sendMessage(net.minecraft.text.Text.literal(
                        deployed ? "§eВыдвижение лазерных пушек..." : "§7Убираем лазерные пушки..."), true);
            }
            previousF = fDown;

            if (wearingBackpack && deployed && client.currentScreen == null) {
                while (client.options.attackKey.wasPressed()) {
                    ClientPlayNetworking.send(new LaserActionPayload(1));
                }
                while (client.options.useKey.wasPressed()) {
                    ClientPlayNetworking.send(new LaserActionPayload(2));
                }
            }
            if (!wearingBackpack) deployed = false;
        });
    }
}
