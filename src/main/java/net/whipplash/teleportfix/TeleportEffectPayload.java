package net.whipplash.teleportfix;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.minecraft.world.phys.Vec3;

/** One complete effect, rather than hundreds of independently culled particle packets. */
public record TeleportEffectPayload(Identifier dimension, Vec3 position, int theme, boolean departing)
        implements CustomPacketPayload {
    public static final Type<TeleportEffectPayload> ID = new Type<>(TeleportFix.id("effect"));
    public static final StreamCodec<RegistryFriendlyByteBuf, TeleportEffectPayload> CODEC = new StreamCodec<>() {
        @Override
        public TeleportEffectPayload decode(RegistryFriendlyByteBuf buf) {
            return new TeleportEffectPayload(buf.readIdentifier(),
                    new Vec3(buf.readDouble(), buf.readDouble(), buf.readDouble()),
                    buf.readVarInt(), buf.readBoolean());
        }

        @Override
        public void encode(RegistryFriendlyByteBuf buf, TeleportEffectPayload value) {
            buf.writeIdentifier(value.dimension());
            buf.writeDouble(value.position().x);
            buf.writeDouble(value.position().y);
            buf.writeDouble(value.position().z);
            buf.writeVarInt(value.theme());
            buf.writeBoolean(value.departing());
        }
    };

    @Override
    public Type<? extends CustomPacketPayload> type() { return ID; }
}
