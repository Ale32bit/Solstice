package me.alexdevs.solstice.modules.help;

import me.alexdevs.solstice.Solstice;
import me.alexdevs.solstice.api.config.IConfigDataManager;
import me.alexdevs.solstice.api.module.ModuleBase;
import me.alexdevs.solstice.data.PlayerDataManager;
import me.alexdevs.solstice.data.ServerData;
import me.alexdevs.solstice.locale.LocaleManager;
import me.alexdevs.solstice.modules.help.commands.HelpCommand;
import me.alexdevs.solstice.modules.help.data.HelpConfig;
import me.alexdevs.solstice.modules.help.data.HelpLocale;

public class HelpModule extends ModuleBase.Toggleable {
    public HelpModule(IConfigDataManager configManager, LocaleManager localeManager, ServerData serverData, PlayerDataManager playerData) {
        super(Solstice.ID.withPath("help"), configManager, localeManager, serverData, playerData);
    }

    @Override
    public void init() {
        registerConfig(HelpConfig.class, HelpConfig::new);
        registerLocale(HelpLocale.MODULE);

        commands.add(new HelpCommand(this));
    }

    public HelpConfig getConfig() {
        return configManager().getData(HelpConfig.class);
    }
}
