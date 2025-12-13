package net.whipplash.TeleportFix.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.particles.*;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.joml.Vector3f;

import java.awt.Color;

@OnlyIn(Dist.CLIENT)
public class ColorSelectionScreen extends Screen {
    private final LocalPlayer player;

    public static class ParticleTheme {
        private final ParticleOptions mainParticle;
        private final ParticleOptions[] additionalParticles;
        private final SoundEvent sound;
        private final Color color;
        private final String name;

        public ParticleTheme(Color color, String name, ParticleOptions main, ParticleOptions[] additional, SoundEvent sound) {
            this.color = color;
            this.name = name;
            this.mainParticle = main;
            this.additionalParticles = additional;
            this.sound = sound;
        }

        public ParticleOptions mainParticle() { return mainParticle; }
        public ParticleOptions[] additionalParticles() { return additionalParticles; }
        public SoundEvent sound() { return sound; }
        public Color color() { return color; }
        public String name() { return name; }
    }

    public static final ParticleTheme[] THEMES = {
            new ParticleTheme(new Color(255, 50, 50), "Red",
                    new DustParticleOptions(new Vector3f(1, 0, 0), 1.5f),
                    new ParticleOptions[]{ParticleTypes.FLAME, ParticleTypes.LAVA},
                    SoundEvents.FIRECHARGE_USE),
            new ParticleTheme(new Color(50, 50, 255), "Blue",
                    new DustParticleOptions(new Vector3f(0.2f, 0.3f, 1), 1.5f),
                    new ParticleOptions[]{ParticleTypes.GLOW, ParticleTypes.SCULK_SOUL},
                    SoundEvents.LIGHTNING_BOLT_THUNDER),
            new ParticleTheme(new Color(50, 255, 50), "Green",
                    new DustParticleOptions(new Vector3f(0, 1, 0.2f), 1.5f),
                    new ParticleOptions[]{ParticleTypes.END_ROD, ParticleTypes.CHERRY_LEAVES},
                    SoundEvents.AMBIENT_WARPED_FOREST_MOOD.get()),
            new ParticleTheme(new Color(150, 50, 255), "Purple",
                    new DustParticleOptions(new Vector3f(0.6f, 0, 1), 1.5f),
                    new ParticleOptions[]{ParticleTypes.WITCH, ParticleTypes.WAX_OFF},
                    SoundEvents.WITHER_AMBIENT),
            new ParticleTheme(new Color(0, 0, 0), "None",
                    new DustParticleOptions(new Vector3f(1, 1, 0.3f), 1.5f),
                    new ParticleOptions[]{ParticleTypes.ELECTRIC_SPARK, ParticleTypes.GLOW},
                    SoundEvents.LIGHTNING_BOLT_THUNDER),
            new ParticleTheme(new Color(255, 150, 50), "Orange",
                    new DustParticleOptions(new Vector3f(1, 0.5f, 0), 1.5f),
                    new ParticleOptions[]{ParticleTypes.LAVA, ParticleTypes.FALLING_LAVA},
                    SoundEvents.WARDEN_NEARBY_CLOSEST),
            new ParticleTheme(new Color(50, 255, 255), "Cyan",
                    new DustParticleOptions(new Vector3f(0.3f, 0.8f, 1), 1.5f),
                    new ParticleOptions[]{ParticleTypes.SCULK_SOUL, ParticleTypes.ITEM_SNOWBALL},
                    SoundEvents.ILLUSIONER_CAST_SPELL),
            new ParticleTheme(new Color(255, 100, 200), "Pink",
                    new DustParticleOptions(new Vector3f(1, 0.4f, 0.8f), 1.5f),
                    new ParticleOptions[]{ParticleTypes.HAPPY_VILLAGER, ParticleTypes.WAX_OFF},
                    SoundEvents.AMBIENT_WARPED_FOREST_MOOD.get()),
            new ParticleTheme(new Color(25, 25, 25), "Black",
                    new DustParticleOptions(new Vector3f(0.1f, 0.1f, 0.1f), 2.0f),
                    new ParticleOptions[]{ParticleTypes.SMOKE, ParticleTypes.SOUL},
                    SoundEvents.WARDEN_DEATH)
    };

    public ColorSelectionScreen(LocalPlayer player) {
        super(Component.literal("Select Color Theme"));
        this.player = player;
    }

    @Override
    protected void init() {
        int buttonWidth = 100;
        int buttonHeight = 20;
        int margin = 5;
        int startX = (width - (buttonWidth * 3 + margin * 2)) / 2;
        int startY = height / 2 - 50;

        for (int i = 0; i < THEMES.length; i++) {
            final int themeIndex = i;
            addRenderableWidget(
                    Button.builder(
                                    Component.literal(THEMES[i].name()),
                                    button -> {
                                        var mc = Minecraft.getInstance();
                                        if (mc.player != null) {
                                            // Выполняем серверную команду — без кастомной сети
                                            mc.player.connection.sendCommand("teleportfix_theme " + themeIndex);
                                        }
                                        mc.setScreen(null);
                                    })
                            .bounds(
                                    startX + (i % 3) * (buttonWidth + margin),
                                    startY + (i / 3) * (buttonHeight + margin),
                                    buttonWidth,
                                    buttonHeight
                            )
                            .build()
            );
        }
    }

    @Override
    public void render(GuiGraphics gui, int mouseX, int mouseY, float partialTicks) {
        renderBackground(gui, mouseX, mouseY, partialTicks);
        gui.drawCenteredString(font, title, width / 2, 30, 0xFFFFFF);
        super.render(gui, mouseX, mouseY, partialTicks);
    }
}