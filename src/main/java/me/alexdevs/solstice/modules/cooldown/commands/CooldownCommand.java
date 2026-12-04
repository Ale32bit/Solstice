package me.alexdevs.solstice.modules.cooldown.commands;

import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import me.alexdevs.solstice.api.command.TimeSpan;
import me.alexdevs.solstice.api.module.ModCommand;
import me.alexdevs.solstice.modules.cooldown.CooldownModule;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.Component;

import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

public class CooldownCommand extends ModCommand<CooldownModule> {
    public CooldownCommand(CooldownModule module) {
        super(module);
    }

    @Override
    public List<String> getNames() {
        return List.of("cooldown");
    }

    @Override
    public LiteralArgumentBuilder<CommandSourceStack> command(String name) {
        return Commands.literal(name)
                .requires(require(1))
                .then(Commands.literal("clear")
                        .requires(require("clear", 3))
                        .then(Commands.argument("player", EntityArgument.player())
                                .then(Commands.argument("key", StringArgumentType.word())
                                        .suggests(this::suggestKeys)
                                        .executes(this::clearCooldown)
                                )

                        )
                )
                .then(Commands.literal("check")
                        .requires(require("check", 1))
                        .then(Commands.argument("player", EntityArgument.player())
                                .then(Commands.argument("key", StringArgumentType.word())
                                        .suggests(this::suggestKeys)
                                        .executes(this::checkCooldown)
                                )
                        )
                );
    }

    private CompletableFuture<Suggestions> suggestKeys(CommandContext<CommandSourceStack> context, SuggestionsBuilder builder) {
        return SharedSuggestionProvider.suggest(module.getKeys(), builder);
    }

    private int clearCooldown(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        var player = EntityArgument.getPlayer(context, "player");
        var key = StringArgumentType.getString(context, "key");
        var result = module.clearCooldown(player, key);

        var placeholders = Map.of(
                "player", player.getName(),
                "key", Component.literal(key)
        );

        return switch (result.status()) {
            case EXEMPT -> {
                context.getSource().sendFailure(module.locale().get("exempt", placeholders));
                yield 0;
            }
            case NOT_ON_COOLDOWN -> {
                context.getSource().sendFailure(module.locale().get("noCooldown", placeholders));
                yield 0;
            }
            case CLEARED -> {
                context.getSource().sendSuccess(() -> module.locale().get("cleared", placeholders), true);
                yield 1;
            }
            default -> throw new IllegalStateException("Unexpected value: " + result.status());
        };
    }

    private int checkCooldown(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        var player = EntityArgument.getPlayer(context, "player");
        var key = StringArgumentType.getString(context, "key");
        var result = module.checkCooldown(player, key);

        var basePlaceholders = Map.of(
                "player", player.getName(),
                "key", Component.literal(key)
        );

        return switch (result.status()) {
            case EXEMPT -> {
                context.getSource().sendFailure(module.locale().get("exempt", basePlaceholders));
                yield 0;
            }
            case NOT_ON_COOLDOWN -> {
                context.getSource().sendFailure(module.locale().get("noCooldown", basePlaceholders));
                yield 0;
            }
            case ON_COOLDOWN -> {
                var placeholders = Map.of(
                        "player", player.getName(),
                        "key", Component.literal(key),
                        "timespan", Component.nullToEmpty(TimeSpan.toShortString(result.seconds()))
                );
                context.getSource().sendSuccess(() -> module.locale().get("checkResult", placeholders), false);
                yield 1;
            }
            default -> throw new IllegalStateException("Unexpected value: " + result.status());
        };
    }
}
