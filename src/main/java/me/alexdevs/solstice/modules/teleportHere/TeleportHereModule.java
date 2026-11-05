package me.alexdevs.solstice.modules.teleportHere;

import me.alexdevs.solstice.Solstice;

import me.alexdevs.solstice.api.module.ModuleBase;
import me.alexdevs.solstice.modules.teleportHere.commands.TeleportHereCommand;
import me.alexdevs.solstice.api.config.IConfigDataManager;
import me.alexdevs.solstice.data.PlayerDataManager;
import me.alexdevs.solstice.data.ServerData;
import me.alexdevs.solstice.locale.LocaleManager;

public class TeleportHereModule extends ModuleBase.Toggleable {
    

    public TeleportHereModule(IConfigDataManager configManager, LocaleManager localeManager, ServerData serverData, PlayerDataManager playerData) {
        super(Solstice.ID.withPath("teleporthere"), configManager, localeManager, serverData, playerData);
    }

    @Override
    public void init() {
        commands.add(new TeleportHereCommand(this));
    }
}
