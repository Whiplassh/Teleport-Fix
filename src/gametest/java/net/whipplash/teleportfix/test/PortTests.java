package net.whipplash.teleportfix.test;

import io.netty.buffer.Unpooled;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.level.storage.TagValueInput;
import net.minecraft.world.level.storage.TagValueOutput;
import net.minecraft.world.phys.Vec3;
import net.whipplash.teleportfix.*;

public class PortTests {
    private static void require(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }

    @GameTest
    public void packetRoundTrips(GameTestHelper helper) {
        for (String dimension : new String[]{"overworld", "the_nether", "the_end"}) {
            for (int theme = 0; theme < 9; theme++) {
                for (boolean departing : new boolean[]{false, true}) {
                    var expected = new TeleportEffectPayload(Identifier.withDefaultNamespace(dimension),
                            new Vec3(29999984.25, -63.5, -29999984.75), theme, departing);
                    var buffer = new RegistryFriendlyByteBuf(Unpooled.buffer(), helper.getLevel().registryAccess());
                    try {
                        TeleportEffectPayload.CODEC.encode(buffer, expected);
                        require(expected.equals(TeleportEffectPayload.CODEC.decode(buffer)), "Effect packet changed");
                        require(!buffer.isReadable(), "Unread effect bytes");
                        var selected = new SelectedThemePayload(theme);
                        SelectedThemePayload.CODEC.encode(buffer, selected);
                        require(selected.equals(SelectedThemePayload.CODEC.decode(buffer)), "Theme packet changed");
                        require(!buffer.isReadable(), "Unread theme bytes");
                    } finally { buffer.release(); }
                }
            }
        }
        helper.succeed();
    }

    @GameTest
    public void savedAndLegacyThemes(GameTestHelper helper) {
        var player = helper.makeMockPlayer(net.minecraft.world.level.GameType.SURVIVAL);
        require(PlayerEffectSettings.getColorTheme(player) == 0, "Default must be Red");
        for (int theme = 0; theme < 9; theme++) {
            PlayerEffectSettings.setColorTheme(player, theme);
            var output = TagValueOutput.createWithContext(ProblemReporter.DISCARDING, helper.getLevel().registryAccess());
            player.saveWithoutId(output);
            var copy = helper.makeMockPlayer(net.minecraft.world.level.GameType.SURVIVAL);
            copy.load(TagValueInput.create(ProblemReporter.DISCARDING, helper.getLevel().registryAccess(), output.buildResult()));
            require(PlayerEffectSettings.getColorTheme(copy) == theme, "Saved theme lost: " + theme);
            PlayerEffectSettings.importLegacyTheme(copy, (theme + 1) % 9);
            require(PlayerEffectSettings.getColorTheme(copy) == theme, "Legacy overwrote saved theme");
            var legacy = new net.minecraft.nbt.CompoundTag();
            var forge = new net.minecraft.nbt.CompoundTag();
            forge.putInt("TeleportFXTheme", theme);
            legacy.put("ForgeData", forge);
            var imported = helper.makeMockPlayer(net.minecraft.world.level.GameType.SURVIVAL);
            imported.load(TagValueInput.create(ProblemReporter.DISCARDING, helper.getLevel().registryAccess(), legacy));
            require(PlayerEffectSettings.getColorTheme(imported) == theme, "Legacy mixin failed: " + theme);
        }
        PlayerEffectSettings.setColorTheme(player, -1);
        PlayerEffectSettings.setColorTheme(player, 9);
        require(PlayerEffectSettings.getColorTheme(player) == 8, "Invalid theme accepted");
        require(!ParticleThemes.isValid(-1) && !ParticleThemes.isValid(9), "Bounds invalid");
        helper.succeed();
    }
    @GameTest
    public void nearbyTransportAndThreshold(GameTestHelper helper) {
        var level = helper.getLevel();
        var server = level.getServer();
        var player = helper.makeMockServerPlayerInLevel();
        var passenger = helper.makeMockServerPlayerInLevel();
        try {
            PlayerTeleportHandler.clear();
            Vec3 start = helper.absoluteVec(new Vec3(1, 2, 1));
            player.snapTo(start);
            passenger.snapTo(start.add(0.2, 0, 0.2));
            var cow = helper.spawn(net.minecraft.world.entity.EntityTypes.COW, new Vec3(1.1, 2, 1.1));
            var outside = helper.spawn(net.minecraft.world.entity.EntityTypes.COW, new Vec3(3, 2, 1));
            Vec3 cowStart = cow.position(), outsideStart = outside.position();
            PlayerTeleportHandler.tick(server);
            // Exactly five blocks must not trigger the strictly greater-than threshold.
            player.snapTo(start.add(5, 0, 0));
            PlayerTeleportHandler.tick(server);
            require(cow.position().equals(cowStart), "Five-block movement triggered transport");
            player.snapTo(start);
            PlayerTeleportHandler.tick(server);
            player.snapTo(start.add(10, 0, 0));
            PlayerTeleportHandler.tick(server);
            require(cow.position().distanceToSqr(cowStart.add(10, 0, 0)) < 1e-10, "Nearby mob offset lost");
            require(passenger.position().distanceToSqr(start.add(10.2, 0, 0.2)) < 1e-10, "Nearby player offset lost");
            require(outside.position().equals(outsideStart), "Transported entity outside cube");
            PlayerTeleportHandler.tick(server);
            require(cow.position().distanceToSqr(cowStart.add(10, 0, 0)) < 1e-10, "Group chained teleport");
            // Clearing history must prevent stale positions from triggering effects/transport.
            PlayerTeleportHandler.forget(player.getUUID());
            player.snapTo(start.add(20, 0, 0));
            PlayerTeleportHandler.tick(server);
            require(cow.position().distanceToSqr(cowStart.add(10, 0, 0)) < 1e-10, "Forgotten history remained");
        } finally {
            PlayerTeleportHandler.clear();
            server.getPlayerList().remove(player);
            server.getPlayerList().remove(passenger);
            player.discard();
            passenger.discard();
        }
        helper.succeed();
    }

    @GameTest
    public void crossDimensionTransport(GameTestHelper helper) {
        var server = helper.getLevel().getServer();
        var player = helper.makeMockServerPlayerInLevel();
        var passenger = helper.makeMockServerPlayerInLevel();
        try {
            PlayerTeleportHandler.clear();
            Vec3 start = helper.absoluteVec(new Vec3(1, 2, 1));
            player.snapTo(start);
            passenger.snapTo(start.add(0.2, 0, 0.2));
            var cow = helper.spawn(net.minecraft.world.entity.EntityTypes.COW, new Vec3(1.1, 2, 1.1));
            Vec3 offset = cow.position().subtract(start);
            PlayerTeleportHandler.tick(server);
            var nether = server.getLevel(net.minecraft.world.level.Level.NETHER);
            require(nether != null, "Nether missing");
            Vec3 destination = new Vec3(0, 100, 0);
            nether.getChunk(0, 0);
            require(helper.getLevel().getEntitiesOfClass(net.minecraft.world.entity.LivingEntity.class,
                    new net.minecraft.world.phys.AABB(start.subtract(0.5,0.5,0.5), start.add(0.5,0.5,0.5))).contains(cow),
                    "Test cow not visible in departure area");
            require(player.teleportTo(nether, destination.x, destination.y, destination.z,
                    java.util.Set.of(), 0, 0, true), "Player dimension teleport failed");
            PlayerTeleportHandler.tick(server);
            // addDuringTeleport queues the replacement until the destination chunk is tracked.
            require(cow.getRemovalReason() == net.minecraft.world.entity.Entity.RemovalReason.CHANGED_DIMENSION,
                    "Nearby mob did not change dimension");
            require(passenger.level() == nether && passenger.position().distanceToSqr(destination.add(0.2, 0, 0.2)) < 1e-10,
                    "Player dimension/offset lost");
        } finally {
            PlayerTeleportHandler.clear();
            server.getPlayerList().remove(player);
            server.getPlayerList().remove(passenger);
            player.discard(); passenger.discard();
        }
        helper.succeed();
    }

}
