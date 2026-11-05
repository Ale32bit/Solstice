package me.alexdevs.solstice.modules.sudo;

import me.alexdevs.solstice.Solstice;

import me.alexdevs.solstice.api.module.ModuleBase;
import me.alexdevs.solstice.modules.sudo.commands.DoAsCommand;
import me.alexdevs.solstice.modules.sudo.commands.SudoCommand;
import me.alexdevs.solstice.api.config.IConfigDataManager;
import me.alexdevs.solstice.data.PlayerDataManager;
import me.alexdevs.solstice.data.ServerData;
import me.alexdevs.solstice.locale.LocaleManager;

public class SudoModule extends ModuleBase.Toggleable {
    public SudoModule(IConfigDataManager configManager, LocaleManager localeManager, ServerData serverData, PlayerDataManager playerData) {
        super(Solstice.ID.withPath("sudo"), configManager, localeManager, serverData, playerData);
    }

    @Override
    public void init() {
        commands.add(new SudoCommand(this));
        commands.add(new DoAsCommand(this));
    }
}
