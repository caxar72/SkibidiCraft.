package ru.skibidicraft;

import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;

public record LaserActionPayload(int action) implements CustomPayload {
    public static final Id<LaserActionPayload> ID = new Id<>(Identifier.of(SkibidiCraft.MOD_ID, "laser_action"));
    public static final PacketCodec<RegistryByteBuf, LaserActionPayload> CODEC =
            PacketCodec.tuple(PacketCodecs.VAR_INT, LaserActionPayload::action, LaserActionPayload::new);

    @Override
    public Id<? extends CustomPayload> getId() {
        return ID;
    }
}
