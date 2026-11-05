package me.alexdevs.solstice.modules.home;

import me.alexdevs.solstice.Solstice;
import me.alexdevs.solstice.api.module.ModuleBase;
import me.alexdevs.solstice.modules.home.commands.*;
import me.alexdevs.solstice.modules.home.data.HomeConfig;
import me.alexdevs.solstice.modules.home.data.HomeLocale;
import me.alexdevs.solstice.modules.home.data.HomePlayerData;
import me.alexdevs.solstice.api.config.IConfigDataManager;
import me.alexdevs.solstice.data.PlayerDataManager;
import me.alexdevs.solstice.data.ServerData;
import me.alexdevs.solstice.locale.LocaleManager;

import java.util.UUID;
public class HomeModule extends ModuleBase.Toggleable {
    

    public HomeModule(IConfigDataManager configManager, LocaleManager localeManager, ServerData serverData, PlayerDataManager playerData) {
        super(Solstice.ID.withPath("home"), configManager, localeManager, serverData, playerData);
    }

    @Override
    public void init() {
        registerConfig(HomeConfig.class, HomeConfig::new);
        registerPlayerData(HomePlayerData.class, HomePlayerData::new);
        registerLocale(HomeLocale.MODULE);

        commands.add(new HomeCommand(this));
        commands.add(new SetHomeCommand(this));
        commands.add(new HomesCommand(this));
        commands.add(new DeleteHomeCommand(this));
        commands.add(new HomeOtherCommand(this));
    }

    public HomePlayerData getData(UUID player) {
        return playerData().get(player).getData(HomePlayerData.class);
    }

    public HomeConfig getConfig() {
        return configManager().getData(HomeConfig.class);
    }
}
