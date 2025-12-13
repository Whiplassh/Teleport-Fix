package net.whipplash.TeleportFix.network;

import com.example.teleportfx.TeleportEffectsMod;
import net.minecraft.core.Registry;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.simple.SimpleChannel;

public class NetworkHandler {
    private static final String PROTOCOL = "1";
    public static SimpleChannel CHANNEL;

    public static void init() {
        CHANNEL = NetworkRegistry.newSimpleChannel(
                new net.minecraft.resources.ResourceLocation(TeleportEffectsMod.MODID, "main"),
                () -> PROTOCOL, PROTOCOL::equals, PROTOCOL::equals
        );

        CHANNEL.registerMessage(0, PacketSendSelectedTheme.class,
                PacketSendSelectedTheme::encode, PacketSendSelectedTheme::decode,
                PacketSendSelectedTheme::handle);
    }
}
