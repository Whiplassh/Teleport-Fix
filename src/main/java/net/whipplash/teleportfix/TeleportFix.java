package net.whipplash.teleportfix;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.networking.v1.*;
import net.minecraft.resources.Identifier;
public class TeleportFix implements ModInitializer {
 public static final String MOD_ID = "teleportfx";
 public static Identifier id(String path) { return Identifier.fromNamespaceAndPath(MOD_ID, path); }
 public void onInitialize() {
  PlayerEffectSettings.init();
  PayloadTypeRegistry.clientboundPlay().register(TeleportEffectPayload.ID, TeleportEffectPayload.CODEC);
  PayloadTypeRegistry.serverboundPlay().register(SelectedThemePayload.ID, SelectedThemePayload.CODEC);
  ServerPlayNetworking.registerGlobalReceiver(SelectedThemePayload.ID, (payload, context) -> {
   if (ParticleThemes.isValid(payload.index())) PlayerEffectSettings.setColorTheme(context.player(), payload.index());
  });
  ServerTickEvents.END_SERVER_TICK.register(PlayerTeleportHandler::tick);
  ServerPlayConnectionEvents.DISCONNECT.register((handler, server) -> PlayerTeleportHandler.forget(handler.player.getUUID()));
  ServerLifecycleEvents.SERVER_STOPPED.register(server -> PlayerTeleportHandler.clear());
 }
}
