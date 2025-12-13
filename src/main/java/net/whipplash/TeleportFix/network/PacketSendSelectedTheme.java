package net.whipplash.TeleportFix.network;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.whipplash.TeleportFix.TeleportEffectsMod;


public record PacketSendSelectedTheme(int index) implements CustomPacketPayload {


    public static final ResourceLocation ID =
            ResourceLocation.fromNamespaceAndPath(TeleportEffectsMod.MODID, "send_selected_theme");

    public static final Type<PacketSendSelectedTheme> TYPE = new Type<>(ID);

    public static final StreamCodec<ByteBuf, PacketSendSelectedTheme> STREAM_CODEC =
            StreamCodec.composite(
                    ByteBufCodecs.VAR_INT, PacketSendSelectedTheme::index,
                    PacketSendSelectedTheme::new
            );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}