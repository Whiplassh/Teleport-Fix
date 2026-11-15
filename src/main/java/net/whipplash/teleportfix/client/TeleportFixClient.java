package net.whipplash.teleportfix.client;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.minecraft.client.KeyMapping;
import net.whipplash.teleportfix.*;
import org.lwjgl.glfw.GLFW;
public class TeleportFixClient implements ClientModInitializer {
 public void onInitializeClient() {
  ClientPlayNetworking.registerGlobalReceiver(TeleportEffectPayload.ID,
          (payload, context) -> TeleportEffectRenderer.enqueue(payload));
  ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> TeleportEffectRenderer.clear());
  KeyMapping open = KeyMappingHelper.registerKeyMapping(new KeyMapping("key.teleportfx.open_menu", GLFW.GLFW_KEY_U, KeyMapping.Category.register(TeleportFix.id("general"))));
  ClientTickEvents.END_CLIENT_TICK.register(client -> {
   TeleportEffectRenderer.tick(client);
   while (open.consumeClick()) {
    if (client.player != null && client.gui.screen() == null && ClientPlayNetworking.canSend(SelectedThemePayload.ID)) client.gui.setScreen(new ColorSelectionScreen());
   }
  });
 }
}
