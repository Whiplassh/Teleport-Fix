package net.whipplash.teleportfix.mixin;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.storage.ValueInput;
import net.whipplash.teleportfix.PlayerEffectSettings;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Entity.class)
public abstract class LegacyThemeMixin {
    @Inject(method = "load", at = @At("TAIL"))
    private void teleportfx$importForgeTheme(ValueInput view, CallbackInfo ci) {
        if ((Object) this instanceof Player player) {
            view.childOrEmpty("ForgeData").getInt("TeleportFXTheme")
                    .ifPresent(index -> PlayerEffectSettings.importLegacyTheme(player, index));
        }
    }
}
