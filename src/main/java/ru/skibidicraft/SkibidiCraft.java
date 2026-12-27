package ru.skibidicraft;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.EquippableComponent;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.Item;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.item.equipment.EquipmentAsset;
import net.minecraft.item.equipment.EquipmentAssetKeys;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.RaycastContext;
import net.minecraft.util.hit.BlockHitResult;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public final class SkibidiCraft implements ModInitializer {
    public static final String MOD_ID = "skibidicraft";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    public static final RegistryKey<EquipmentAsset> LASER_BACKPACK_ASSET =
            RegistryKey.of(EquipmentAssetKeys.REGISTRY_KEY, Identifier.of(MOD_ID, "laser_backpack"));

    public static final Item LASER_SWORD = register("laser_sword", new LaserSwordItem(settings("laser_sword")));

    public static final Item LASER_BACKPACK = register(
            "laser_backpack",
            new Item(settings("laser_backpack").component(
                    DataComponentTypes.EQUIPPABLE,
                    EquippableComponent.builder(EquipmentSlot.CHEST)
                            .model(LASER_BACKPACK_ASSET)
                            .build()
            ))
    );

    private static final Set<UUID> DEPLOYED_BACKPACKS = ConcurrentHashMap.newKeySet();

    private static Item.Settings settings(String name) {
        Identifier id = Identifier.of(MOD_ID, name);
        RegistryKey<Item> key = RegistryKey.of(RegistryKeys.ITEM, id);
        return new Item.Settings().registryKey(key);
    }

    private static Item register(String name, Item item) {
        return Registry.register(Registries.ITEM,
                RegistryKey.of(RegistryKeys.ITEM, Identifier.of(MOD_ID, name)), item);
    }

    public static boolean isDeployed(UUID playerId) {
        return DEPLOYED_BACKPACKS.contains(playerId);
    }

    private static boolean hasBackpack(ServerPlayerEntity player) {
        return player.getEquippedStack(EquipmentSlot.CHEST).isOf(LASER_BACKPACK);
    }

    private static void fireLaser(ServerPlayerEntity player, ServerWorld world, boolean left) {
        if (!hasBackpack(player) || !isDeployed(player.getUuid())) return;

        Vec3d start = player.getCameraPosVec(1.0F);
        Vec3d direction = player.getRotationVec(1.0F).normalize();
        Vec3d maxEnd = start.add(direction.multiply(28.0));
        BlockHitResult blockHit = world.raycast(new RaycastContext(
                start, maxEnd, RaycastContext.ShapeType.COLLIDER,
                RaycastContext.FluidHandling.NONE, player));
        Vec3d end = blockHit.getPos();

        // Find the closest living entity intersected by the beam before the block hit.
        Box searchBox = player.getBoundingBox().stretch(direction.multiply(28.0)).expand(1.0);
        LivingEntity closest = null;
        double closestDistance = start.squaredDistanceTo(end);
        for (var entity : world.getOtherEntities(player, searchBox,
                entity -> entity instanceof LivingEntity living && living.isAlive() && !living.isSpectator())) {
            var intersection = entity.getBoundingBox().expand(0.35).raycast(start, end);
            if (intersection.isPresent()) {
                double distance = start.squaredDistanceTo(intersection.get());
                if (distance < closestDistance) {
                    closestDistance = distance;
                    closest = (LivingEntity) entity;
                    end = intersection.get();
                }
            }
        }

        if (closest != null) {
            closest.damage(world, player.getDamageSources().playerAttack(player), left ? 8.0F : 9.0F);
            closest.setOnFireFor(2);
        }

        // A bright, visible beam made from particles; the two barrels have different colours.
        double distance = Math.sqrt(start.squaredDistanceTo(end));
        int steps = Math.max(2, (int) (distance * 3.0));
        for (int i = 0; i <= steps; i++) {
            Vec3d point = start.lerp(end, (double) i / steps);
            if (left) {
                world.spawnParticles(ParticleTypes.SOUL_FIRE_FLAME, point.x, point.y, point.z, 1, 0.015, 0.015, 0.015, 0.001);
                world.spawnParticles(ParticleTypes.END_ROD, point.x, point.y, point.z, 1, 0, 0, 0, 0);
            } else {
                world.spawnParticles(ParticleTypes.FLAME, point.x, point.y, point.z, 1, 0.015, 0.015, 0.015, 0.001);
                world.spawnParticles(ParticleTypes.CRIT, point.x, point.y, point.z, 1, 0, 0, 0, 0);
            }
        }
        world.playSound(null, player.getX(), player.getY(), player.getZ(),
                net.minecraft.sound.SoundEvents.ENTITY_BLAZE_SHOOT,
                net.minecraft.sound.SoundCategory.PLAYERS, 0.7F, left ? 1.25F : 0.9F);
    }

    @Override
    public void onInitialize() {
        PayloadTypeRegistry.playC2S().register(LaserActionPayload.ID, LaserActionPayload.CODEC);
        ServerPlayNetworking.registerGlobalReceiver(LaserActionPayload.ID, (payload, context) -> {
            ServerPlayerEntity player = context.player();
            if (!hasBackpack(player)) {
                DEPLOYED_BACKPACKS.remove(player.getUuid());
                return;
            }
            ServerWorld world = (ServerWorld) player.getWorld();
            switch (payload.action()) {
                case 0 -> {
                    if (!DEPLOYED_BACKPACKS.remove(player.getUuid())) {
                        DEPLOYED_BACKPACKS.add(player.getUuid());
                    }
                    player.sendMessage(net.minecraft.text.Text.literal(
                            isDeployed(player.getUuid()) ? "§aЛазерные пушки выдвинуты" : "§7Лазерные пушки убраны"), true);
                }
                case 1 -> fireLaser(player, world, true);
                case 2 -> fireLaser(player, world, false);
                default -> LOGGER.warn("Unknown laser action: {}", payload.action());
            }
        });
        LOGGER.info("SkibidiCraft loaded: laser sword and functional laser backpack registered.");
    }
}
