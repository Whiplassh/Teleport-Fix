package net.whipplash.teleportfix;
import net.minecraft.core.particles.*;
import net.minecraft.sounds.*;
import java.awt.Color;
public final class ParticleThemes {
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
                    new DustParticleOptions(0xFF0000, 1.5f),
                    new ParticleOptions[]{ParticleTypes.FLAME, ParticleTypes.LAVA},
                    SoundEvents.FIRECHARGE_USE),

            new ParticleTheme(new Color(50, 50, 255), "Blue",
                    new DustParticleOptions(0x334CFF, 1.5f),
                    new ParticleOptions[]{ParticleTypes.GLOW, ParticleTypes.SCULK_SOUL},
                    SoundEvents.LIGHTNING_BOLT_THUNDER),

            new ParticleTheme(new Color(50, 255, 50), "Green",
                    new DustParticleOptions(0x00FF33, 1.5f),
                    new ParticleOptions[]{ParticleTypes.END_ROD, ParticleTypes.CHERRY_LEAVES},
                    SoundEvents.AMBIENT_WARPED_FOREST_MOOD.value()),

            new ParticleTheme(new Color(150, 50, 255), "Purple",
                    new DustParticleOptions(0x9900FF, 1.5f),
                    new ParticleOptions[]{ParticleTypes.WITCH, ParticleTypes.WAX_OFF},
                    SoundEvents.WITHER_AMBIENT),

            new ParticleTheme(new Color(255, 255, 50), "None",
                    new DustParticleOptions(0xFFFF4C, 1.5f),
                    new ParticleOptions[]{ParticleTypes.ELECTRIC_SPARK, ParticleTypes.GLOW},
                    SoundEvents.LIGHTNING_BOLT_THUNDER),

            new ParticleTheme(new Color(255, 150, 50), "Orange",
                    new DustParticleOptions(0xFF7F00, 1.5f),
                    new ParticleOptions[]{ParticleTypes.LAVA, ParticleTypes.FALLING_LAVA},
                    SoundEvents.WARDEN_NEARBY_CLOSEST),

            new ParticleTheme(new Color(50, 255, 255), "Cyan",
                    new DustParticleOptions(0x4CCCFF, 1.5f),
                    new ParticleOptions[]{ParticleTypes.SCULK_SOUL, ParticleTypes.ITEM_SNOWBALL},
                    SoundEvents.ILLUSIONER_CAST_SPELL),

            new ParticleTheme(new Color(255, 100, 200), "Pink",
                    new DustParticleOptions(0xFF66CC, 1.5f),
                    new ParticleOptions[]{ParticleTypes.HAPPY_VILLAGER, ParticleTypes.WAX_OFF},
                    SoundEvents.AMBIENT_WARPED_FOREST_MOOD.value()),

            new ParticleTheme(new Color(25, 25, 25), "Black",
                    new DustParticleOptions(0x191919, 2.0f),
                    new ParticleOptions[]{ParticleTypes.SMOKE, ParticleTypes.SOUL},
                    SoundEvents.WARDEN_DEATH)
    };

public static boolean isValid(int index) { return index >= 0 && index < THEMES.length; }
}
