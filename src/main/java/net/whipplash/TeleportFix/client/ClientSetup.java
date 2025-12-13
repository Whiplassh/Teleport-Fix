package net.whipplash.TeleportFix.client;

import net.minecraft.client.KeyMapping;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.InputEvent;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import org.lwjgl.glfw.GLFW;

import net.whipplash.TeleportFix.TeleportEffectsMod;

@Mod.EventBusSubscriber(modid = TeleportEffectsMod.MODID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public class ClientSetup {

    public static final KeyMapping OPEN_MENU = new KeyMapping(
            "key.teleportfix.open_menu", GLFW.GLFW_KEY_U, "key.categories.teleportfix"
    );

    public static void init() {
        FMLJavaModLoadingContext.get().getModEventBus().addListener(ClientSetup::onRegisterKeyMappings);
        MinecraftForge.EVENT_BUS.register(new ClientSetup());
    }

    public static void onRegisterKeyMappings(RegisterKeyMappingsEvent ev) {
        ev.register(OPEN_MENU);
    }

    @SubscribeEvent
    public void onKey(InputEvent.Key ev) {
        if (OPEN_MENU.consumeClick()) {
            var pl = net.minecraft.client.Minecraft.getInstance().player;
            if (pl != null) {
                net.minecraft.client.Minecraft.getInstance().setScreen(new ColorSelectionScreen(pl));
            }
        }
    }
}