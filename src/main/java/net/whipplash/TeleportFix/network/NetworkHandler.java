package net.whipplash.TeleportFix.network;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.whipplash.TeleportFix.TeleportEffectsMod;
import net.whipplash.TeleportFix.PlayerEffectSettings;


@Mod.EventBusSubscriber(modid = TeleportEffectsMod.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public class NetworkHandler {

    public static void init() {
        // Ничего не требуется.
    }

    @SubscribeEvent
    public static void onRegisterCommands(RegisterCommandsEvent event) {
        event.getDispatcher().register(
                Commands.literal("teleportfix_theme")
                        .requires(src -> src.hasPermission(0)) // доступ всем
                        .then(Commands.argument("index", IntegerArgumentType.integer(0, 99))
                                .executes(ctx -> {
                                    CommandSourceStack src = ctx.getSource();
                                    ServerPlayer player = src.getPlayer();
                                    if (player == null) return 0;

                                    int idx = IntegerArgumentType.getInteger(ctx, "index");
                                    PlayerEffectSettings.setColorTheme(player, idx);
                                    src.sendSuccess(() -> net.minecraft.network.chat.Component.literal("TeleportFX theme set to " + idx), true);
                                    return Command.SINGLE_SUCCESS;
                                })
                        )
        );
    }
}