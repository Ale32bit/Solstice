package me.alexdevs.solstice.modules.hat.commands;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import me.alexdevs.solstice.api.module.ModCommand;
import me.alexdevs.solstice.modules.hat.HatModule;
import net.minecraft.commands.CommandSourceStack;

import java.util.List;

import static net.minecraft.commands.Commands.literal;

public class HatCommand extends ModCommand<HatModule> {
    public HatCommand(HatModule module) {
        super(module);
    }


    @Override
    public List<String> getNames() {
        return List.of("hat");
    }

    @Override
    public LiteralArgumentBuilder<CommandSourceStack> command(String name) {
        return literal(name)
                .requires(require(2))
                .executes(context -> {
                    var player = context.getSource().getPlayerOrException();

                    switch (module.swapHat(player)) {
                        case NO_ITEM -> {
                            context.getSource().sendSuccess(() -> module.locale().get("emptyStack"), false);
                            return 0;
                        }
                        case NOT_ALLOWED -> {
                            context.getSource().sendSuccess(() -> module.locale().get("notAllowed"), false);
                            return 0;
                        }
                        case SWAPPED -> context.getSource().sendSuccess(() -> module.locale().get("success"), false);
                    }

                    return 1;
                });
    }
}
