package me.alexdevs.solstice.modules.item.commands;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import me.alexdevs.solstice.api.module.ModCommand;
import me.alexdevs.solstice.modules.item.ItemModule;
import net.minecraft.commands.CommandSourceStack;

import java.util.List;

import static net.minecraft.commands.Commands.literal;


public class RepairCommand extends ModCommand<ItemModule> {
    public RepairCommand(ItemModule module) {
        super(module);
    }

    @Override
    public List<String> getNames() {
        return List.of("repair", "repairitem");
    }

    @Override
    public LiteralArgumentBuilder<CommandSourceStack> command(String name) {
        return literal(name)
                .requires(require("repair", 2))
                .executes(context -> {
                    var player = context.getSource().getPlayerOrException();

                    return switch (module.repair(player)) {
                        case NO_ITEM -> {
                            context.getSource().sendSuccess(() -> module.locale().get("noItem"), false);
                            yield 0;
                        }
                        case NOT_REPAIRABLE -> {
                            context.getSource().sendSuccess(() -> module.locale().get("notRepairable"), false);
                            yield 0;
                        }
                        case ALREADY_REPAIRED -> {
                            context.getSource().sendSuccess(() -> module.locale().get("alreadyRepaired"), false);
                            yield 0;
                        }
                        case REPAIRED -> {
                            context.getSource().sendSuccess(() -> module.locale().get("repaired"), false);
                            yield 1;
                        }
                    };
                });
    }
}
