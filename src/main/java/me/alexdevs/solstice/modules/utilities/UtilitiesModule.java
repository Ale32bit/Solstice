package me.alexdevs.solstice.modules.utilities;

import me.alexdevs.solstice.Solstice;

import me.alexdevs.solstice.api.module.ModuleBase;
import me.alexdevs.solstice.modules.utilities.commands.*;
import me.alexdevs.solstice.api.config.IConfigDataManager;
import me.alexdevs.solstice.data.PlayerDataManager;
import me.alexdevs.solstice.data.ServerData;
import me.alexdevs.solstice.locale.LocaleManager;

public class UtilitiesModule extends ModuleBase.Toggleable {
    public UtilitiesModule(IConfigDataManager configManager, LocaleManager localeManager, ServerData serverData, PlayerDataManager playerData) {
        super(Solstice.ID.withPath("utilities"), configManager, localeManager, serverData, playerData);
    }

    @Override
    public void init() {
        commands.add(new AnvilCommand(this));
        commands.add(new CartographyCommand(this));
        commands.add(new GrindstoneCommand(this));
        commands.add(new LoomCommand(this));
        commands.add(new SmithingCommand(this));
        commands.add(new StonecutterCommand(this));
        commands.add(new WorkbenchCommand(this));
    }
}
