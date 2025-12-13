package net.whipplash.TeleportFix;

import net.whipplash.TeleportFix.client.ColorSelectionScreen;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.HashMap;
import java.util.List;
import java.util.UUID;

@Mod.EventBusSubscriber(modid = TeleportEffectsMod.MODID)
public class PlayerTeleportHandler {
    private static final HashMap<UUID, Vec3> lastPositions = new HashMap<>();
    private static final double DIST_SQ = 25;
    private static final double BLOCK_RADIUS = 0.5; // охват блока
    private static final double COVER = 2.5;

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent ev) {
        if (!(ev.player instanceof ServerPlayer p) || ev.phase != TickEvent.Phase.END) return;

        Vec3 now = p.position();
        Vec3 prev = lastPositions.get(p.getUUID());

        if (prev != null && prev.distanceToSqr(now) > DIST_SQ) {
            ServerLevel lvl = p.serverLevel();
            int idx = PlayerEffectSettings.getColorTheme(p);
            var theme = ColorSelectionScreen.THEMES[idx];


            AABB teleportZone = new AABB(prev.x - BLOCK_RADIUS, prev.y - BLOCK_RADIUS, prev.z - BLOCK_RADIUS,
                    prev.x + BLOCK_RADIUS, prev.y + BLOCK_RADIUS, prev.z + BLOCK_RADIUS);


            List<LivingEntity> toTeleport = lvl.getEntitiesOfClass(LivingEntity.class, teleportZone,
                    e -> !e.getUUID().equals(p.getUUID()));
            for (LivingEntity ent : toTeleport) {
                double dx = ent.getX() - prev.x;
                double dy = ent.getY() - prev.y;
                double dz = ent.getZ() - prev.z;
                ent.teleportTo(now.x + dx, now.y + dy, now.z + dz);
            }


            spawn(prev, theme, lvl, true);
            spawn(now, theme, lvl, false);
        }
        lastPositions.put(p.getUUID(), now);
    }

    private static void spawn(Vec3 pos, ColorSelectionScreen.ParticleTheme th,
                              ServerLevel lvl, boolean departing) {
        if ("None".equalsIgnoreCase(th.name())) {
            return;
        }
        double startRadius = departing ? COVER : 0.5;
        double endRadius = departing ? COVER * 1.2 : COVER;
        for (int ring = 0; ring < 5; ring++) {
            double rad = startRadius + ring * ((endRadius - startRadius) / 4);
            int cnt = 80 + ring * 20;
            for (int i = 0; i < cnt; i++) {
                double ang = 2 * Math.PI * i / cnt;
                double dx = Math.cos(ang) * rad, dz = Math.sin(ang) * rad;
                lvl.sendParticles(th.mainParticle(),
                        pos.x + dx, pos.y + 1 + (departing ? 0 : endRadius - rad), pos.z + dz,
                        1, dx * 0.1, 0.15 * (departing ? 1 : -1), dz * 0.1, 0.1);
                if (ring % 2 == 0) {
                    ParticleOptions extra = th.additionalParticles()[lvl.random.nextInt(th.additionalParticles().length)];
                    lvl.sendParticles(extra,
                            pos.x + dx * 0.9, pos.y + 1 + (departing ? 0.2 : endRadius - rad + 0.2), pos.z + dz * 0.9,
                            1, dx * 0.05, 0.1 * (departing ? 1 : -1), dz * 0.05, 0.05);
                }
            }
        }
        if (th.sound() != null) {
            lvl.playSound(null, pos.x, pos.y, pos.z,
                    th.sound(), net.minecraft.sounds.SoundSource.PLAYERS,
                    1f, departing ? 0.9f : 1.1f);
        }
    }
}
