package net.nitroless.changed_exposed.server;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import static net.ltxprogrammer.changed.process.Pale.*;
import static net.minecraft.commands.Commands.*;

// TODO: finish this
@Mod.EventBusSubscriber
public class Commands {
    @SubscribeEvent
    public static void onRegisterCommands(RegisterCommandsEvent event) {
        event.getDispatcher().register(
                // register main command
                // /changed_exposed
                literal("changed_exposed")
                        // test command
                        // /changed_exposed test
                        .then(literal("test")
                                .executes(context -> {
                                    context.getSource().sendSuccess(() -> Component
                                        .translatable("changed_exposed.command.test"), true);
                                    return 1;
                        }))

                        // register setPaleExposure
                        // /changed_exposed setPaleExposure
                        .then(literal("setPaleExposure")
                                .requires(player -> player.hasPermission(2))
                                // add player argument
                                // /changed_exposed setPaleExposure <player>
                                .then(argument("player", EntityArgument.player())
                                        // add tick amount argument
                                        // /changed_exposed setPaleExposure <player> <exposure>
                                        .then(argument("exposure", IntegerArgumentType.integer(-576000, 576000))
                                                .executes(context -> {
                                                    int argument = IntegerArgumentType.getInteger(context, "exposure");
                                                    Player player = EntityArgument.getPlayer(context, "player");
                                                    var executor = context.getSource();

                                                    if (isCured(player)) {
                                                        executor.sendFailure(Component.translatable("changed_exposed.command.setPaleExposure.alreadyCured", player.getName()));
                                                        return 0;
                                                    }

                                                    // TODO: hello missing logic
                                                    tryCure(player);

                                                    if (argument < 0)
                                                        executor.sendSystemMessage(Component.translatable("changed_exposed.command.setPaleExposure.possiblyWrongCommandNote"));
                                                    return 1;
                                                })
                                        )
                                )
                        )

                        // register subcommand curePale
                        .then(literal("curePale").requires(player -> player.hasPermission(2))
                                .then(argument("player", EntityArgument.player())
                                        .executes(context -> {
                                            Player player = EntityArgument.getPlayer(context, "player");

                                            if (isCured(player)) {

                                                return 0;
                                            }
                                            setPaleExposure(player, 0);
                                            return 1;
                                        })
                                )
                        )

                        // register new subcommands here
        );

        // register new commands here
    }
}
