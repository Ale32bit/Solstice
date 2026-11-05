package me.alexdevs.solstice.modules.ignite;

import me.alexdevs.solstice.Solstice;

import me.alexdevs.solstice.api.module.ModuleBase;
import me.alexdevs.solstice.modules.ignite.commands.IgniteCommand;
import me.alexdevs.solstice.api.config.IConfigDataManager;
import me.alexdevs.solstice.data.PlayerDataManager;
import me.alexdevs.solstice.data.ServerData;
import me.alexdevs.solstice.locale.LocaleManager;
public class IgniteModule extends ModuleBase.Toggleable {
    

    public IgniteModule(IConfigDataManager configManager, LocaleManager localeManager, ServerData serverData, PlayerDataManager playerData) {
        super(Solstice.ID.withPath("ignite"), configManager, localeManager, serverData, playerData);
    }

    @Override
    public void init() {
        commands.add(new IgniteCommand(this));
    }
}
