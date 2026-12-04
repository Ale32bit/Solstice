package me.alexdevs.solstice.modules.helpOp.commands;

import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import me.alexdevs.solstice.api.utils.PlaceholderUtils;
import me.alexdevs.solstice.api.module.ModCommand;
import me.alexdevs.solstice.modules.helpOp.HelpOpModule;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.network.chat.Component;

import java.util.List;
import java.util.Map;

import static net.minecraft.commands.Commands.argument;
import static net.minecraft.commands.Commands.literal;

public class HelpOpCommand extends ModCommand<HelpOpModule> {
    public HelpOpCommand(HelpOpModule module) {
        super(module);
    }


    @Override
    public List<String> getNames() {
        return List.of("helpop", "sos");
    }

    @Override
    public LiteralArgumentBuilder<CommandSourceStack> command(String name) {
        return literal(name)
                .requires(require(true))
                .then(argument("message", StringArgumentType.greedyString())
                        .executes(context -> {
                            var source = context.getSource();
                            var player = source.getPlayerOrException();
                            var sourceContext = PlaceholderUtils.of(source);
                            var message = StringArgumentType.getString(context, "message");

                            var placeholders = Map.of(
                                    "message", Component.nullToEmpty(message)
                            );
                            var requestMessage = module.locale().get(
                                    "helpRequestMessage",
                                    sourceContext,
                                    placeholders

                            );
                            module.sendHelpOp(player, requestMessage, message);

                            source.sendSuccess(() -> module.locale().get("helpRequestFeedback", sourceContext, placeholders), false);

                            return 1;
                        }));
    }
}
