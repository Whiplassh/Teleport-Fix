package net.whipplash.teleportfix;
import com.mojang.serialization.Codec;
import net.fabricmc.fabric.api.attachment.v1.*;
import net.minecraft.world.entity.player.Player;
public final class PlayerEffectSettings {
 private static final AttachmentType<Integer> THEME = AttachmentRegistry.create(TeleportFix.id("theme"), builder -> builder.initializer(() -> 0).persistent(Codec.INT).copyOnDeath());
 public static void init() { }
 public static void importLegacyTheme(Player player, int index) {
  if (!player.hasAttached(THEME)) setColorTheme(player, index);
 }
 public static void setColorTheme(Player player, int index) { if (ParticleThemes.isValid(index)) player.setAttached(THEME, index); }
 public static int getColorTheme(Player player) {
  int index = player.getAttachedOrElse(THEME, 0);
  return ParticleThemes.isValid(index) ? index : 0;
 }
}
