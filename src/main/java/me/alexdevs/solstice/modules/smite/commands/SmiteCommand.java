package me.alexdevs.solstice.modules.smite.commands;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import me.alexdevs.solstice.api.module.ModCommand;
import me.alexdevs.solstice.modules.smite.SmiteModule;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.arguments.EntityArgument;

import java.util.List;

import static net.minecraft.commands.Commands.argument;
import static net.minecraft.commands.Commands.literal;

public class SmiteCommand extends ModCommand<SmiteModule> {
    public SmiteCommand(SmiteModule module) {
        super(module);
    }

    @Override
    public List<String> getNames() {
        return List.of("smite");
    }

    @Override
    public LiteralArgumentBuilder<CommandSourceStack> command(String name) {
        return literal(name)
                .requires(require(2))
                .executes(this::executePos)
                .then(argument("target", EntityArgument.entities())
                        .executes(context ->
                                execute(context, 1)
                        )
                        .then(argument("times", IntegerArgumentType.integer(0, SmiteModule.MAX_TIMES))
                                .executes(context ->
                                        execute(context, IntegerArgumentType.getInteger(context, "times"))
                                )));
    }

    private int executePos(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        var player = context.getSource().getPlayerOrException();
        return module.smiteLookedAt(player) ? 1 : 0;
    }

    private int execute(CommandContext<CommandSourceStack> context, int times) throws CommandSyntaxException {
        var player = context.getSource().getPlayerOrException();
        var targets = EntityArgument.getEntities(context, "target");
        return module.smite(player, targets, times);
    }
}
