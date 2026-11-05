package me.alexdevs.solstice.modules.suicide;

import me.alexdevs.solstice.Solstice;

import me.alexdevs.solstice.api.module.ModuleBase;
import me.alexdevs.solstice.modules.suicide.commands.SuicideCommand;
import me.alexdevs.solstice.api.config.IConfigDataManager;
import me.alexdevs.solstice.data.PlayerDataManager;
import me.alexdevs.solstice.data.ServerData;
import me.alexdevs.solstice.locale.LocaleManager;

public class SuicideModule extends ModuleBase.Toggleable {
    

    public SuicideModule(IConfigDataManager configManager, LocaleManager localeManager, ServerData serverData, PlayerDataManager playerData) {
        super(Solstice.ID.withPath("suicide"), configManager, localeManager, serverData, playerData);
    }

    @Override
    public void init() {
        commands.add(new SuicideCommand(this));
    }
}
