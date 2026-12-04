package me.alexdevs.solstice.modules.enderchest.commands;

import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import me.alexdevs.solstice.api.command.LocalGameProfile;
import me.alexdevs.solstice.api.module.ModCommand;
import me.alexdevs.solstice.api.utils.PlayerUtils;
import me.alexdevs.solstice.modules.enderchest.EnderChestModule;
import me.lucko.fabric.api.permissions.v0.Permissions;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

import java.util.List;
import java.util.Map;

import static net.minecraft.commands.Commands.argument;
import static net.minecraft.commands.Commands.literal;

public class EnderChestCommand extends ModCommand<EnderChestModule> {
    public EnderChestCommand(EnderChestModule module) {
        super(module);
    }

    @Override
    public List<String> getNames() {
        return List.of("enderchest", "ec");
    }

    @Override
    public LiteralArgumentBuilder<CommandSourceStack> command(String name) {
        return literal(name)
                .requires(require(2))
                .executes(context -> {
                    var player = context.getSource().getPlayerOrException();
                    module.openSelf(player);

                    return 1;
                })
                .then(argument("player", StringArgumentType.word())
                        .requires(require("others", 2))
                        .suggests(LocalGameProfile::suggest)
                        .executes(context -> {
                            final var source = context.getSource();
                            var player = source.getPlayerOrException();
                            var profile = LocalGameProfile.getProfile(context, "player");

                            Permissions.check(profile, getPermissionNode("exempt"), 3, source.getServer()).thenAccept(exempt -> {
                                if (exempt) {
                                    source.sendSuccess(() -> module.locale().get("exempt"), false);
                                    return;
                                }

                                var isOnline = PlayerUtils.isOnline(source.getServer(), PlayerUtils.getId(profile));
                                if (!isOnline && !Permissions.check(player, getPermissionNode("offline"), 3)) {
                                    source.sendSuccess(() -> module.locale().get("offlineNotAllowed"), false);
                                    return;
                                }

                                ServerPlayer targetPlayer;

                                if (isOnline) {
                                    targetPlayer = source.getServer().getPlayerList().getPlayer(PlayerUtils.getId(profile));
                                } else {
                                    targetPlayer = PlayerUtils.loadOfflinePlayer(source.getServer(), profile);
                                }

                                var canEdit = Permissions.check(player, getPermissionNode("edit"), 3);

                                var map = Map.of(
                                        "player", Component.nullToEmpty(PlayerUtils.getName(profile))
                                );

                                module.openOther(player, targetPlayer, PlayerUtils.getName(profile), canEdit, !isOnline);

                                source.sendSuccess(() -> module.locale().get("opened", map), true);
                            });

                            return 1;
                        }));
    }

}
