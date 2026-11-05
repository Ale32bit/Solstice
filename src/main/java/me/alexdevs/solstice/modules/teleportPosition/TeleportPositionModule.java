package me.alexdevs.solstice.modules.teleportPosition;

import me.alexdevs.solstice.Solstice;

import me.alexdevs.solstice.api.module.ModuleBase;
import me.alexdevs.solstice.modules.teleportPosition.commands.TeleportPositionCommand;
import me.alexdevs.solstice.api.config.IConfigDataManager;
import me.alexdevs.solstice.data.PlayerDataManager;
import me.alexdevs.solstice.data.ServerData;
import me.alexdevs.solstice.locale.LocaleManager;

public class TeleportPositionModule extends ModuleBase.Toggleable {
    
    public TeleportPositionModule(IConfigDataManager configManager, LocaleManager localeManager, ServerData serverData, PlayerDataManager playerData) {
        super(Solstice.ID.withPath("teleportposition"), configManager, localeManager, serverData, playerData);
    }

    @Override
    public void init() {
        commands.add(new TeleportPositionCommand(this));
    }
}
