package net.whipplash.teleportfix.client;

import java.util.ArrayDeque;
import java.util.Deque;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.LevelLoadingScreen;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.whipplash.teleportfix.ParticleThemes;
import net.whipplash.teleportfix.TeleportEffectPayload;

public final class TeleportEffectRenderer {
    private static final class Pending {
        final TeleportEffectPayload effect;
        int age;
        int readyTicks;
        Pending(TeleportEffectPayload effect) { this.effect = effect; }
    }

    private static final Deque<Pending> PENDING = new ArrayDeque<>();

    public static void enqueue(TeleportEffectPayload effect) {
        if (!ParticleThemes.isValid(effect.theme())) return;
        if (PENDING.size() >= 128) PENDING.removeFirst();
        PENDING.addLast(new Pending(effect));
    }

    public static void clear() { PENDING.clear(); }

    public static void tick(Minecraft client) {
        var iterator = PENDING.iterator();
        while (iterator.hasNext()) {
            Pending pending = iterator.next();
            if (++pending.age > 600) {
                iterator.remove();
                continue;
            }
            if (!ready(client, pending.effect)) {
                pending.readyTicks = 0;
                continue;
            }
            // Allow the renderer to finish switching worlds/clearing old particles first.
            if (++pending.readyTicks < 3) continue;
            render(client.level, pending.effect);
            iterator.remove();
        }
    }

    private static boolean ready(Minecraft client, TeleportEffectPayload effect) {
        if (client.level == null || client.player == null
                || client.gui.screen() instanceof LevelLoadingScreen
                || !client.level.dimension().identifier().equals(effect.dimension())
                || client.player.position().distanceToSqr(effect.position()) > 128 * 128) return false;
        // Check every chunk touched by the rings, including effects on chunk boundaries.
        for (int x = Mth.floor(effect.position().x - 4) >> 4;
             x <= Mth.floor(effect.position().x + 4) >> 4; x++) {
            for (int z = Mth.floor(effect.position().z - 4) >> 4;
                 z <= Mth.floor(effect.position().z + 4) >> 4; z++) {
                if (!client.level.hasChunk(x, z)) return false;
            }
        }
        return true;
    }

    private static void render(ClientLevel world, TeleportEffectPayload effect) {
        var theme = ParticleThemes.THEMES[effect.theme()];
        var pos = effect.position();
        boolean departing = effect.departing();
        double startRadius = departing ? 2.5 : 0.5;
        double endRadius = departing ? 3.0 : 2.5;
        for (int ring = 0; ring < 5; ring++) {
            double radius = startRadius + ring * ((endRadius - startRadius) / 4);
            int count = 80 + ring * 20;
            for (int i = 0; i < count; i++) {
                double angle = 2 * Math.PI * i / count;
                double dx = Math.cos(angle) * radius, dz = Math.sin(angle) * radius;
                particle(world, theme.mainParticle(), pos.x + dx,
                        pos.y + 1 + (departing ? 0 : endRadius - radius), pos.z + dz,
                        dx * 0.1, 0.15 * (departing ? 1 : -1), dz * 0.1, 0.1);
                if (ring % 2 == 0) {
                    var extras = theme.additionalParticles();
                    particle(world, extras[world.getRandom().nextInt(extras.length)], pos.x + dx * 0.9,
                            pos.y + 1 + (departing ? 0.2 : endRadius - radius + 0.2), pos.z + dz * 0.9,
                            dx * 0.05, 0.1 * (departing ? 1 : -1), dz * 0.05, 0.05);
                }
            }
        }
        world.playLocalSound(pos.x, pos.y, pos.z, theme.sound(), SoundSource.PLAYERS,
                1f, departing ? 0.9f : 1.1f, false);
    }

    private static void particle(ClientLevel world, ParticleOptions particle,
                                 double x, double y, double z, double spreadX, double spreadY,
                                 double spreadZ, double speed) {
        // Preserve the Gaussian distribution of the original vanilla count=1 packets.
        world.addParticle(particle, true, true,
                x + world.getRandom().nextGaussian() * spreadX,
                y + world.getRandom().nextGaussian() * spreadY,
                z + world.getRandom().nextGaussian() * spreadZ,
                world.getRandom().nextGaussian() * speed,
                world.getRandom().nextGaussian() * speed,
                world.getRandom().nextGaussian() * speed);
    }
}
