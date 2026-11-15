package net.whipplash.teleportfix;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.*;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
public record SelectedThemePayload(int index) implements CustomPacketPayload {
 public static final Type<SelectedThemePayload> ID = new Type<>(TeleportFix.id("selected_theme"));
 public static final StreamCodec<RegistryFriendlyByteBuf, SelectedThemePayload> CODEC = StreamCodec.composite(ByteBufCodecs.INT, SelectedThemePayload::index, SelectedThemePayload::new);
 public Type<? extends CustomPacketPayload> type() { return ID; }
}
