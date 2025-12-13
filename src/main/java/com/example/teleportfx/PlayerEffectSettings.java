package net.whipplash.TeleportFix;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;

public class PlayerEffectSettings {
    private static final String TAG_KEY = "TeleportFXTheme";

    public static void setColorTheme(Player player, int themeId) {
        player.getPersistentData().putInt(TAG_KEY, themeId);
    }

    public static int getColorTheme(Player player) {
        return player.getPersistentData().getInt(TAG_KEY);
    }

    // при смерти игрока переносим эффект в нового
    public static void clone(Player original, Player clone) {
        if (!(original instanceof ServerPlayer) || !(clone instanceof ServerPlayer)) return;

        CompoundTag originalData = original.getPersistentData();
        if (originalData.contains(TAG_KEY)) {
            clone.getPersistentData().putInt(TAG_KEY, originalData.getInt(TAG_KEY));
        }
    }
}
