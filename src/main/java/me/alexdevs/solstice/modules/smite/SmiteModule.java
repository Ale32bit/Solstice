package me.alexdevs.solstice.modules.smite;

import me.alexdevs.solstice.Solstice;

import me.alexdevs.solstice.api.module.ModuleBase;
import me.alexdevs.solstice.modules.smite.commands.SmiteCommand;
import me.alexdevs.solstice.api.config.IConfigDataManager;
import me.alexdevs.solstice.data.PlayerDataManager;
import me.alexdevs.solstice.data.ServerData;
import me.alexdevs.solstice.locale.LocaleManager;
public class SmiteModule extends ModuleBase.Toggleable {
    

    public SmiteModule(IConfigDataManager configManager, LocaleManager localeManager, ServerData serverData, PlayerDataManager playerData) {
        super(Solstice.ID.withPath("smite"), configManager, localeManager, serverData, playerData);
    }

    @Override
    public void init() {
        commands.add(new SmiteCommand(this));
    }
}
