package me.alexdevs.solstice.modules.broadcast;

import me.alexdevs.solstice.Solstice;
import me.alexdevs.solstice.api.module.ModuleBase;
import me.alexdevs.solstice.modules.broadcast.commands.BroadcastCommand;
import me.alexdevs.solstice.modules.broadcast.commands.PlainBroadcastCommand;
import me.alexdevs.solstice.modules.broadcast.data.BroadcastConfig;
import me.alexdevs.solstice.api.config.IConfigDataManager;
import me.alexdevs.solstice.data.PlayerDataManager;
import me.alexdevs.solstice.data.ServerData;
import me.alexdevs.solstice.locale.LocaleManager;
public class BroadcastModule extends ModuleBase.Toggleable {
    

    public BroadcastModule(IConfigDataManager configManager, LocaleManager localeManager, ServerData serverData, PlayerDataManager playerData) {
        super(Solstice.ID.withPath("broadcast"), configManager, localeManager, serverData, playerData);
    }

    @Override
    public void init() {
        registerConfig(BroadcastConfig.class, BroadcastConfig::new);

        commands.add(new BroadcastCommand(this));
        commands.add(new PlainBroadcastCommand(this));
    }
}
