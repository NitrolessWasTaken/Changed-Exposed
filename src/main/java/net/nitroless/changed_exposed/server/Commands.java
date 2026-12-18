package net.nitroless.changed_exposed.server;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.nitroless.changed_exposed.ChangedExposed;
import net.nitroless.changed_exposed.player.PlayerDataUtil;

import static net.minecraft.commands.Commands.*;

// TODO: finish this
@Mod.EventBusSubscriber
public class Commands {
    @SubscribeEvent
    public static void onRegisterCommands(RegisterCommandsEvent event) {
        event.getDispatcher()
                .register(
                // register main command
                // /changed_exposed
                literal("changed_exposed")
                        // test command
                        // /changed_exposed test
                        .then(literal("test")
                                .executes(context -> {
                                    context.getSource().sendSuccess(() -> Component
                                        .translatable("changed_exposed.command.test", context.getSource().getDisplayName()), true);
                                    return 1;
                        }))

                        // register setPaleExposure
                        // /changed_exposed setPaleExposure <player> <exposure>
                        .then(literal("setPaleExposure")
                                .requires(player -> player.hasPermission(2))
                                .then(argument("player", EntityArgument.player())
                                .then(argument("exposure", IntegerArgumentType.integer(-1, 576000))
                                        .executes(context -> {
                                            int argument = IntegerArgumentType.getInteger(context, "exposure");
                                            Player player = EntityArgument.getPlayer(context, "player");
                                            var executor = context.getSource();

                                            if (PlayerDataUtil.getCuredState(player)) {
                                                executor.sendFailure(Component.translatable("changed_exposed.command.setPaleExposure.failure"));
                                                executor.sendFailure(Component.translatable("changed_exposed.command.setPaleExposure.failure.cured", player.getName()));
                                                return 0;
                                            }

                                            PlayerDataUtil.setExposure(player, argument);
                                            executor.sendSuccess(() -> Component.translatable("changed_exposed.command.setPaleExposure.success", player.getName(), argument), true);

                                            if (argument < 0)
                                                executor.sendSystemMessage(Component.translatable("changed_exposed.command.setPaleExposure.alert"));
                                            return 1;
                                        })
                                ))
                        )

                        // register getPaleExposure
                        // /changed_exposed getPaleExposure <player>
                        .then(literal("getPaleExposure")
                                .requires(player -> player.hasPermission(2))
                                .then(argument("player", EntityArgument.player())
                                        .executes(context -> {
                                            Player player = EntityArgument.getPlayer(context, "player");
                                            int exposure = PlayerDataUtil.getExposure(player);

                                            context.getSource().sendSystemMessage(Component.translatable("changed_exposed.command.getPaleExposure.success", player.getName(), exposure));
                                            return 1;
                                        })
                                )
                        )

                        // register setPaleRegression
                        // /changed_exposed setPaleRegression <player> <regression>
                        .then(literal("setPaleRegression")
                                .requires(player -> player.hasPermission(2))
                                .then(argument("player", EntityArgument.player())
                                .then(argument("regression", IntegerArgumentType.integer(0, 576000))
                                        .executes(context -> {
                                            int argument = IntegerArgumentType.getInteger(context, "regression");
                                            Player player = EntityArgument.getPlayer(context, "player");
                                            var executor = context.getSource();

                                            if (PlayerDataUtil.getCuredState(player)) {
                                                executor.sendFailure(Component.translatable("changed_exposed.command.setPaleRegression.failure"));
                                                executor.sendFailure(Component.translatable("changed_exposed.command.setPaleRegression.failure.cured", player.getName()));
                                                return 0;
                                            }

                                            PlayerDataUtil.setRegression(player, argument);
                                            executor.sendSuccess(() -> Component.translatable("changed_exposed.command.setPaleRegression.success", player.getName(), argument), true);

                                            return 1;
                                        })
                                ))
                        )

                        // register getPaleRegression
                        // /changed_exposed getPaleRegression <player>
                        .then(literal("getPaleRegression")
                                .requires(player -> player.hasPermission(2))
                                .then(argument("player", EntityArgument.player())
                                        .executes(context -> {
                                            Player player = EntityArgument.getPlayer(context, "player");
                                            int exposure = PlayerDataUtil.getRegression(player);

                                            context.getSource().sendSystemMessage(Component.translatable("changed_exposed.command.getPaleRegression.success", player.getName(), exposure));
                                            return 1;
                                        })
                                )
                        )

                        // register subcommand curePale
                        // /changed_exposed curePale <player>
                        .then(literal("curePale").requires(player -> player.hasPermission(2))
                                .then(argument("player", EntityArgument.player())
                                        .executes(context -> {
                                            Player player = EntityArgument.getPlayer(context, "player");
                                            var executor = context.getSource();

                                            if (PlayerDataUtil.getCuredState(player)) {
                                                executor.sendFailure(Component.translatable("changed_exposed.command.curePale.failure"));
                                                executor.sendFailure(Component.translatable("changed_exposed.command.curePale.failure.cured", player.getName()));
                                                return 0;
                                            }

                                            PlayerDataUtil.setExposure(player, -1);
                                            PlayerDataUtil.setRegression(player, 0);
                                            PlayerDataUtil.setCuredState(player, true);
                                            executor.sendSuccess(() -> Component.translatable("changed_exposed.command.curePale.success", player.getName()), true);
                                            return 1;
                                        })
                                )
                        )

                        .then(literal("uncurePale").requires(player -> player.hasPermission(2))
                                .then(argument("player", EntityArgument.player())
                                        .executes(context -> {
                                            Player player = EntityArgument.getPlayer(context, "player");
                                            var executor = context.getSource();

                                            if (!PlayerDataUtil.getCuredState(player)) {
                                                executor.sendFailure(Component.translatable("changed_exposed.command.uncurePale.failure"));
                                                executor.sendFailure(Component.translatable("changed_exposed.command.uncurePale.failure.not_cured", player.getName()));
                                                return 0;
                                            }
                                            PlayerDataUtil.setCuredState(player, false);
                                            PlayerDataUtil.setExposure(player, 0);
                                            executor.sendSuccess(() -> Component.translatable("changed_exposed.command.uncurePale.success", player.getName()), true);
                                            return 1;
                                        })
                                )
                        )

                        // register new subcommands here
                ); // register entirely new commands here

        ChangedExposed.LOGGER.debug("Registered commands");
    }
}
