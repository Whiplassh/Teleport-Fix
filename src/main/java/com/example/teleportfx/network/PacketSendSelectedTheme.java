package net.whipplash.TeleportFix.network;

import com.example.teleportfx.PlayerEffectSettings;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;
import java.util.function.Supplier;

public class PacketSendSelectedTheme {
    private final int index;
    public PacketSendSelectedTheme(int i) { index = i; }

    public static void encode(PacketSendSelectedTheme m, net.minecraft.network.FriendlyByteBuf b) {
        b.writeInt(m.index);
    }

    public static PacketSendSelectedTheme decode(net.minecraft.network.FriendlyByteBuf b) {
        return new PacketSendSelectedTheme(b.readInt());
    }

    public static void handle(PacketSendSelectedTheme m, Supplier<NetworkEvent.Context> c) {
        c.get().enqueueWork(() -> {
            ServerPlayer p = c.get().getSender();
            if (p != null) PlayerEffectSettings.setColorTheme(p, m.index);
        });
        c.get().setPacketHandled(true);
    }
}
