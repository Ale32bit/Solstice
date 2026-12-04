package me.alexdevs.solstice.modules.home.commands;

import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import eu.pb4.placeholders.api.PlaceholderContext;
import me.alexdevs.solstice.api.ServerLocation;
import me.alexdevs.solstice.api.module.ModCommand;
import me.alexdevs.solstice.api.text.Components;
import me.alexdevs.solstice.modules.home.HomeModule;
import me.lucko.fabric.api.permissions.v0.Permissions;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.network.chat.Component;

import java.util.List;
import java.util.Map;

import static net.minecraft.commands.Commands.argument;
import static net.minecraft.commands.Commands.literal;

public class SetHomeCommand extends ModCommand<HomeModule> {
    public SetHomeCommand(HomeModule module) {
        super(module);
    }

    @Override
    public List<String> getNames() {
        return List.of("sethome");
    }

    @Override
    public LiteralArgumentBuilder<CommandSourceStack> command(String name) {
        return literal(name)
                .requires(require(true))
                .executes(context -> execute(context,
                        "home",
                        false))
                .then(argument("name", StringArgumentType.word())
                        .executes(context -> execute(context,
                                StringArgumentType.getString(context, "name"),
                                false))
                        .then(literal("force")
                                .executes(context -> execute(context,
                                        StringArgumentType.getString(context, "name"),
                                        true))));

    }

    private int execute(CommandContext<CommandSourceStack> context, String name, boolean forced) throws CommandSyntaxException {
        var player = context.getSource().getPlayerOrException();
        var playerContext = PlaceholderContext.of(player);

        var placeholders = Map.of(
                "home", Component.nullToEmpty(name),
                "forceSetButton", Components.button(
                        module.locale().raw("forceSetLabel"),
                        module.locale().raw("forceSetHover"),
                        "/sethome " + name + " force"
                )
        );

        var maxHomes = module.getMaxHomes(group -> Permissions.check(player, "group." + group));
        var allowUnlimited = Permissions.check(player, getPermissionNode("unlimited"), 3);
        var result = module.setHome(
                player.getUUID(),
                name,
                new ServerLocation(player),
                forced,
                maxHomes,
                allowUnlimited
        );

        switch (result) {
            case ALREADY_EXISTS -> {
                context.getSource().sendSuccess(() -> module.locale().get(
                        "homeExists",
                        playerContext,
                        placeholders
                ), false);
                return 0;
            }
            case LIMIT_REACHED -> {
                context.getSource().sendSuccess(() -> module.locale().get(
                        "maxHomesReached",
                        playerContext,
                        placeholders
                ), false);
                return 0;
            }
            case SET -> {
                context.getSource().sendSuccess(() -> module.locale().get(
                        "homeSetSuccess",
                        playerContext,
                        placeholders
                ), false);
                return 1;
            }
            default -> throw new IllegalStateException("Unexpected value: " + result);
        }
    }
}
