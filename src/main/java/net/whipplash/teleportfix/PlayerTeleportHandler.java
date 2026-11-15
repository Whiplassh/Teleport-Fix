package net.whipplash.teleportfix;
import java.util.*;
import net.minecraft.world.entity.LivingEntity;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.phys.*;
public final class PlayerTeleportHandler {
 private record Position(ServerLevel world, Vec3 pos) { }
 private static final Map<UUID, Position> LAST_POSITIONS = new HashMap<>();
 private static final double DIST_SQ = 25, BLOCK_RADIUS = 0.5;
 public static void forget(UUID uuid) { LAST_POSITIONS.remove(uuid); }
 public static void clear() { LAST_POSITIONS.clear(); }
 public static void tick(MinecraftServer server) {
  // Snapshot before moving passengers to prevent chained teleports in the same tick.
  Map<UUID, Position> current = new HashMap<>();
  for (ServerPlayer player : server.getPlayerList().getPlayers())
   current.put(player.getUUID(), new Position(player.level(), player.position()));
  Set<UUID> transported = new HashSet<>();
  for (ServerPlayer player : server.getPlayerList().getPlayers()) {
   Position now = current.get(player.getUUID()), previous = LAST_POSITIONS.get(player.getUUID());
   if (previous == null || transported.contains(player.getUUID())) continue;
   if (previous.world == now.world && previous.pos.distanceToSqr(now.pos) <= DIST_SQ) continue;
   AABB zone = new AABB(previous.pos.subtract(BLOCK_RADIUS, BLOCK_RADIUS, BLOCK_RADIUS), previous.pos.add(BLOCK_RADIUS, BLOCK_RADIUS, BLOCK_RADIUS));
   for (LivingEntity entity : previous.world.getEntitiesOfClass(LivingEntity.class, zone, e -> e != player && !transported.contains(e.getUUID()))) {
    Vec3 target = now.pos.add(entity.position().subtract(previous.pos));
    entity.teleportTo(now.world, target.x, target.y, target.z, Set.of(), entity.getYRot(), entity.getXRot(), true);
    transported.add(entity.getUUID());
   }
   int theme = PlayerEffectSettings.getColorTheme(player);
   spawn(previous.pos, theme, previous.world, true);
   spawn(now.pos, theme, now.world, false);
  }
  for (ServerPlayer player : server.getPlayerList().getPlayers())
   LAST_POSITIONS.put(player.getUUID(), new Position(player.level(), player.position()));
 }
    private static void spawn(Vec3 pos, int theme, ServerLevel world, boolean departing) {
        TeleportEffectPayload effect = new TeleportEffectPayload(
                world.dimension().identifier(), pos, theme, departing);
        for (ServerPlayer observer : world.players()) {
            if (observer.position().distanceToSqr(pos) <= 128 * 128
                    && ServerPlayNetworking.canSend(observer, TeleportEffectPayload.ID)) {
                ServerPlayNetworking.send(observer, effect);
            }
        }
    }
}
