package me.alexdevs.solstice.modules.experiments.commands;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import me.alexdevs.solstice.api.module.ModCommand;
import me.alexdevs.solstice.modules.experiments.ExperimentsModule;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;

import java.util.List;

public class KittyCannonCommand extends ModCommand<ExperimentsModule> {
    public KittyCannonCommand(ExperimentsModule module) {
        super(module);
    }

    @Override
    public List<String> getNames() {
        return List.of("kittycannon");
    }

    @Override
    public LiteralArgumentBuilder<CommandSourceStack> command(String name) {
        return Commands.literal(name)
                .requires(require("kittycannon.base", 2))
                .executes(context -> {
                    final var player = context.getSource().getPlayerOrException();
                    module.kittyCannon(player);
                    return 1;
                });
    }
}
