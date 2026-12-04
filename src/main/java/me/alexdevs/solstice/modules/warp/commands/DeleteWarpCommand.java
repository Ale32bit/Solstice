package me.alexdevs.solstice.modules.warp.commands;

import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import me.alexdevs.solstice.Solstice;
import me.alexdevs.solstice.api.module.ModCommand;
import me.alexdevs.solstice.modules.warp.WarpModule;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.network.chat.Component;

import java.util.List;
import java.util.Map;

import static net.minecraft.commands.Commands.argument;
import static net.minecraft.commands.Commands.literal;

public class DeleteWarpCommand extends ModCommand<WarpModule> {
    public DeleteWarpCommand(WarpModule module) {
        super(module);
    }

    @Override
    public List<String> getNames() {
        return List.of("delwarp");
    }

    @Override
    public LiteralArgumentBuilder<CommandSourceStack> command(String name) {
        return literal(name)
                .requires(require("set", 2))
                .then(argument("name", StringArgumentType.word())
                        .suggests((context, builder) -> {
                            return SharedSuggestionProvider.suggest(module.getWarpNames().stream().sorted(), builder);
                        })
                        .executes(context -> execute(context, StringArgumentType.getString(context, "name"))));
    }

    private int execute(CommandContext<CommandSourceStack> context, String name) {
        if (!module.deleteWarp(name)) {
            context.getSource().sendSuccess(() -> module.locale().get(
                    "warpNotFound",
                    Map.of(
                            "warp", Component.nullToEmpty(name)
                    )
            ), true);
            return 0;
        }

        context.getSource().sendSuccess(() -> module.locale().get(
                "deleted",
                Map.of(
                        "warp", Component.nullToEmpty(name)
                )
        ), true);

        return 1;
    }
}
