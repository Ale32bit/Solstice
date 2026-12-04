package me.alexdevs.solstice.modules.inventorySee.commands;

import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import me.alexdevs.solstice.api.command.LocalGameProfile;
import me.alexdevs.solstice.api.module.ModCommand;
import me.alexdevs.solstice.api.utils.PlayerUtils;
import me.alexdevs.solstice.modules.inventorySee.InventorySeeModule;
import me.lucko.fabric.api.permissions.v0.Permissions;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

import java.util.List;
import java.util.Map;

import static net.minecraft.commands.Commands.argument;
import static net.minecraft.commands.Commands.literal;

public class InventorySeeCommand extends ModCommand<InventorySeeModule> {
    public InventorySeeCommand(InventorySeeModule module) {
        super(module);
    }

    @Override
    public List<String> getNames() {
        return List.of("invsee", "inventorysee");
    }

    @Override
    public LiteralArgumentBuilder<CommandSourceStack> command(String name) {
        return literal(name)
                .requires(require(2))
                .then(argument("player", StringArgumentType.word())
                        .suggests(LocalGameProfile::suggest)
                        .executes(context -> {
                            var source = context.getSource();
                            var player = source.getPlayerOrException();
                            var profile = LocalGameProfile.getProfile(context, "player");
                            var targetOnline = PlayerUtils.isOnline(source.getServer(), PlayerUtils.getId(profile));

                            if (!targetOnline && !Permissions.check(player, getPermissionNode("offline"), 3)) {
                                source.sendSuccess(() -> module.locale().get("offlineNotAllowed"), false);
                                return 0;
                            }

                            ServerPlayer target;
                            if (targetOnline) {
                                target = context.getSource().getServer().getPlayerList().getPlayer(PlayerUtils.getId(profile));
                                if (Permissions.check(target, getPermissionNode("exempt"), 3)) {
                                    source.sendSuccess(() -> module.locale().get("exempt"), false);
                                    return 0;
                                }
                            } else {
                                target = PlayerUtils.loadOfflinePlayer(source.getServer(), profile);
                                if (Permissions.check(profile, getPermissionNode("exempt"), 3, source.getServer()).getNow(false)) {
                                    source.sendSuccess(() -> module.locale().get("exempt"), false);
                                    return 0;
                                }
                            }

                            var canEdit = Permissions.check(player, getPermissionNode("edit"), 3);
                            module.openInventory(player, target, canEdit, !targetOnline);

                            var map = Map.of(
                                    "user", Component.nullToEmpty(PlayerUtils.getName(target.getGameProfile()))
                            );
                            source.sendSuccess(() -> module.locale().get("openedInventory", map), true);

                            return 1;
                        })
                        .then(literal("trinkets")
                                .executes(context -> {
                                    var source = context.getSource();
                                    var player = source.getPlayerOrException();
                                    var profile = LocalGameProfile.getProfile(context, "player");
                                    var targetOnline = PlayerUtils.isOnline(source.getServer(), PlayerUtils.getId(profile));

                                    if (!targetOnline && !Permissions.check(player, getPermissionNode("offline"), 3)) {
                                        source.sendSuccess(() -> module.locale().get("offlineNotAllowed"), false);
                                        return 0;
                                    }

                                    ServerPlayer target;
                                    if (targetOnline) {
                                        target = context.getSource().getServer().getPlayerList().getPlayer(PlayerUtils.getId(profile));
                                        if (Permissions.check(target, getPermissionNode("exempt"), 3)) {
                                            source.sendSuccess(() -> module.locale().get("exempt"), false);
                                            return 0;
                                        }
                                    } else {
                                        target = PlayerUtils.loadOfflinePlayer(source.getServer(), profile);
                                        if (Permissions.check(profile, getPermissionNode("exempt"), 3, source.getServer()).getNow(false)) {
                                            source.sendSuccess(() -> module.locale().get("exempt"), false);
                                            return 0;
                                        }
                                    }

                                    var canEdit = Permissions.check(player, getPermissionNode("edit"), 3);
                                    if (!module.openTrinkets(player, target, canEdit, !targetOnline)) {
                                        source.sendSuccess(() -> module.locale().get("trinketsNotInstalled"), false);
                                        return 0;
                                    }

                                    var map = Map.of(
                                            "user", Component.nullToEmpty(PlayerUtils.getName(target.getGameProfile()))
                                    );
                                    source.sendSuccess(() -> module.locale().get("openedTrinkets", map), true);

                                    return 1;
                                }))
                );
    }
}
