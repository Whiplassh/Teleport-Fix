package net.whipplash.TeleportFix;

import com.example.teleportfx.client.ClientSetup;
import com.example.teleportfx.network.NetworkHandler;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.loading.FMLEnvironment;

@Mod(TeleportEffectsMod.MODID)
public class TeleportEffectsMod {
    public static final String MODID = "teleportfx";

    public TeleportEffectsMod() {
        NetworkHandler.init(); // Инициализация сетевого канала

        // Подписка на общие события
        MinecraftForge.EVENT_BUS.register(this);

        if (FMLEnvironment.dist == Dist.CLIENT) {
            ClientSetup.init(); // Клиентская инициализация
        }
    }

    // Сохраняем цветовую тему при смерти игрока
    @net.minecraftforge.eventbus.api.SubscribeEvent
    public void onPlayerClone(PlayerEvent.Clone event) {
        if (event.isWasDeath()) {
            PlayerEffectSettings.clone(event.getOriginal(), event.getEntity());
        }
    }
}
