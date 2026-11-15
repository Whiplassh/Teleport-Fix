package net.whipplash.teleportfix.test;

import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.gui.components.Button;
import net.whipplash.teleportfix.*;
import net.whipplash.teleportfix.client.*;

public class PortClientTest implements FabricClientGameTest {
    private static void require(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }

    @Override public void runTest(ClientGameTestContext context) {
        try (var world = context.worldBuilder().create()) {
            context.waitTicks(40);
            for (int theme = 0; theme < 9; theme++) {
                final int selected = theme;
                context.runOnClient(client -> {
                    var key = KeyMapping.get("key.teleportfx.open_menu");
                    require(key != null && key.getDefaultKey().getValue() == org.lwjgl.glfw.GLFW.GLFW_KEY_U, "U binding missing");
                    KeyMapping.click(key.getDefaultKey());
                });
                context.waitTicks(2);
                context.runOnClient(client -> {
                    require(client.gui.screen() instanceof ColorSelectionScreen, "U did not open theme menu");
                    var screen = client.gui.screen();
                    require(screen.children().size() == 9, "Theme button missing");
                    var button = (Button) screen.children().get(selected);
                    require(button.getMessage().getString().equals(ParticleThemes.THEMES[selected].name()), "Theme order changed");
                    button.onPress(new net.minecraft.client.input.KeyEvent(org.lwjgl.glfw.GLFW.GLFW_KEY_ENTER, 0, 0));
                    require(client.gui.screen() == null, "Menu did not close");
                });
                context.waitTicks(5);
                world.getServer().runOnServer(server -> {
                    var player = server.getPlayerList().getPlayers().getFirst();
                    require(PlayerEffectSettings.getColorTheme(player) == selected, "Theme not received by server");
                    var origin = player.position();
                    // Exercise the real S2C codec/receiver and complete forced-particle renderer.
                    for (boolean departing : new boolean[]{false, true}) {
                        net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking.send(player,
                            new TeleportEffectPayload(player.level().dimension().identifier(), origin.add(0, 0, 3), selected, departing));
                    }
                });
                context.waitTicks(12);
                context.runOnClient(client -> {
                    String counts = client.particleEngine.countParticles();
                    require(Integer.parseInt(counts.substring(counts.lastIndexOf("T ") + 2).trim()) > 0,
                            "Effects produced no particles: " + counts);
                });
            }
            context.runOnClient(client -> client.gui.setScreen(new ColorSelectionScreen()));
            context.waitTicks(2);
            context.takeScreenshot("teleport-theme-menu-26.2");
            context.setScreen(() -> null);
        }
    }
}
